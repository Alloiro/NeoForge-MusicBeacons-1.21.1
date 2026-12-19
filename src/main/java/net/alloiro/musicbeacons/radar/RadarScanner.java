package net.alloiro.musicbeacons.radar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** ビーコンのチャンク内の、チェストと鉱石を探す (サーバー側) */
public final class RadarScanner {
    private RadarScanner() {}

    private static final int CHEST_COLOR = 0xFFC800;

    /** チェスト類。ブロックエンティティの一覧を見るだけなので、軽い */
    public static List<RadarMarker> chests(ServerLevel level, ChunkPos chunkPos, BlockPos origin, RadarProfile profile) {
        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);

        List<RadarMarker> found = new ArrayList<>();
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (!isChestLike(be)) {
                continue;
            }
            BlockPos pos = be.getBlockPos();
            if (RadarProfile.stableRoll(pos.asLong(), profile.chestPercent())) {
                found.add(new RadarMarker(pos, CHEST_COLOR));
            }
        }
        return nearest(found, origin, profile.maxMarkers());
    }

    /**
     * 鉱石。チャンクの全ブロックを見るので重い。呼び出し側が、結果をキャッシュして使うこと。
     * 縦16ブロックの区画ごとに、「鉱石を含むか」を先に確かめて、含まない区画は、中を調べずに飛ばす。
     */
    public static List<RadarMarker> ores(ServerLevel level, ChunkPos chunkPos, BlockPos origin, RadarProfile profile) {
        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
        LevelChunkSection[] sections = chunk.getSections();

        List<RadarMarker> found = new ArrayList<>();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(Tags.Blocks.ORES))) {
                continue;
            }

            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!state.is(Tags.Blocks.ORES)) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(chunkPos.getMinBlockX() + x, baseY + y, chunkPos.getMinBlockZ() + z);
                        if (RadarProfile.stableRoll(pos.asLong(), profile.orePercent())) {
                            found.add(new RadarMarker(pos, oreColor(state)));
                        }
                    }
                }
            }
        }
        return nearest(found, origin, profile.maxMarkers());
    }

    private static boolean isChestLike(BlockEntity be) {
        return be instanceof ChestBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof ShulkerBoxBlockEntity
                || be instanceof EnderChestBlockEntity;
    }

    /** 鉱石の種類ごとの色 */
    private static int oreColor(BlockState state) {
        if (state.is(Tags.Blocks.ORES_DIAMOND)) return 0x33E6FF;
        if (state.is(Tags.Blocks.ORES_EMERALD)) return 0x33FF66;
        if (state.is(Tags.Blocks.ORES_GOLD)) return 0xFFD700;
        if (state.is(Tags.Blocks.ORES_IRON)) return 0xD9A066;
        if (state.is(Tags.Blocks.ORES_COPPER)) return 0xE07B39;
        if (state.is(Tags.Blocks.ORES_REDSTONE)) return 0xFF2222;
        if (state.is(Tags.Blocks.ORES_LAPIS)) return 0x3355FF;
        if (state.is(Tags.Blocks.ORES_COAL)) return 0x888888;
        if (state.is(Tags.Blocks.ORES_QUARTZ)) return 0xF0F0F0;
        if (state.is(Tags.Blocks.ORES_NETHERITE_SCRAP)) return 0x8B4513;
        return 0xFFFFFF;   // 他のModの鉱石など
    }

    /** ビーコンに近い順に、max 個だけ残す */
    private static List<RadarMarker> nearest(List<RadarMarker> markers, BlockPos origin, int max) {
        if (markers.size() <= max) {
            return markers;
        }
        markers.sort(Comparator.comparingDouble(m -> m.pos().distSqr(origin)));
        return new ArrayList<>(markers.subList(0, max));
    }
}
