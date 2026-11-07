package net.alloiro.musicbeacons.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "musicbeacons");

    public static final Holder<MobEffect> FOG = MOB_EFFECTS.register("fog",
            () -> new FogEffect(MobEffectCategory.NEUTRAL, 0xCCCCCC));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }

    public static class FogEffect extends MobEffect {
        public FogEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}