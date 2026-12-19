package net.alloiro.musicbeacons.network;

import net.alloiro.musicbeacons.client.MusicBeaconSounds;
import net.alloiro.musicbeacons.radar.RadarMarkersPayload;
import net.alloiro.musicbeacons.radar.client.RadarClientState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "musicbeacons")
public class MusicBeaconNetwork {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(MusicSoundPayload.TYPE, MusicSoundPayload.STREAM_CODEC, MusicBeaconNetwork::handleMusicSound);
        registrar.playToClient(RadarMarkersPayload.TYPE, RadarMarkersPayload.STREAM_CODEC, RadarClientState::handle);
    }
    private static void handleMusicSound(MusicSoundPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                MusicBeaconSounds.handle(payload.pos(), payload.soundId(), payload.playing());
            }
        });
    }
}