package net.alloiro.musicbeacons.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import java.util.HashMap;
import java.util.Map;

public class DiskColorCache {
    private static final Map<Item, int[] > COLOR_MAP = new HashMap<>();

        public  static  void initializeCache(){

            for(Item item : BuiltInRegistries.ITEM){

                JukeboxPlayable playable = new ItemStack(item).get(DataComponents.JUKEBOX_PLAYABLE);

                if (playable != null){
                    //Get Item Name
                    ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(item);

                    ResourceLocation path = ResourceLocation.fromNamespaceAndPath(
                            itemKey.getNamespace(),
                            "textures/item/" + itemKey.getPath() + ".png"
                    );

                    int[] colors = TextureAnalyzer.getColorsForDisc(path);
                    COLOR_MAP.put(item, colors);
                }

            }
        }

    public static int[] getColors(Item  item) {
        return  COLOR_MAP.getOrDefault(item, new int[0]);
    }

}