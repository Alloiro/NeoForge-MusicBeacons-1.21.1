package net.alloiro.musicbeacons.block.custom.entity;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MusicDiscBuffs {

    private static final Map<Item, MusicDiscData> DISCS = new HashMap<>();

    static {

        DISCS.put(Items.MUSIC_DISC_13, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                        1.00F,
                        "musicbeacons:disc13_fog",
                        0,
                        35,
                        false,
                        false,
                        true
                )
        )));

        DISCS.put(Items.MUSIC_DISC_CAT, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.REMOVE_ENTITY,
                        0.90F,
                        "minecraft:creeper",
                        1,
                        0,
                        false,
                        false,
                        false
                )
        )));

        DISCS.put(Items.MUSIC_DISC_BLOCKS, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                        1.00F,
                        "minecraft:resistance",
                        0,
                        200,
                        false,
                        false,
                        false
                )
        )));

        DISCS.put(Items.MUSIC_DISC_CHIRP, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.RADAR,
                        1.00F,
                        "musicbeacons:chirp",
                        0,
                        0,
                        false,
                        false,
                        false
                    )),
                List.of(),
                        0,100
                ));

        DISCS.put(Items.MUSIC_DISC_CREATOR, new MusicDiscData(
                List.of(
        )));

        DISCS.put(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, new MusicDiscData(
                List.of(
        )));

        DISCS.put(Items.MUSIC_DISC_FAR, new MusicDiscData
                (List.of(
        )));

        DISCS.put(Items.MUSIC_DISC_MALL, new MusicDiscData(List.of(


        )));

        DISCS.put(Items.MUSIC_DISC_MELLOHI, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_STAL, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_STRAD, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_WARD, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_11, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                            1.00F,
                            "minecraft:weakness",
                            0,
                            200,
                            false,
                            false,
                            false
                )

        )));

        DISCS.put(Items.MUSIC_DISC_WAIT, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                            0.50F,
                            "minecraft:slowness",
                            0,
                            100,
                            false,
                            false,
                            false
                )
        )));

        DISCS.put(Items.MUSIC_DISC_OTHERSIDE, new MusicDiscData(
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                            1.00F,
                             "musicbeacons:otherside_buff",
                            0,
                            35,
                            true,
                            false,
                            true)),
                List.of(
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                            1.00F,
                            "musicbeacons:otherside_daze",
                            0,
                            100,
                            false,
                            false,
                            false),
                    new MusicDiscEffect(
                        MusicEffectType.EFFECT,
                            1.00F,
                            "musicbeacons:otherside_debuff",
                            0, 19200,
                            false,
                            false,
                            true)),
                19200,195
        ));

        DISCS.put(Items.MUSIC_DISC_RELIC, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_5, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_PIGSTEP, new MusicDiscData(List.of(

        )));

        DISCS.put(Items.MUSIC_DISC_PRECIPICE, new MusicDiscData(List.of(

        )));

    }

    public static MusicDiscData getData(ItemStack stack) {
        return DISCS.get(stack.getItem());
    }

    public static Map<Item, MusicDiscData> all() {
        return Collections.unmodifiableMap(DISCS);
    }
}
