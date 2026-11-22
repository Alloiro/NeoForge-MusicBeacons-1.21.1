package net.alloiro.musicbeacons.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "musicbeacons");

    public static final Holder<MobEffect> Disc13_FOG = MOB_EFFECTS.register("disc13_fog",
            () -> new FogEffect(MobEffectCategory.HARMFUL, 0xCCCCCC));

    public static final Holder<MobEffect> LOW_HEALTH = MOB_EFFECTS.register("low_health",
            () -> new LowHealthEffect(MobEffectCategory.HARMFUL, 0x550000));

    public static final Holder<MobEffect> OTHERSIDE_BUFF = MOB_EFFECTS.register("otherside_buff",
            () -> new OthersideBuffEffect(MobEffectCategory.BENEFICIAL, 0x2E8B57));

    public static final Holder<MobEffect> OTHERSIDE_DEBUFF = MOB_EFFECTS.register("otherside_debuff",
            () -> new OthersideDebuffEffect(MobEffectCategory.HARMFUL, 0x4B0082));

    public static final Holder<MobEffect> OTHERSIDE_DAZE = MOB_EFFECTS.register("otherside_daze",
            () -> new OthersideDebuffEffect(MobEffectCategory.HARMFUL, 0x4B0082));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }

    public static class FogEffect extends MobEffect {
        public FogEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }

}

