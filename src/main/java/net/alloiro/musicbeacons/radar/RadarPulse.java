package net.alloiro.musicbeacons.radar;

import net.alloiro.musicbeacons.block.custom.entity.MusicBeaconEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * レーダーの処理。ビーコンが、20tickに1回、tryPulse を呼ぶ。
 *
 * 流れ:
 *   挿入 → 最初の呼び出しで、種類を1回だけ判定 (ビーコンに保存)
 *        → 終了(onDiscRemoved)まで、その種類だけを光らせる
 */
public final class RadarPulse {
    private RadarPulse() {}

    /** 鉱石を調べ直す間隔 (tick)。600 = 30秒 */
    private static final long ORE_RESCAN_TICKS = 600;

    public static void tryPulse(ServerLevel level, BlockPos beaconPos, String profileName) {
        RadarProfile profile = RadarProfile.get(profileName);
        if (profile == null) {
            return;
        }
        if (!(level.getBlockEntity(beaconPos) instanceof MusicBeaconEntity beacon)) {
            return;
        }

        // 再生が始まって最初の呼び出しで、1回だけ判定する。
        // 結果は、onDiscRemoved で null に戻されるまで、使い続ける
        RadarKind kind = beacon.getRadarKind();
        if (kind == null) {
            kind = profile.pick(level.random::nextInt);
            if (kind == null) {
                return;
            }
            beacon.setRadarKind(kind);
            beacon.setRadarKind(kind);
        }

        if (!profile.isPulseTime(level.getGameTime())) {
            return;
        }

        ChunkPos chunkPos = new ChunkPos(beaconPos);
        switch (kind) {
            case ENEMY -> glowEntities(level, chunkPos, profile, true);
            case FRIENDLY -> glowEntities(level, chunkPos, profile, false);
            case CHEST -> sendMarkers(level, chunkPos, profile,
                    RadarScanner.chests(level, chunkPos, beaconPos, profile));
            case ORE -> {
                RadarCache cache = beacon.radarCache;
                if (level.getGameTime() - cache.oresScannedAt >= ORE_RESCAN_TICKS) {
                    cache.ores = RadarScanner.ores(level, chunkPos, beaconPos, profile);
                    cache.oresScannedAt = level.getGameTime();
                }
                sendMarkers(level, chunkPos, profile, stillOres(level, cache.ores));
            }
        }
    }

    /** チャンク内の生き物を、発光させる。hostile = true なら敵対、false なら、それ以外(プレイヤー含む) */
    private static void glowEntities(ServerLevel level, ChunkPos chunkPos, RadarProfile profile, boolean hostile) {
        AABB bounds = new AABB(
                chunkPos.getMinBlockX(), level.getMinBuildHeight(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1, level.getMaxBuildHeight(), chunkPos.getMaxBlockZ() + 1
        );

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, bounds,
                entity -> entity.isAlive()
                        && !entity.isSpectator()
                        && !(entity instanceof ArmorStand)
                        && (entity instanceof Enemy) == hostile);

        for (LivingEntity entity : targets) {
            // アイコンもパーティクルも出さない発光
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, profile.glowTicks(), 0, false, false, false));
        }
    }

    /** キャッシュのうち、いまも鉱石のままの位置だけ (掘られたものは、枠を出さない) */
    private static List<RadarMarker> stillOres(ServerLevel level, List<RadarMarker> cached) {
        List<RadarMarker> result = new ArrayList<>(cached.size());
        for (RadarMarker marker : cached) {
            if (level.getBlockState(marker.pos()).is(Tags.Blocks.ORES)) {
                result.add(marker);
            }
        }
        return result;
    }

    /** チャンク内プレイヤー全員に、枠を出す位置を送る */
    private static void sendMarkers(ServerLevel level, ChunkPos chunkPos, RadarProfile profile, List<RadarMarker> markers) {
        if (markers.isEmpty()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos,
                new RadarMarkersPayload(profile.glowTicks(), markers));
    }
}
