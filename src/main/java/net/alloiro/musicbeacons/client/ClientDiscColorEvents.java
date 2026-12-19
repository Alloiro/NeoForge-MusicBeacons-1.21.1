package net.alloiro.musicbeacons.client;

import net.alloiro.musicbeacons.block.ModBlocks;
import net.alloiro.musicbeacons.block.custom.entity.MusicBeaconEntity;
import net.alloiro.musicbeacons.screen.ModMenuTypes;
import net.alloiro.musicbeacons.screen.custom.MusicBeaconScreen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "musicbeacons", value = Dist.CLIENT)
public class ClientDiscColorEvents {

    @SubscribeEvent
    public static void onClientSetup(RegisterMenuScreensEvent event){
        event.register(ModMenuTypes.MUSICBEACON_MENU.get(), MusicBeaconScreen::new);
    }


    public static int discColors() {
        return 0xFF0000;
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {

        // 第一引数：BlockColorインターフェース（どの色を返すか）
        // 第二引数：対象のブロック
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null) {
                return -1;
            }

            if (level.getBlockEntity(pos) instanceof MusicBeaconEntity be) {
                ItemStack disc = be.inventory.getStackInSlot(0);
                Item item = disc.isEmpty() ? null : disc.getItem();
                return DiscColors.color(item, tintIndex);
            }
            return DiscColors.color(null, tintIndex);
        }, ModBlocks.MUSICBEACON.get());
    }

}

