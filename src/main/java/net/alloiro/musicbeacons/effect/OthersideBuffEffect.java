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

/**
 * Otherside 再生中のバフ。
 * 値は「バニラの1レベルあたりの値 × (元のレベル+1)」で計算済み。
 * 調整したいときは、下の数字を書き換える。
 */
public class OthersideBuffEffect extends MobEffect {

    private static final int SATURATION_AMOUNT = 65;             // 満腹度回復

    public OthersideBuffEffect(MobEffectCategory category, int color) {
        super(category, color);

        /*
        * 攻撃力上昇
        * 俊敏
        * 採掘速度上昇
        * 体力増強
        *　衝撃吸収
        *　防御力
        *  防具強度
         *  跳躍
        *  イルカの好意
         **/

        mod(Attributes.ATTACK_DAMAGE,      "otherside_attack",     44.0,   Operation.ADD_VALUE);
        mod(Attributes.ATTACK_SPEED,       "otherside_attackspeed",124.0, Operation.ADD_VALUE);
        mod(Attributes.MOVEMENT_SPEED,     "otherside_speed",      0.2,   Operation.ADD_VALUE);
        mod(Attributes.BLOCK_BREAK_SPEED,  "otherside_dig",        0.8,   Operation.ADD_MULTIPLIED_TOTAL);
        mod(Attributes.ATTACK_SPEED,       "otherside_attack_spd", 0.4,   Operation.ADD_MULTIPLIED_TOTAL);
        mod(Attributes.MAX_HEALTH,         "otherside_health",     480.0, Operation.ADD_VALUE);
        mod(Attributes.MAX_ABSORPTION,     "otherside_absorb",     260.0, Operation.ADD_VALUE);
        mod(Attributes.ARMOR,              "otherside_armor",      16.0,   Operation.ADD_VALUE);
        mod(Attributes.ARMOR_TOUGHNESS,    "otherside_toughness",  64.0,   Operation.ADD_VALUE);
        mod(Attributes.JUMP_STRENGTH,      "otherside_jump",       0.2,   Operation.ADD_VALUE);
        mod(Attributes.WATER_MOVEMENT_EFFICIENCY, "otherside_dolphin", 0.8, Operation.ADD_VALUE);

    }

    private void mod(Holder<Attribute> attribute, String path, double amount, Operation op) {
        this.addAttributeModifier(attribute,
                ResourceLocation.fromNamespaceAndPath("musicbeacons", path), amount, op);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        int t = entity.tickCount;

        // 再生
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }

        // 1秒ごとの処理
        if (t % 20 == 0) {
            // 水中呼吸: 息を常に満タンにする
            entity.setAirSupply(entity.getMaxAirSupply());

            // 満腹度回復
            if (entity instanceof Player player) {
                player.getFoodData().eat(SATURATION_AMOUNT, 1.0F);
            }
        }
        return true;
    }
}