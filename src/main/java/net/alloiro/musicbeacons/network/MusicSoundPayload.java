package net.alloiro.musicbeacons.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

// record で定義すると pos(), soundId(), playing() が自動生成されます
public record MusicSoundPayload(BlockPos pos, ResourceLocation soundId, boolean playing) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MusicSoundPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("musicbeacons", "music_sound"));

    // StreamCodec の定義（通信のエンコード/デコード）
    public static final StreamCodec<FriendlyByteBuf, MusicSoundPayload> STREAM_CODEC = CustomPacketPayload.codec(
            MusicSoundPayload::write,
            MusicSoundPayload::new
    );

    public MusicSoundPayload(FriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readResourceLocation(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeResourceLocation(this.soundId);
        buf.writeBoolean(this.playing);
    }

    @Override
    public CustomPacketPayload.Type<MusicSoundPayload> type() {
        return TYPE;
    }
}