package net.alloiro.musicbeacons.block.custom.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 「名前1つ → 複数の効果」の対応表。
 * MusicDiscEffect の value にバンドル名を書くと、使う直前に中身の効果へ展開される。
 *
 * バンドル名は ResourceLocation を通らないので、"musicbeacons.disc_otherside_buff" のように
 * 今の書き方のままで構わない。
 */
public final class MusicEffectBundles {
    private MusicEffectBundles() {}

    public static final String OTHERSIDE_BUFF = "musicbeacons.disc_otherside_buff";
    public static final String OTHERSIDE_DEBUFF = "musicbeacons.disc_otherside_debuff";

    private static final Map<String, List<MusicDiscEffect>> BUNDLES = new HashMap<>();

    static {
        // 再生中のバフ
        BUNDLES.put(OTHERSIDE_BUFF, List.of(
                member("minecraft:strength", 1),            // 攻撃力アップ
                member("minecraft:speed", 3),               // 俊敏
                member("minecraft:haste", 3),               // 採掘速度上昇
                member("minecraft:regeneration", 3),        // 再生
                member("minecraft:health_boost", 64),       // 体力増強
                member("minecraft:absorption", 64),         // 衝撃吸収
                member("minecraft:saturation", 64),         // 満腹度回復
                member("minecraft:water_breathing", 32),    // 再生
                member("minecraft:night_vision", 0),        // 暗視
                member("minecraft:resistance", 1),          // 耐性
                member("minecraft:jump_boost", 1),          // 跳躍
                member("minecraft:dolphins_grace", 1)       // イルカの好意
        ));

        // 終了後のデバフ
        BUNDLES.put(OTHERSIDE_DEBUFF, List.of(
                member("minecraft:weakness", 3,19200),         // 弱体化
                member("minecraft:mining_fatigue", 1,19200),   // 採掘速度低下
                member("minecraft:hunger", 2,19200),           // 空腹
                member("minecraft:blindness", 0, 200),         // 盲目
                member("minecraft:darkness", 0, 200),          // 暗闇
                member("musicbeacons:low_health", 0, 19200),   // 体力低下
                member("minecraft:slowness", 2, 200)           // 鈍足
        ));
    }


    private static MusicDiscEffect member(String id, int amplifier, int duration, boolean showIcon) {
        return new MusicDiscEffect(MusicEffectType.EFFECT, 1.0F, id, amplifier, duration, false, false, showIcon);
    }
    private static MusicDiscEffect member(String id, int amplifier, int duration) {
        return member(id, amplifier, duration, false);   // 既定は非表示
    }
    private static MusicDiscEffect member(String id, int amplifier) {
        return member(id, amplifier, 0, false);
    }

    /** バンドル名なら中身に展開、そうでなければそのまま1個返す */
    public static List<MusicDiscEffect> expand(MusicDiscEffect effect) {
        List<MusicDiscEffect> members = BUNDLES.get(effect.value());
        if (effect.type() != MusicEffectType.EFFECT || members == null) {
            return List.of(effect);
        }

        List<MusicDiscEffect> result = new ArrayList<>(members.size());
        for (MusicDiscEffect m : members) {
            int duration = m.duration() > 0 ? m.duration() : effect.duration();
            result.add(new MusicDiscEffect(
                    m.type(),
                    m.chance() * effect.chance(),
                    m.value(),
                    m.amplifier() + effect.amplifier(),   // 呼ぶ側の amplifier を加算(通常は0)
                    duration,
                    effect.ambient(), effect.visible(), effect.showIcon() && m.showIcon()));
        }
        return result;
    }

    public static List<MusicDiscEffect> expandAll(List<MusicDiscEffect> effects) {
        List<MusicDiscEffect> result = new ArrayList<>();
        for (MusicDiscEffect e : effects) {
            result.addAll(expand(e));
        }
        return result;
    }
}