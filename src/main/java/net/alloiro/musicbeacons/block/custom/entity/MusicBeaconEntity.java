package net.alloiro.musicbeacons.block.custom.entity;

import net.alloiro.musicbeacons.network.MusicSoundPayload;
import net.alloiro.musicbeacons.radar.RadarCache;
import net.alloiro.musicbeacons.radar.RadarKind;
import net.alloiro.musicbeacons.screen.custom.MusicBeaconMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.JukeboxPlayable;

import java.util.List;

import static net.alloiro.musicbeacons.block.custom.entity.MusicDiscEffectApplier.*;
import static net.alloiro.musicbeacons.client.ClientDiscColorEvents.discColors;


public class MusicBeaconEntity extends BlockEntity implements MenuProvider {

    public ItemStack playingDisc = ItemStack.EMPTY;

    private ResourceLocation playingSoundId;

    public final ItemStackHandler inventory = new ItemStackHandler(1    ) {
        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
            }
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.has(DataComponents.JUKEBOX_PLAYABLE);
        }
    };

    public MusicBeaconEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntity.MUSICBEACON_BE.get(), pos, blockState);
    }

    public void clearContents() {
        inventory.setStackInSlot(0, ItemStack.EMPTY);
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(inventory.getSlots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            inv.setItem(i, inventory.getStackInSlot(i));
        }

        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        if (radarKind != null) {
            tag.putString("radarKind", radarKind.name());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        radarKind = null;
        if (tag.contains("radarKind")) {
            try {
                radarKind = RadarKind.valueOf(tag.getString("radarKind"));
            } catch (IllegalArgumentException ignored) {
                // 古い名前などは、無視する
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Musicbeacon");
    }

    private void startMusic(ServerLevel level, BlockPos pos, ItemStack stack) {
        JukeboxPlayable playable = stack.get(DataComponents.JUKEBOX_PLAYABLE);

        if (playable == null) {
            return;
        }

        playable.song().unwrap(level.registryAccess()).ifPresent(song -> {
            SoundEvent soundEvent = song.value().soundEvent().value();
            ResourceLocation soundId = BuiltInRegistries.SOUND_EVENT.getKey(soundEvent);

            if (soundId == null) {
                return;
            }

            stopMusic();

            playingSoundId = soundId;
            PacketDistributor.sendToAllPlayers(new MusicSoundPayload(pos, soundId, true));
        });
    }

    public void stopMusic() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        stopMusic(serverLevel, worldPosition);
    }

    private void stopMusic(ServerLevel level, BlockPos pos) {
        if (playingSoundId == null) {
            return;
        }

        PacketDistributor.sendToAllPlayers(new MusicSoundPayload(pos, playingSoundId, false));
        playingSoundId = null;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new MusicBeaconMenu(id, inv, this);
    }


    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @NotNull
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("inventory", inventory.serializeNBT(registries));
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.deserializeNBT(
                registries,
                tag.getCompound("inventory")
        );
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookup) {
        super.onDataPacket(net, pkt, lookup);

        if (level != null) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    private int tickCounter = 0;

    public static void tick(Level level, BlockPos pos, BlockState state, MusicBeaconEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        ItemStack stack = blockEntity.inventory.getStackInSlot(0);
        if (stack.isEmpty()) {
            if (!blockEntity.playingDisc.isEmpty()) {
                blockEntity.onDiscRemoved(blockEntity.playingDisc);
            }
            return;
        }

        boolean isSameDisc = !blockEntity.playingDisc.isEmpty()
                && blockEntity.playingDisc.is(stack.getItem());

        if (!isSameDisc) {
            if (!blockEntity.playingDisc.isEmpty()) {
                blockEntity.onDiscRemoved(blockEntity.playingDisc); // 差し替え検知
            }
            blockEntity.startMusic(serverLevel, pos, stack);
            blockEntity.playingDisc = stack.copy();
        } else {
            // 同じディスクなら、再生し直さずにplayingDisc側の耐久値だけを現在のstackに追従させる
            blockEntity.playingDisc = stack.copy();
        }

        MusicDiscData data = MusicDiscBuffs.getData(stack);
        if (data == null) {
            return;
        }

        blockEntity.tickCounter++;
        if (blockEntity.tickCounter < 20) {
            return;
        }
        blockEntity.tickCounter = 0;

        ChunkPos chunkPos = new ChunkPos(pos);
        AABB chunkBounds = new AABB(
                chunkPos.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1, serverLevel.getMaxBuildHeight(), chunkPos.getMaxBlockZ() + 1
        );

        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, chunkBounds);
        List<Entity> chunkEntities = serverLevel.getEntitiesOfClass(Entity.class, chunkBounds);

        // 常時効果・エンティティ処理の実行
        applyEffects(serverLevel, pos, players, data, chunkEntities, serverLevel.random);

       // 耐久値の減算処理 (バニラの DAMAGE / MAX_DAMAGE を使う)
        if (stack.isDamageableItem()) {   // MAX_DAMAGE と DAMAGE を持つディスクだけ消耗する
            int newDamage = stack.getDamageValue() + 1;

            if (newDamage >= stack.getMaxDamage()) {
                blockEntity.inventory.setStackInSlot(0, ItemStack.EMPTY);
            } else {
                stack.setDamageValue(newDamage);
                blockEntity.setChanged();
                serverLevel.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
            }
        }
    }

    public void onDiscRemoved(ItemStack disc) {
        if (level == null || level.isClientSide) {
            return;
        }

        stopMusic();
        playingDisc = ItemStack.EMPTY;

        ServerLevel serverLevel = (ServerLevel) level;
        MusicDiscData data = MusicDiscBuffs.getData(disc);

        setRadarKind(null);

        if (data == null) {
            return;
        }

        ChunkPos chunkPos = new ChunkPos(worldPosition);
        AABB chunkBounds = new AABB(
                chunkPos.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1, serverLevel.getMaxBuildHeight(), chunkPos.getMaxBlockZ() + 1
        );
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, chunkBounds);

        // 手動で抜かれたときも終了時効果を発動
        applyAfterEffects(serverLevel, data, disc);
    }

    private void applyAfterEffects(ServerLevel level, MusicDiscData data, ItemStack disc) {
        ChunkPos chunkPos = new ChunkPos(worldPosition);

        AABB bounds = new AABB(
                chunkPos.getMinBlockX(),
                level.getMinBuildHeight(),
                chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1,
                level.getMaxBuildHeight(),
                chunkPos.getMaxBlockZ() + 1
        );

        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, bounds);
        MusicDiscEffectApplier.applyAfterEffects(players, data, level.random);

        // クールタイムを付ける
        if (data.cooldownTicks() > 0 && !disc.isEmpty()) {
            for (ServerPlayer player : players) {
                player.getCooldowns().addCooldown(disc.getItem(), data.cooldownTicks());
            }
        }
    }

    private void stopMusic(Level level, BlockPos pos) {

        level.levelEvent(
                null,
                1011,
                pos,
                0
        );
    }

    @Nullable
    private RadarKind radarKind;   // 再生中に決めた、光らせる種類。再生していないときは null

    public final RadarCache radarCache = new RadarCache();

    @Nullable
    public RadarKind getRadarKind() {
        return radarKind;
    }

    public void setRadarKind(@Nullable RadarKind kind) {
        this.radarKind = kind;
        setChanged();
    }

}

