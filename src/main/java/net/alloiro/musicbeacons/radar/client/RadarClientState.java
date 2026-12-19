package net.alloiro.musicbeacons.radar.client;

import net.alloiro.musicbeacons.radar.RadarMarker;
import net.alloiro.musicbeacons.radar.RadarMarkersPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/** クライアント側で、いま枠を出している位置と、その終了時刻 */
public final class RadarClientState {
    private RadarClientState() {}

    private record Entry(int rgb, long expireTick) {}

    private static final Map<BlockPos, Entry> MARKERS = new HashMap<>();

    /** パケットを受け取ったときの処理 (RegisterPayloadHandlersEvent で登録する) */
    public static void handle(RadarMarkersPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            long expire = level.getGameTime() + payload.durationTicks();
            for (RadarMarker marker : payload.markers()) {
                MARKERS.put(marker.pos(), new Entry(marker.rgb(), expire));
            }
        });
    }

    /** 期限切れを消してから、残りを1つずつ渡す */
    static void forEachActive(long now, BiConsumer<BlockPos, Integer> consumer) {
        MARKERS.entrySet().removeIf(e -> e.getValue().expireTick() <= now);
        MARKERS.forEach((pos, entry) -> consumer.accept(pos, entry.rgb()));
    }

    public static void clear() {
        MARKERS.clear();
    }
}
