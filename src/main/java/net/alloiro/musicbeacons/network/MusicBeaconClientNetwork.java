package net.alloiro.musicbeacons.network;

import net.alloiro.musicbeacons.client.MusicBeaconSounds;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class MusicBeaconClientNetwork {

    // イベント発生時に呼び出すメソッド
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1.0.0");

        registrar.playToClient(
                MusicSoundPayload.TYPE,
                MusicSoundPayload.STREAM_CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        MusicBeaconSounds.handle(payload.pos(), payload.soundId(), payload.playing());
                    });
                }
        );
    }
}