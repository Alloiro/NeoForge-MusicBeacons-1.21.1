package net.alloiro.musicbeacons.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Otherside 終了後の「短いデバフ」(200tick想定)。鈍足。
 * 盲目と暗闇の見た目は、クライアント側の霧(ClientFogEvents)で表現する。
 */
public class OthersideDazeEffect extends MobEffect {

    public OthersideDazeEffect(MobEffectCategory category, int color) {
        super(category, color);

        // 鈍足 (元: レベル2 → -15% × 3)
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath("musicbeacons", "otherside_daze_speed"),
                -0.45, Operation.ADD_MULTIPLIED_TOTAL);
    }
}