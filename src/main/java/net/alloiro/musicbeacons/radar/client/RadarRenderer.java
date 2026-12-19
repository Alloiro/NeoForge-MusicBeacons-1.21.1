package net.alloiro.musicbeacons.radar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * RadarClientState の位置に、壁越しの半透明の箱を描く。
 *
 *  - 面を塗る (線のシェーダーを使わないので、線が欠ける問題が起きない)
 *  - 同じ色の隣り合う箱は、間の面を描かない → 鉱脈が1つの塊に見える
 *  - 遠いほど薄くする
 */
@EventBusSubscriber(modid = "musicbeacons", value = Dist.CLIENT)
public class RadarRenderer {

    // ---- 見え方の調整 ----
    /** 塗りの濃さ (0〜1)。面を両側から描くので、見た目は、これより少し濃くなる */
    private static final float BASE_ALPHA = 0.30F;
    /** これより遠い箱は、描画しない */
    private static final double MAX_DISTANCE = 160.0;
    /** この距離までは、薄くしない (ブロック) */
    private static final double FADE_START = 32.0;
    /** MAX_DISTANCE での濃さの倍率 (0.25 = 4分の1) */
    private static final float MIN_FADE = 0.25F;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        // 1) いま出すべき箱を集める (期限切れは、ここで消える)
        Map<BlockPos, Integer> boxes = new HashMap<>();
        RadarClientState.forEachActive(mc.level.getGameTime(), boxes::put);
        if (boxes.isEmpty()) {
            return;
        }

        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        Matrix4f matrix = pose.last().pose();

        BufferBuilder buffer = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // 2) 箱ごとに、面を足していく
        for (Map.Entry<BlockPos, Integer> entry : boxes.entrySet()) {
            BlockPos pos = entry.getKey();
            int rgb = entry.getValue();

            double dx = pos.getX() + 0.5 - camera.x;
            double dy = pos.getY() + 0.5 - camera.y;
            double dz = pos.getZ() + 0.5 - camera.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > MAX_DISTANCE) {
                continue;
            }

            // 遠いほど薄く
            double t = Math.clamp((distance - FADE_START) / (MAX_DISTANCE - FADE_START), 0.0, 1.0);
            float fade = (float) (1.0 - t * (1.0 - MIN_FADE));
            int a = Math.round(255 * BASE_ALPHA * fade);

            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;

            for (Direction dir : Direction.values()) {
                // 同じ色の箱が隣にあれば、その面は内側なので、描かない
                Integer neighbor = boxes.get(pos.relative(dir));
                if (neighbor != null && neighbor == rgb) {
                    continue;
                }
                addFace(buffer, matrix, pos, camera, dir, r, g, b, a);
            }
        }

        // 3) 描く (空のときは null)
        MeshData mesh = buffer.build();
        if (mesh == null) {
            return;
        }

        RenderSystem.disableDepthTest();   // 壁越しに見えるようにする
        RenderSystem.disableCull();        // 裏表の両方を描く (頂点の並びを気にしなくてよい)
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferUploader.drawWithShader(mesh);

        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    /** 箱の1面を、4頂点で足す。座標は、カメラからの相対 */
    private static void addFace(BufferBuilder buffer, Matrix4f m, BlockPos pos, Vec3 camera, Direction dir,
                                int r, int g, int b, int a) {
        float x0 = (float) (pos.getX() - camera.x);
        float y0 = (float) (pos.getY() - camera.y);
        float z0 = (float) (pos.getZ() - camera.z);
        float x1 = x0 + 1.0F;
        float y1 = y0 + 1.0F;
        float z1 = z0 + 1.0F;

        switch (dir) {
            case DOWN  -> quad(buffer, m, x0, y0, z0,  x1, y0, z0,  x1, y0, z1,  x0, y0, z1,  r, g, b, a);
            case UP    -> quad(buffer, m, x0, y1, z0,  x0, y1, z1,  x1, y1, z1,  x1, y1, z0,  r, g, b, a);
            case NORTH -> quad(buffer, m, x0, y0, z0,  x0, y1, z0,  x1, y1, z0,  x1, y0, z0,  r, g, b, a);
            case SOUTH -> quad(buffer, m, x0, y0, z1,  x1, y0, z1,  x1, y1, z1,  x0, y1, z1,  r, g, b, a);
            case WEST  -> quad(buffer, m, x0, y0, z0,  x0, y0, z1,  x0, y1, z1,  x0, y1, z0,  r, g, b, a);
            case EAST  -> quad(buffer, m, x1, y0, z0,  x1, y1, z0,  x1, y1, z1,  x1, y0, z1,  r, g, b, a);
        }
    }

    private static void quad(BufferBuilder buffer, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             int r, int g, int b, int a) {
        buffer.addVertex(m, ax, ay, az).setColor(r, g, b, a);
        buffer.addVertex(m, bx, by, bz).setColor(r, g, b, a);
        buffer.addVertex(m, cx, cy, cz).setColor(r, g, b, a);
        buffer.addVertex(m, dx, dy, dz).setColor(r, g, b, a);
    }

    /** ワールドから出たとき、残った箱を消す */
    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        RadarClientState.clear();
    }
}