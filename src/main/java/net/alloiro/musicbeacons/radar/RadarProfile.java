package net.alloiro.musicbeacons.radar;

import java.util.Map;
import java.util.function.IntUnaryOperator;

/**
 * レーダーの設定。
 *
 * @param pulseSeconds 光らせ直す間隔 (秒)
 * @param glowTicks    1回に光らせる時間 (tick)。間隔より長くすると、途切れない
 * @param weights      種類ごとの重み。再生を始めたとき、重みに比例して1種類だけが選ばれる
 * @param chestPercent チェストを表示する確率 (%)。位置から決まるので、同じチェストは常に同じ結果
 * @param orePercent   鉱石を表示する確率 (%)。同上
 * @param maxMarkers   枠を出す最大数 (ビーコンに近い順)
 */
public record RadarProfile(int pulseSeconds, int glowTicks, Map<RadarKind, Integer> weights,
                           int chestPercent, int orePercent, int maxMarkers) {

    private static final Map<String, RadarProfile> PROFILES = Map.of(
            "musicbeacons:chirp", new RadarProfile(2, 60, Map.of(
                    RadarKind.ENEMY, 40,
                    RadarKind.FRIENDLY, 30,
                    RadarKind.CHEST, 15,
                    RadarKind.ORE, 15),
                    70, 50, 64)
    );

    public static RadarProfile get(String name) {
        return PROFILES.get(name);
    }

    /**
     * いまが光らせる時刻か。ビーコンは20tickに1回だけ呼ぶので、
     * 「ゲーム時間 / 20」(=秒) が、間隔の倍数になる回だけ true になる。
     * ビーコンごとの状態を持たなくてよい。
     */
    public boolean isPulseTime(long gameTime) {
        return (gameTime / 20) % pulseSeconds == 0;
    }

    /** 重みに比例して、実装済みの種類から1つ選ぶ。選べる種類がなければ null */
    public RadarKind pick(IntUnaryOperator nextInt) {
        int total = 0;
        for (RadarKind kind : RadarKind.values()) {
            if (kind.implemented) {
                total += weights.getOrDefault(kind, 0);
            }
        }
        if (total <= 0) {
            return null;
        }

        int roll = nextInt.applyAsInt(total);
        for (RadarKind kind : RadarKind.values()) {
            if (!kind.implemented) {
                continue;
            }
            roll -= weights.getOrDefault(kind, 0);
            if (roll < 0) {
                return kind;
            }
        }
        return null;
    }

    /**
     * 位置などの数値から、percent % の確率で true を返す。乱数は使わない。
     * 同じ key なら、いつでも同じ結果になるので、枠がパルスごとに点滅しない。
     */
    public static boolean stableRoll(long key, int percent) {
        long h = key * 0x9E3779B97F4A7C15L;
        h ^= (h >>> 32);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 29);
        return Math.floorMod(h, 100L) < percent;
    }
}
