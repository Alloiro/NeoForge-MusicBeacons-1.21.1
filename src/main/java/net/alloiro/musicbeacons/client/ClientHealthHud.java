package net.alloiro.musicbeacons.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/*
 * 最大体力が大きいときだけ、体力バーを「ハート10個 + ×倍率」に置き換える。
 * 例: 最大体力 280 → ハート10個(割合で塗る) と「×14」
 * 最大体力が THRESHOLD 以下なら、バニラの表示のまま(ハート1個のデバフも普通に見える)。
 **/

@EventBusSubscriber(modid = "musicbeacons", value = Dist.CLIENT)
public class ClientHealthHud {

    // 閾値
    private static final float THRESHOLD = 20.0F;

    private static final ResourceLocation CONTAINER = ResourceLocation.withDefaultNamespace("hud/heart/container");
    private static final ResourceLocation FULL = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final ResourceLocation HALF = ResourceLocation.withDefaultNamespace("hud/heart/half");

    @SubscribeEvent
    public static void onHealthLayer(RenderGuiLayerEvent.Pre event) {

        if (!event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;

        float max = player.getMaxHealth();
        if (max <= THRESHOLD) return; // バニラ表示に任せる

       event.setCanceled(true); // バニラの体力バーを描かない

        GuiGraphics g = event.getGuiGraphics();
        int x = g.guiWidth() / 2 - 91;
        int y = g.guiHeight() - mc.gui.leftHeight;

        // 現在体力の割合を、ハート10個ぶんに換算
        float health = player.getHealth();
        float ratio = Mth.clamp(health / max, 0.0F, 1.0F);
        float filled = ratio * 10.0F;

        for (int i = 0; i < 10; i++) {
            int hx = x + i * 8;
            g.blitSprite(CONTAINER, hx, y, 9, 9);

            float v = filled - i;
            if (v >= 1.0F) {
                g.blitSprite(FULL, hx, y, 9, 9);
            } else if (v >= 0.5F) {
                g.blitSprite(HALF, hx, y, 9, 9);
            }
        }

        // 倍率ラベル
        float multiplier = Math.round(health);
        String healthText= "×" + format(multiplier);
        g.drawString(mc.font, healthText, x - mc.font.width(healthText) - 7, y + 1, 0xffffff, true);

        // 衝撃吸収
        float absorption = Math.round(player.getAbsorptionAmount()) / 2.0f;
        String absorptionsText = "+" + format(absorption);
        if (absorption > 0.0F) {
            g.drawString(mc.font, absorptionsText, x - mc.font.width(absorptionsText) - 7, y - 10, 0xFFD700, true);
        }

        // 次の行(防具など)がバニラと同じ位置に来るように、体力1行ぶん押し上げる
        mc.gui.leftHeight += 10;
    }

    private static String format(float value) {
        return (value == (int) value) ? Integer.toString((int) value) : String.format("%.1f", value);
    }
}