package net.alloiro.musicbeacons.effect;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

//　デバフ(長)
public class OthersideDebuffEffect extends MobEffect {

    public OthersideDebuffEffect(MobEffectCategory category, int color) {
        super(category, color);

        /*
        * 弱体化
        * 採掘速度低下
        * 体力低下
        **/

        mod(Attributes.ATTACK_DAMAGE,     "otherside_debuff_attack", -0.9, Operation.ADD_MULTIPLIED_TOTAL);
        mod(Attributes.BLOCK_BREAK_SPEED, "otherside_mining_fatigue", -0.9,  Operation.ADD_MULTIPLIED_TOTAL);
        mod(Attributes.MAX_HEALTH,        "otherside_health", -14.0, Operation.ADD_VALUE);
    }

    private void mod(Holder<Attribute> attribute, String path, double amount, Operation op) {
        this.addAttributeModifier(attribute,
                ResourceLocation.fromNamespaceAndPath("musicbeacons", path), amount, op);
    }

    // 空腹
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            player.causeFoodExhaustion(0.015F);
        }
        return true;
    }
}