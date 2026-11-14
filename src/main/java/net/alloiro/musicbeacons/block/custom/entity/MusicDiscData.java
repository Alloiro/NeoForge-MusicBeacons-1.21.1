package net.alloiro.musicbeacons.block.custom.entity;

import java.util.List;

/**
 * effects      : 再生中に付け続けるバフ
 * afterEffects : 再生終了後(曲の終わり / ディスクを抜く / ブロック破壊)に1回だけ付けるデバフ
 */
public record MusicDiscData(List<MusicDiscEffect> effects, List<MusicDiscEffect> afterEffects) {

    /** 既存ディスク用: 終了後の効果なし。今までの書き方がそのまま使える */
    public MusicDiscData(List<MusicDiscEffect> effects) {
        this(effects, List.of());
    }
}