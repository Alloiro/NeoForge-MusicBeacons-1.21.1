package net.alloiro.musicbeacons.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

//　デバフ(短)
public class OthersideDazeEffect extends MobEffect {

    public OthersideDazeEffect(MobEffectCategory category, int color) {
        super(category, color);

        // 鈍足
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath("musicbeacons", "otherside_daze_speed"),
                -1, Operation.ADD_VALUE);
    }
}