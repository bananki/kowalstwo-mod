package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class KowadloBlockEntity extends BlockEntity {
    private ItemStack storedItem = ItemStack.EMPTY;
    private int hits = 0;

    public KowadloBlockEntity(BlockPos pos, BlockState state) {
        super(KowalstwoMod.KOWADLO_BE.get(), pos, state);
    }

    public ItemStack getStoredItem() {
        return storedItem;
    }

    public void setStoredItem(ItemStack stack) {
        this.storedItem = stack;
        this.hits = 0;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public int getHits() {
        return hits;
    }

    public int getRequiredHits() {
        if (storedItem.isEmpty()) {
            return KucieBalance.getRequiredHits(ItemStack.EMPTY);
        }
        return KucieBalance.getRequiredHits(storedItem);
    }

    public boolean addHit() {
        this.hits++;
        setChanged();

        if (level != null && !level.isClientSide) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.CRIT,
                        worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 1.05D,
                        worldPosition.getZ() + 0.5D,
                        10, 0.22D, 0.12D, 0.22D, 0.18D
                );
                serverLevel.sendParticles(
                        ParticleTypes.FLAME,
                        worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 1.02D,
                        worldPosition.getZ() + 0.5D,
                        5, 0.15D, 0.08D, 0.15D, 0.02D
                );
            }
            level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.75F, 1.15F + (hits * 0.06F));
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        return this.hits >= getRequiredHits();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Hits", hits);
        if (!storedItem.isEmpty()) {
            tag.put("StoredItem", storedItem.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.hits = tag.getInt("Hits");
        if (tag.contains("StoredItem")) {
            this.storedItem = ItemStack.of(tag.getCompound("StoredItem"));
        } else {
            this.storedItem = ItemStack.EMPTY;
        }
    }
}
