package net.alloiro.musicbeacons.block.custom.entity;

public record MusicDiscEffect(MusicEffectType type, float chance, String value, int amplifier, int duration,
                              boolean ambient, boolean visible, boolean showIcon) {

}
