package net.alloiro.musicbeacons.radar;

import java.util.List;

/** 重い鉱石の検索結果を、ビーコンごとに覚えておく入れ物 (保存はしない) */
public final class RadarCache {
    public List<RadarMarker> ores = List.of();
    /** 最後に検索したゲーム時間。最初は、必ず検索されるよう、十分に昔にしておく */
    public long oresScannedAt = Long.MIN_VALUE / 2;
}
