package net.alloiro.musicbeacons.client;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.Map;

/**
 * ディスクごとのブロックの色 (0xRRGGBB)。モデルの tintindex ごとに色を決める。
 *
 *   tintindex 0        : ラベルの中央  → 共通の色 (ディスクごとに変えたい場合だけ CENTERS)
 *   tintindex 1..10    : ラベル        → LABELS   (配列の 0..9 番目。左上から右下)
 *   tintindex 11, 12   : 盤面          → GROOVES  (配列の 0, 1 番目。11 = 暗い, 12 = 明るい)
 *   tintindex 13..18   : 外枠          → EDGES    (配列の 0..5 番目。13 = L, 14 = R, 15 = T, 16..18 = U)
 *
 * item != null で Map にない場合は DEFAULT_* が使われる。
 */
public final class DiscColors {
    private DiscColors() {}

    /** 色を付けない(元の色のまま)を表す値 */
    public static final int NONE = -1;

    // tintindex の割り当て
    public static final int CENTER = 0;          // 中央
    public static final int LABEL_START = 1;     // ラベル 1..10
    public static final int LABEL_COUNT = 10;
    public static final int GROOVE_START = 11;   // 盤面 11, 12
    public static final int GROOVE_COUNT = 2;
    public static final int EDGE_START = 13;     // 外枠 13..18
    public static final int EDGE_COUNT = 6;

    // 未設置時
    private static final int EMPTY_CENTER = 0x262626;
    private static final int[] EMPTY_LABEL = solid(0x404040, LABEL_COUNT);
    private static final int[] EMPTY_GROOVE = solid(0x404040, GROOVE_COUNT);
    private static final int[] EMPTY_EDGE = solid(0x111111, EDGE_COUNT);

    // 既定値
    private static final int DEFAULT_CENTER = 0x262626;
    private static final int[] DEFAULT_LABEL = solid(NONE, LABEL_COUNT);
    private static final int[] DEFAULT_GROOVE = {
            0x404040,   // 11: 盤面の暗い部分
            0x515151    // 12: 盤面の明るい部分
    };
    private static final int[] DEFAULT_EDGE = {
            0x111111,   // 13: 外枠 左
            0x111111,   // 14: 外枠 右
            0x111111,   // 15: 外枠 上
            0x111111,   // 16: 外枠 下
            0x111111,   // 17: 外枠 下
            0x111111    // 18: 外枠 下
    };

    // ラベル
    private static final Map<Item, int[]> LABELS = Map.ofEntries(
            // 共通のディスク
            Map.entry(Items.MUSIC_DISC_11,        solid(0x888888, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_13,        solid(0xFFD800, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_BLOCKS,    solid(0xE2543B, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_CAT,       solid(0x4CFF00, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_CHIRP,     solid(0xFF0004, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_FAR,       solid(0xB6FF00, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_MALL,      solid(0x9A75FF, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_MELLOHI,   solid(0xB200FF, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_OTHERSIDE, solid(0x31A2F2, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_STAL,      solid(0x000000, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_STRAD,     solid(0xFFFFFF, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_WAIT,      solid(0x638ECB, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_WARD,      solid(0x006B57, LABEL_COUNT)),
            // 色が違うディスク
            Map.entry(Items.MUSIC_DISC_5,                 solid(0x009295, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_CREATOR,           solid(0xF6C86D, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, solid(0xF6C86D, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_PIGSTEP,           solid(0xFDF55F, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_PRECIPICE,         solid(0x4C9484, LABEL_COUNT)),
            Map.entry(Items.MUSIC_DISC_RELIC,             solid(0x88E6FF, LABEL_COUNT))
    );


    // 色が違うディスク 中央
    private static final Map<Item, Integer> CENTERS = Map.ofEntries(
            Map.entry(Items.MUSIC_DISC_5, 0x034150),
            Map.entry(Items.MUSIC_DISC_CREATOR, 0xFFA851),
            Map.entry(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, 0xFFA851),
            Map.entry(Items.MUSIC_DISC_PRECIPICE, 0x40453F),
            Map.entry(Items.MUSIC_DISC_PIGSTEP, 0x4F1717),
            Map.entry(Items.MUSIC_DISC_RELIC, 0x47251D)
    );

    // 色が違うディスク　盤面
    private static final Map<Item, int[]> GROOVES = Map.ofEntries(
            Map.entry(Items.MUSIC_DISC_5, new int[]{ 0x515151, 0x646464 }),
            Map.entry(Items.MUSIC_DISC_CREATOR, new int[]{ 0x4C9484, 0x6EC59F }),
            Map.entry(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, new int[]{ 0xC26B4C,0xE6886E }),
            Map.entry(Items.MUSIC_DISC_PRECIPICE, new int[]{ 0x76776F, 0x85837A }),
            Map.entry(Items.MUSIC_DISC_PIGSTEP, new int[]{ 0x692525, 0x723232 }),
            Map.entry(Items.MUSIC_DISC_RELIC, new int[]{ 0x754236, 0x905041 })
    );

    // 色が違うディスク 外枠 (共通盤と違うディスクだけ書く。長さは EDGE_COUNT)
    private static final Map<Item, int[]> EDGES = Map.ofEntries(
            Map.entry(Items.MUSIC_DISC_5, new int[]{
                    0x2F2F37,   // 13: 外枠 左
                    0x2F2F37,   // 14: 外枠 右
                    0x2F2F37,   // 15: 外枠 上
                    0x034150,   // 16: 外枠 下
                    0x034150,   // 17: 外枠 下
                    0x05625D    // 18: 外枠 下
            }),
            Map.entry(Items.MUSIC_DISC_CREATOR, new int[]{
                    0x366052,   // 13: 外枠 左
                    0x366052,   // 14: 外枠 右
                    0x366052,   // 15: 外枠 上
                    0x366052,   // 16: 外枠 下
                    0x366052,   // 17: 外枠 下
                    0x366052    // 18: 外枠 下
            }),
            Map.entry(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, new int[]{
                    0x6A3625,   // 13: 外枠 左
                    0x6A3625,   // 14: 外枠 右
                    0x6A3625,   // 15: 外枠 上
                    0x6A3625,   // 16: 外枠 下
                    0x6A3625,   // 17: 外枠 下
                    0x6A3625    // 18: 外枠 下
            }),
            Map.entry(Items.MUSIC_DISC_PRECIPICE, new int[]{
                    0x2F2F37,   // 13: 外枠 左
                    0x2F2F37,   // 14: 外枠 右
                    0x2F2F37,   // 15: 外枠 上
                    0x59B292,   // 16: 外枠 下
                    0xD67B5B,   // 17: 外枠 下
                    0xA2A38F    // 18: 外枠 下
            }),
            Map.entry(Items.MUSIC_DISC_PIGSTEP, new int[]{
                    0x572121,   // 13: 外枠 左
                    0x572121,   // 14: 外枠 右
                    0x572121,   // 15: 外枠 上
                    0x572121,   // 16: 外枠 下
                    0x572121,   // 17: 外枠 下
                    0x572121    // 18: 外枠 下
            }),
            Map.entry(Items.MUSIC_DISC_RELIC, new int[]{
                    0x47251D,   // 13: 外枠 左
                    0x47251D,   // 14: 外枠 右
                    0x47251D,   // 15: 外枠 上
                    0x47251D,   // 16: 外枠 下
                    0x47251D,   // 17: 外枠 下
                    0x47251D    // 18: 外枠 下
            }));

    static {
        check("LABELS", LABELS, LABEL_COUNT);
        check("GROOVES", GROOVES, GROOVE_COUNT);
        check("EDGES", EDGES, EDGE_COUNT);
    }

    /** モデルの tintindex に対する色を返す。範囲外は NONE */
    public static int color(Item item, int tintIndex) {
        // ディスクなし。Map を引く前に処理するので、これより下では item が null にならない
        if (item == null || item == Items.AIR) {
            return pick(tintIndex, EMPTY_CENTER, EMPTY_LABEL, EMPTY_GROOVE, EMPTY_EDGE);
        }

        return pick(tintIndex,
                CENTERS.getOrDefault(item, DEFAULT_CENTER),
                LABELS.getOrDefault(item, DEFAULT_LABEL),
                GROOVES.getOrDefault(item, DEFAULT_GROOVE),
                EDGES.getOrDefault(item, DEFAULT_EDGE));
    }

    /** tintindex の区分を判定して、渡された色の組から、その位置の色を取り出す */
    private static int pick(int tintIndex, int center, int[] label, int[] groove, int[] edge) {
        if (tintIndex == CENTER) {
            return center;
        }
        if (inRange(tintIndex, LABEL_START, LABEL_COUNT)) {
            return label[tintIndex - LABEL_START];
        }
        if (inRange(tintIndex, GROOVE_START, GROOVE_COUNT)) {
            return groove[tintIndex - GROOVE_START];
        }
        if (inRange(tintIndex, EDGE_START, EDGE_COUNT)) {
            return edge[tintIndex - EDGE_START];
        }
        return NONE;
    }

    private static boolean inRange(int index, int start, int count) {
        return index >= start && index < start + count;
    }

    private static int[] solid(int color, int count) {
        int[] array = new int[count];
        Arrays.fill(array, color);
        return array;
    }

    private static void check(String name, Map<Item, int[]> map, int expected) {
        map.forEach((item, array) -> {
            if (array.length != expected) {
                throw new IllegalStateException(
                        "DiscColors." + name + " の " + item + " は " + array.length
                                + " 個です。" + expected + " 個にしてください");
            }
        });
    }
}