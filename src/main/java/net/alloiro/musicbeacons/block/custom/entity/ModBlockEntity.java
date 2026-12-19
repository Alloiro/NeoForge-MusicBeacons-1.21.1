package net.alloiro.musicbeacons.block.custom.entity;


import net.alloiro.musicbeacons.MusicBeacons;
import net.alloiro.musicbeacons.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;


public class ModBlockEntity {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MusicBeacons.MOD_ID);

    public static final Supplier<BlockEntityType<MusicBeaconEntity>> MUSICBEACON_BE =
            BLOCK_ENTITIES.register("music_beacon_be",() -> BlockEntityType.Builder.of(
                    MusicBeaconEntity::new, ModBlocks.MUSICBEACON.get()).build(null));

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
