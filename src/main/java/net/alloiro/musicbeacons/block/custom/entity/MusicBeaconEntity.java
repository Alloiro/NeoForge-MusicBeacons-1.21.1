package net.alloiro.musicbeacons.block.custom.entity;

import net.alloiro.musicbeacons.network.MusicSoundPayload;
import net.alloiro.musicbeacons.screen.custom.MusicBeaconMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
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
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.JukeboxPlayable;

import java.util.List;


public class MusicBeaconEntity extends BlockEntity implements MenuProvider {

    private ItemStack playingDisc = ItemStack.EMPTY;

    private static final int COOLDOWN_TICKS = 600;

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
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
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

    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    private int tickCounter = 0;

    public static void tick(Level level, BlockPos pos, BlockState state, MusicBeaconEntity blockEntity) {
        if (level.isClientSide) {
            return;
        }

        ItemStack stack = blockEntity.inventory.getStackInSlot(0);

        if (stack.isEmpty()) {
            return;
        }

        if (!ItemStack.matches(blockEntity.playingDisc, stack)) {
            blockEntity.startMusic((ServerLevel) level, pos, stack);
            blockEntity.playingDisc = stack.copy();
        }

        MusicDiscData data = MusicDiscBuffs.getData(stack);
        System.out.println(data);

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
                chunkPos.getMinBlockX(),
                level.getMinBuildHeight(),
                chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1,
                level.getMaxBuildHeight(),
                chunkPos.getMaxBlockZ() + 1
        );

        List<Player> players = level.getEntitiesOfClass(Player.class, chunkBounds);

        for (MusicDiscEffect effect : MusicEffectBundles.expandAll(data.effects())) {

//            System.out.println(effect.type());
//            System.out.println(effect.value());

            if (level.random.nextFloat() > effect.chance()) {
                continue;
            }

            if (effect.type() == MusicEffectType.EFFECT) {

                Holder<MobEffect> mobEffect =
                        BuiltInRegistries.MOB_EFFECT
                                .getHolder(ResourceLocation.parse(effect.value()))
                                .orElse(null);

                if (mobEffect == null) {
                    continue;
                }

                for (Player player : players) {
                    player.addEffect(
                            new MobEffectInstance(
                                    mobEffect,
                                    effect.duration(),
                                    effect.amplifier(),
                                    effect.ambient(),
                                    effect.visible(),
                                    effect.showIcon()
                            )
                    );
                }
            }

            if (effect.type() == MusicEffectType.SPAWN_ENTITY) {

                EntityType<?> targetType =
                        BuiltInRegistries.ENTITY_TYPE.get(
                                ResourceLocation.parse(effect.value())
                        );

                List<Entity> entities = level.getEntitiesOfClass(
                        Entity.class,
                        chunkBounds,
                        entity -> entity.getType() == targetType
                );

                if (entities.size() >= effect.amplifier()) {
                    continue;
                }

                Entity entity = targetType.create(level);

                if (entity == null) {
                    continue;
                }

                entity.moveTo(
                        pos.getX() + 0.5D,
                        pos.getY() + 1.0D,
                        pos.getZ() + 0.5D,
                        level.random.nextFloat() * 360.0F,
                        0.0F
                );

                if (entity instanceof Cat cat) {

                    CatVariant variant =
                            BuiltInRegistries.CAT_VARIANT
                                    .stream()
                                    .skip(level.random.nextInt(
                                            BuiltInRegistries.CAT_VARIANT.size()
                                    ))
                                    .findFirst()
                                    .orElse(null);

                    if (variant != null) {
                        cat.setVariant(
                                BuiltInRegistries.CAT_VARIANT.wrapAsHolder(variant)
                        );
                    }
                }

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.addFreshEntity(entity);
                }
            }


            if (effect.type() == MusicEffectType.REMOVE_ENTITY) {

                EntityType<?> targetType =
                        BuiltInRegistries.ENTITY_TYPE.get(
                                ResourceLocation.parse(effect.value())
                        );

                for (Entity entity : level.getEntitiesOfClass(Entity.class, chunkBounds, entity -> entity.getType() == targetType)) {
                    entity.discard();
                }
            }

        }
    }

    public void onDiscRemoved(ItemStack disc) {

        System.out.println("onDiscRemoved");

        if (level == null || level.isClientSide) {
            return;
        }

        stopMusic();


        playingDisc = ItemStack.EMPTY;

        ServerLevel serverLevel = (ServerLevel) level;

        MusicDiscData data = MusicDiscBuffs.getData(disc);

        if (data == null) {
            return;
        }

        applyAfterEffects(serverLevel, data, disc);

        for (MusicDiscEffect effect : data.effects()) {

            if (effect.type() != MusicEffectType.REMOVE_ENTITY) {
                continue;
            }

            EntityType<?> targetType =
                    BuiltInRegistries.ENTITY_TYPE.get(
                            ResourceLocation.parse(effect.value())
                    );

            for (Entity entity : serverLevel.getAllEntities()) {

                if (entity.getType() != targetType) {
                    continue;
                }

                entity.discard();
            }
        }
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

        // エンダーパール式クールタイムを付与
        if (!disc.isEmpty()) {
            for (ServerPlayer player : players) {
                player.getCooldowns().addCooldown(disc.getItem(), COOLDOWN_TICKS);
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

}

