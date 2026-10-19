package net.alloiro.musicbeacons;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StopMusicPayload(ResourceLocation soundId) implements CustomPacketPayload {

    public static final Type<StopMusicPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("musicbeacons", "stop_music"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StopMusicPayload> STREAM_CODEC =
            StreamCodec.composite(ResourceLocation.STREAM_CODEC, StopMusicPayload::soundId, StopMusicPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}