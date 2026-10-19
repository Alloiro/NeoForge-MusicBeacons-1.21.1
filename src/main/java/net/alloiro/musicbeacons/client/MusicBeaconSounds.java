
package net.alloiro.musicbeacons.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class MusicBeaconSounds {

    private static final Map<BlockPos, SoundInstance> PLAYING_SOUNDS = new HashMap<>();

    public static void handle(BlockPos pos, ResourceLocation soundId, boolean playing) {
        Minecraft minecraft = Minecraft.getInstance();

        BlockPos key = pos.immutable();

        if (!playing) {
            SoundInstance oldSound = PLAYING_SOUNDS.remove(key);

            if (oldSound != null) {
                minecraft.getSoundManager().stop(oldSound);
            }

            return;
        }

        SoundInstance oldSound = PLAYING_SOUNDS.remove(key);

        if (oldSound != null) {
            minecraft.getSoundManager().stop(oldSound);
        }

        SoundEvent soundEvent = BuiltInRegistries.SOUND_EVENT.get(soundId);

        if (soundEvent == null) {
            return;
        }

        SoundInstance sound = new SimpleSoundInstance(soundEvent, SoundSource.RECORDS, 4.0F, 1.0F, RandomSource.create(), key);

        PLAYING_SOUNDS.put(key, sound);
        minecraft.getSoundManager().play(sound);
    }
}