package net.alloiro.musicbeacons.block.custom.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

public final class MusicDiscEffectApplier {
    private MusicDiscEffectApplier() {}

    /**
     * "minecraft:strength" / "musicbeacons:low_health" 形式の文字列から効果を引く。
     * ※ 既存コードに文字列→効果の変換処理があるなら、この resolve をそちらに置き換えてください
     *   (参考コードの "musicbeacons.disc13_fog" 形式は、この形式と違う可能性があります)
     */
    public static Holder<MobEffect> resolve(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) return null;
        return BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
    }

    /** 終了時の処理: 同じ効果のバフを消してから、デバフを付ける */
    public static void applyAfterEffects(List<ServerPlayer> players, MusicDiscData data, RandomSource random) {
        if (data == null) return;

        for (ServerPlayer player : players) {
            if (player.isSpectator()) continue;

            // 1) 残っているバフを消す(デバフと競合してアイコンが入れ替わるのを防ぐ)
            for (MusicDiscEffect buff : MusicEffectBundles.expandAll(data.effects())) {
                if (buff.type() != MusicEffectType.EFFECT) continue;
                Holder<MobEffect> h = resolve(buff.value());
                if (h != null) player.removeEffect(h);
            }

            // 2) デバフを付ける
            for (MusicDiscEffect e : MusicEffectBundles.expandAll(data.afterEffects())) {
                if (e.type() != MusicEffectType.EFFECT) continue;
                if (random.nextFloat() > e.chance()) continue;

                Holder<MobEffect> h = resolve(e.value());
                if (h == null) continue;

                player.addEffect(new MobEffectInstance(
                        h, e.duration(), e.amplifier(), e.ambient(), e.visible(), e.showIcon()));
            }
        }
    }
}