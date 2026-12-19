package net.alloiro.musicbeacons.util;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.LinkedHashSet;

public class TextureAnalyzer {

    public static int[] getColorsForDisc(ResourceLocation location) {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        LinkedHashSet<Integer> colors = new LinkedHashSet<>();

        //Can use the location directly (Mod ID has already been identified).
        try (InputStream is = manager.getResourceOrThrow(location).open()) {
            BufferedImage image = ImageIO.read(is);

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int argb = image.getRGB(x, y);

                    if ((argb >> 24 & 0xFF) > 0) {
                        // Not Alpha RGB
                        colors.add(argb & 0xFFFFFF);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return colors.stream().mapToInt(Integer::intValue).toArray();
    }
}