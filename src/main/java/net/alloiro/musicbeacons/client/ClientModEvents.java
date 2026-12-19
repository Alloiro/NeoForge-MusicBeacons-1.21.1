package net.alloiro.musicbeacons.client;

import net.alloiro.musicbeacons.block.ModBlocks;
import net.alloiro.musicbeacons.screen.ModMenuTypes;
import net.alloiro.musicbeacons.screen.custom.MusicBeaconScreen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ClientModEvents {

    @SubscribeEvent
    public static void onClientSetup(RegisterMenuScreensEvent event){
        event.register(ModMenuTypes.MUSICBEACON_MENU.get(), MusicBeaconScreen::new);
    }

    private static int discColors() {
        return 0xFF0000;
    }

    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {

        // 第一引数：BlockColorインターフェース（どの色を返すか）
        // 第二引数：対象のブロック
        event.register((state, level, pos, tintIndex) -> {
                // JSONで設定した "tintindex": 0 に反応させる
            if (tintIndex == 0) {
                // 固定で赤色（16進数: 0xFF0000）を返すテスト
                return discColors();
            }
            // 0番以外、または色を付けない場合は -1（白）を返す
            return -1;
        }, ModBlocks.MUSIC_BEACON.get());
    }

}