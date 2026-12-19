package net.alloiro.musicbeacons.block.custom.entity;

import java.util.List;

/**
 * effects      : 再生中に付与を続けるバフ
 * afterEffects : 再生終了後(曲の終了時/ディスクを抜く/ビーコンの撤去)に1回だけ付けるデバフ
 */

public record MusicDiscData(List<MusicDiscEffect> effects,
                            List<MusicDiscEffect> afterEffects,
                            int cooldownTicks,int maxDurability) {

    public MusicDiscData(List<MusicDiscEffect> effects, List<MusicDiscEffect> afterEffects) {
        this(effects, afterEffects, 0,0);
    }

    public MusicDiscData(List<MusicDiscEffect> effects) {
        this(effects, List.of(), 0,0);
    }
}