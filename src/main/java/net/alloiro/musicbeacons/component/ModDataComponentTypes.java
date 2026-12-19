package net.alloiro.musicbeacons.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModDataComponentTypes {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "musicbeacons");

    // ディスクの耐久値を保持するコンポーネント
    public static final Supplier<DataComponentType<Integer>> DISC_DURABILITY = DATA_COMPONENT_TYPES.register(
            "disc_durability",
            () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)                          // セーブデータ（NBT）への保存用コーデック
                    .networkSynchronized(ByteBufCodecs.INT)         // サーバー・クライアント間の同期用コーデック
                    .build()
    );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}