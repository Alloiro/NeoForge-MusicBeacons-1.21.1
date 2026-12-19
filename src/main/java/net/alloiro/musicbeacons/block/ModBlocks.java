package net.alloiro.musicbeacons.block;

import net.alloiro.musicbeacons.MusicBeacons;
import net.alloiro.musicbeacons.block.custom.MusicBeaconBlock;
import net.alloiro.musicbeacons.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MusicBeacons.MOD_ID);

    //Used Setting Minecraft:Beacon
    public static final DeferredBlock<Block> MUSIC_BEACON = registerBlock("musicbeacon",
            () -> new MusicBeaconBlock(
                    BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .instrument(NoteBlockInstrument.HAT)
                    .strength(3.0F)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)
                    )
    );

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public  static void register (IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
