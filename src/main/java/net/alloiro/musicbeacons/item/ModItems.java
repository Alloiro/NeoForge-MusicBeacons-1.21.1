package net.alloiro.musicbeacons.item;

import net.alloiro.musicbeacons.MusicBeacons;
import net.alloiro.musicbeacons.item.custom.KachiItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public  static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MusicBeacons.MOD_ID);

    public static  final DeferredItem<Item> BLANK_MUSIC_DISC = ITEMS.register("blank_music_disc",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> KACHI = ITEMS.register("kachi",
            () -> new KachiItem(new Item.Properties()
                    .stacksTo(1)));

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
