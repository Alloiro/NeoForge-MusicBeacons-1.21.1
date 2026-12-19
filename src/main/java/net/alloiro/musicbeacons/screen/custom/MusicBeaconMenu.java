package net.alloiro.musicbeacons.screen.custom;

import net.alloiro.musicbeacons.block.ModBlocks;
import net.alloiro.musicbeacons.block.custom.entity.MusicBeaconEntity;
import net.alloiro.musicbeacons.screen.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.Objects;

public class MusicBeaconMenu extends AbstractContainerMenu {
    public final MusicBeaconEntity blockEntity;
    private final Level level;
    private final ItemStackHandler itemHandler;

    public MusicBeaconMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    public MusicBeaconMenu(int containerId, Inventory inv, BlockEntity blockEntity) {

        super(ModMenuTypes.MUSICBEACON_MENU.get(), containerId);
        this.blockEntity = ((MusicBeaconEntity) blockEntity);
        this.level = inv.player.level();

        if (blockEntity instanceof MusicBeaconEntity be) {
            this.itemHandler = be.inventory;
        } else {
            this.itemHandler = null;
        }

        this.addSlot(new SlotItemHandler(Objects.requireNonNull(this.blockEntity).inventory, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.has(DataComponents.JUKEBOX_PLAYABLE)
                        && !inv.player.getCooldowns().isOnCooldown(stack.getItem());
            }
        });

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

    }

    private static final int BE_INVENTORY_SLOT_COUNT = 1;

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();

            if (index == 0) {
                if (!this.moveItemStackTo(itemstack1, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (itemstack1.has(DataComponents.JUKEBOX_PLAYABLE)) {
                    if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY; // 非レコードは移動させない
                }
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemstack1);
        }
        return itemstack;
    }


    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.MUSICBEACON.get());
    }

    // Register Inventory GUI
    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    // Register PlayerHotbar GUI
    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    private static BlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf extraData) {
        if (extraData == null || inv == null || inv.player == null) {
            return null;
        }
        BlockPos pos = extraData.readBlockPos();
        return inv.player.level().getBlockEntity(pos);
    }
}
