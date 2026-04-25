package net.alloiro.musicbeacons.item;

import net.alloiro.musicbeacons.MusicBeacons;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Moditems {
    public  static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MusicBeacons.MOD_ID);

    public static  final DeferredItem<Item> BLANK_MUSIC_DISC = ITEMS.register("blank_music_disc",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
