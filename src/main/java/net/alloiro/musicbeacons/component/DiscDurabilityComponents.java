package net.alloiro.musicbeacons.component;

import net.alloiro.musicbeacons.block.custom.entity.MusicDiscBuffs;
import net.minecraft.core.component.DataComponents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import static net.alloiro.musicbeacons.block.custom.entity.MusicDiscBuffs.all;

/**
 * 起動時に、MusicDiscBuffs に登録した全ディスクへ「最大耐久」を持たせる。
 * バニラのディスクのままで、バニラ標準の耐久バーと F3+H の「耐久値」表示が出る。
 */
@EventBusSubscriber(modid = "musicbeacons")
public class DiscDurabilityComponents {

    @SubscribeEvent
    public static void onModifyDefaults(ModifyDefaultComponentsEvent event) {
        all().forEach((item, data) -> {
            if (data.maxDurability() > 0) {
                event.modify(item, builder -> builder
                        .set(DataComponents.MAX_DAMAGE, data.maxDurability())
                        .set(DataComponents.DAMAGE, 0));
            }
        });
    }
}