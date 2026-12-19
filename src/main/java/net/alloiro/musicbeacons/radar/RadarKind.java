package net.alloiro.musicbeacons.radar;

/** レーダーが光らせる対象の種類。implemented が false の種類は、判定の候補から外す。 */
public enum RadarKind {
    ENEMY(true),      // 敵対Mob
    FRIENDLY(true),   // 友好Mob
    CHEST(true),      // チェスト類
    ORE(true);        // 鉱石

    public final boolean implemented;

    RadarKind(boolean implemented) {
        this.implemented = implemented;
    }
}
