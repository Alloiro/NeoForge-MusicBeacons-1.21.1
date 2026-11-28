package net.alloiro.musicbeacons.client;

import net.alloiro.musicbeacons.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** 自作の効果のうち、アイコンを出したくないものを、インベントリと画面右上の両方で隠す。 */
@EventBusSubscriber(modid = "musicbeacons", value = Dist.CLIENT)
public class ClientEffectVisibility {

    private static final IClientMobEffectExtensions HIDDEN = new IClientMobEffectExtensions() {
        @Override
        public boolean isVisibleInInventory(MobEffectInstance instance) {
            return false;
        }

        @Override
        public boolean isVisibleInGui(MobEffectInstance instance) {
            return false;
        }
    };

    @SubscribeEvent
    public static void onRegister(RegisterClientExtensionsEvent event) {
        // 効果非表示
        event.registerMobEffect(HIDDEN, ModEffects.OTHERSIDE_DAZE.value());
    }
}