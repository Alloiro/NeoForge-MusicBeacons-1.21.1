package net.alloiro.musicbeacons.client;

import net.alloiro.musicbeacons.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = "musicbeacons", value = Dist.CLIENT)
public class ClientFogEvents {

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            MobEffectInstance effect = player.getEffect(ModEffects.Disc13_FOG);
            if (effect != null) {
                int amplifier = effect.getAmplifier();
                float farDistance = Math.max(4.0f, 16.0f - (amplifier * 4.0f));
                event.setNearPlaneDistance(1.0f);
                event.setFarPlaneDistance(farDistance);
                event.setCanceled(true);
            } else if (player.hasEffect(ModEffects.OTHERSIDE_DAZE)) {
                event.setNearPlaneDistance(0.0f);
                event.setFarPlaneDistance(0.0f);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(ModEffects.Disc13_FOG)) {
            event.setRed(0.85f);
            event.setGreen(0.85f);
            event.setBlue(0.90f);
        }else if (player != null && player.hasEffect(ModEffects.OTHERSIDE_DAZE)) {
            event.setRed(0.03f);
            event.setGreen(0.03f);
            event.setBlue(0.06f);
        }
    }

}


