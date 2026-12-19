package net.alloiro.musicbeacons.radar;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** 枠を出す1か所。位置と、色 (0xRRGGBB) */
public record RadarMarker(BlockPos pos, int rgb) {

    public static final StreamCodec<ByteBuf, RadarMarker> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RadarMarker::pos,
            ByteBufCodecs.VAR_INT, RadarMarker::rgb,
            RadarMarker::new
    );
}
