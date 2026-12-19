package net.alloiro.musicbeacons.radar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** サーバー → クライアント。「この位置に、この時間だけ、枠を出して」 */
public record RadarMarkersPayload(int durationTicks, List<RadarMarker> markers) implements CustomPacketPayload {

    public static final Type<RadarMarkersPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("musicbeacons", "radar_markers"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RadarMarkersPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RadarMarkersPayload::durationTicks,
            RadarMarker.STREAM_CODEC.apply(ByteBufCodecs.list()), RadarMarkersPayload::markers,
            RadarMarkersPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
