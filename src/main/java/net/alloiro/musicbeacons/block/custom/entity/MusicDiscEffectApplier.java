package net.alloiro.musicbeacons.block.custom.entity;

import net.alloiro.musicbeacons.radar.RadarPulse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;

import java.util.List;

public final class MusicDiscEffectApplier {
    private MusicDiscEffectApplier() {}

    public static Holder<MobEffect> resolve(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) return null;
        return BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
    }

    public static void applyEffects(ServerLevel level, BlockPos pos, List<ServerPlayer> players, MusicDiscData data, List<Entity> chunkEntities, RandomSource random) {
        if (data == null) return;

        for (MusicDiscEffect effect : data.effects()) {
            if (random.nextFloat() > effect.chance()) continue;

            if (effect.type() == MusicEffectType.EFFECT) {
                Holder<MobEffect> h = resolve(effect.value());
                if (h == null) continue;

                for (ServerPlayer player : players) {
                    if (player.isSpectator()) continue;
                    player.addEffect(new MobEffectInstance(
                            h,
                            effect.duration(),
                            effect.amplifier(),
                            effect.ambient(),
                            effect.visible(),
                            effect.showIcon()
                    ));
                }
            } else if (effect.type() == MusicEffectType.SPAWN_ENTITY) {
                EntityType<?> targetType = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(effect.value()));

                long count = chunkEntities.stream().filter(e -> e.getType() == targetType).count();
                if (count >= effect.amplifier()) continue;

                Entity entity = targetType.create(level);
                if (entity == null) continue;

                entity.moveTo(
                        pos.getX() + 0.5D,
                        pos.getY() + 1.0D,
                        pos.getZ() + 0.5D,
                        random.nextFloat() * 360.0F,
                        0.0F
                );

                if (entity instanceof Cat cat) {
                    CatVariant variant = BuiltInRegistries.CAT_VARIANT.stream()
                            .skip(random.nextInt(BuiltInRegistries.CAT_VARIANT.size()))
                            .findFirst().orElse(null);
                    if (variant != null) {
                        cat.setVariant(BuiltInRegistries.CAT_VARIANT.wrapAsHolder(variant));
                    }
                }

                level.addFreshEntity(entity);
            } else if (effect.type() == MusicEffectType.REMOVE_ENTITY) {
                ResourceLocation id = ResourceLocation.parse(effect.value());
                if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) continue;
                EntityType<?> targetType = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(effect.value()));

                for (Entity entity : chunkEntities) {
                    if (entity.getType() == targetType) {
                        entity.discard();
                    }
                }
            } else if (effect.type() == MusicEffectType.RADAR) {
                RadarPulse.tryPulse(level, pos, effect.value());
            }
        }
    }

    /** 終了時の処理: 同じ効果のバフを消してから、デバフを付ける */
    public static void applyAfterEffects(List<ServerPlayer> players, MusicDiscData data, RandomSource random) {
        if (data == null) return;

        for (ServerPlayer player : players) {
            if (player.isSpectator()) continue;

            // 残っているバフを消す
            clearBuffs(List.of(player), data);

            // デバフを付ける
            for (MusicDiscEffect e : data.afterEffects()) {
                if (e.type() != MusicEffectType.EFFECT) continue;
                if (random.nextFloat() > e.chance()) continue;

                Holder<MobEffect> h = resolve(e.value());
                if (h == null) continue;

                player.addEffect(new MobEffectInstance(
                        h,
                        e.duration(),
                        e.amplifier(),
                        e.ambient(),
                        e.visible(),
                        e.showIcon()));
            }
        }
    }

    public static void clearBuffs(List<ServerPlayer> players, MusicDiscData data) {
        for (ServerPlayer player : players) {
            for (MusicDiscEffect buff : data.effects()) {
                if (buff.type() != MusicEffectType.EFFECT) continue;
                Holder<MobEffect> h = resolve(buff.value());
                if (h != null) player.removeEffect(h);
            }
            // 体力増強などが切れたあと、体力が最大値を超えたままにならないように
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
    }
}