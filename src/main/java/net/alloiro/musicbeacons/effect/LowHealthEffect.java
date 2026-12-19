package net.alloiro.musicbeacons.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

// 最大体力をハート3個にする
public class LowHealthEffect extends MobEffect {
    public LowHealthEffect(MobEffectCategory category, int color) {
        super(category, color);
        this.addAttributeModifier(
                Attributes.MAX_HEALTH,
                ResourceLocation.fromNamespaceAndPath("musicbeacons", "low_health"),
                -14.0,
                AttributeModifier.Operation.ADD_VALUE
        );
    }
}
