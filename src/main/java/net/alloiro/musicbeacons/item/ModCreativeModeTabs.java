package net.alloiro.musicbeacons.item;

import net.alloiro.musicbeacons.MusicBeacons;
import net.alloiro.musicbeacons.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MusicBeacons.MOD_ID);

    public static final Supplier<CreativeModeTab> MUSICBEACONS_ITEMS_TAB = CREATIVE_MODE_TAB.register("musicbeacons_items_tab",
            ()-> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.BLANK_MUSIC_DISC.get()))
                    .title(Component.translatable("creativetab.musicbeacons.musicbeacon_discs"))
                    .displayItems((parameters, output) ->{
                        output.accept(ModItems.BLANK_MUSIC_DISC);
                        output.accept(ModItems.KACHI);
                    }).build());

    public static final Supplier<CreativeModeTab> MUSICBEACONS_BLOCKS_TAB = CREATIVE_MODE_TAB.register("musicbeacons_blocks_tab",
            ()-> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.MUSIC_BEACON))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(MusicBeacons.MOD_ID, "musicbeacons_items_tab"))
                    .title(Component.translatable("creativetab.musicbeacons.musicbeacon_blocks"))
                    .displayItems((parameters, output) ->{
                        output.accept(ModBlocks.MUSIC_BEACON);
                    }).build());

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }
}