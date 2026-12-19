package net.alloiro.musicbeacons.block.custom;

import com.mojang.serialization.MapCodec;
import net.alloiro.musicbeacons.block.custom.entity.ModBlockEntity;
import net.alloiro.musicbeacons.block.custom.entity.MusicBeaconEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class MusicBeaconBlock extends BaseEntityBlock {
    public static final MapCodec<MusicBeaconBlock> CODEC = simpleCodec(MusicBeaconBlock::new);


    public MusicBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    //BLOCK ENTITY

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MusicBeaconEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.getBlock() != newState.getBlock()) {
            if (level.getBlockEntity(pos) instanceof MusicBeaconEntity musicBeaconsBlockEntity) {
                musicBeaconsBlockEntity.onDiscRemoved(musicBeaconsBlockEntity.inventory.getStackInSlot(0));
                musicBeaconsBlockEntity.drops();
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isSpectator()) {
            return ItemInteractionResult.CONSUME;
        }

        if (!(level.getBlockEntity(pos) instanceof MusicBeaconEntity musicBeaconEntity)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (player.isCrouching()) {
            if (!level.isClientSide()) {
                ((ServerPlayer) player).openMenu(
                        new SimpleMenuProvider(musicBeaconEntity, Component.literal("musicbeacon")),
                        pos
                );
            }
            return ItemInteractionResult.SUCCESS;
        }

        if (!level.isClientSide()) {
            if (musicBeaconEntity.inventory.getStackInSlot(0).isEmpty()
                    && stack.has(DataComponents.JUKEBOX_PLAYABLE)) {
                musicBeaconEntity.inventory.insertItem(0, stack.copyWithCount(1), false
                );
                stack.shrink(1);
                musicBeaconEntity.setChanged();
                return ItemInteractionResult.SUCCESS;
            }
            if (stack.isEmpty()) {
                ItemStack oldDisc =
                        musicBeaconEntity.inventory.getStackInSlot(0).copy();
                ItemStack extracted =
                        musicBeaconEntity.inventory.extractItem(0, 1, false);
                musicBeaconEntity.onDiscRemoved(oldDisc);
                if (!extracted.isEmpty()) {
                    player.setItemInHand(hand, extracted);
                    musicBeaconEntity.setChanged();
                }
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // あなたのBlockEntityTypeの登録名に合わせてキャスト（ModBlockEntities.MUSICBEACON_BE.get() など）
        return createTickerHelper(type, ModBlockEntity.MUSICBEACON_BE.get(),MusicBeaconEntity::tick);
    }
}
