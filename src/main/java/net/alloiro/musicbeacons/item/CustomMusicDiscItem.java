package net.alloiro.musicbeacons.item;

import net.alloiro.musicbeacons.block.custom.entity.MusicDiscBuffs;
import net.alloiro.musicbeacons.block.custom.entity.MusicDiscData;
import net.alloiro.musicbeacons.component.ModDataComponentTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class CustomMusicDiscItem extends Item {

    public CustomMusicDiscItem(Properties properties) {
        super(properties);
    }

    private static int currentDamage(ItemStack stack) {
        return stack.getOrDefault(ModDataComponentTypes.DISC_DURABILITY.get(), 0);
    }

    private static int maxDurability(ItemStack stack) {
        MusicDiscData data = MusicDiscBuffs.getData(stack);
        return (data != null) ? data.maxDurability() : 100;
    }

    private static float remainingRatio(ItemStack stack) {
        int max = maxDurability(stack);
        return Math.max(0.0F, ((float) max - (float) currentDamage(stack)) / (float) max);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        if (stack.has(ModDataComponentTypes.DISC_DURABILITY.get())) {
            int damage = currentDamage(stack);
            int max = maxDurability(stack);
            int remaining = Math.max(0, max - damage);

            tooltipComponents.add(Component.literal("耐久: " + remaining + " / " + max)
                    .withStyle(ChatFormatting.GRAY));

            if (tooltipFlag.isAdvanced()) {
                tooltipComponents.add(Component.literal("Damage: " + damage + " / " + max)
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(ModDataComponentTypes.DISC_DURABILITY.get()) && currentDamage(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(remainingRatio(stack) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(remainingRatio(stack) / 3.0F, 1.0F, 1.0F);
    }
}