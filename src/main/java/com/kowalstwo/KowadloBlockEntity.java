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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class KowadloBlockEntity extends BlockEntity {
    private ItemStack workItem = ItemStack.EMPTY;
    private int hits = 0;

    public KowadloBlockEntity(BlockPos pos, BlockState state) {
        super(KowalstwoMod.KOWADLO_BE.get(), pos, state);
    }

    public boolean hasWorkItem() {
        return !workItem.isEmpty();
    }

    public ItemStack getStoredItem() {
        return workItem;
    }

    public ItemStack getWorkItem() {
        return workItem;
    }

    public void setWorkItem(ItemStack stack) {
        this.workItem = stack;
        this.hits = 0;
        sync();
    }

    public ItemStack takeWorkItem() {
        ItemStack copy = this.workItem;
        this.workItem = ItemStack.EMPTY;
        this.hits = 0;
        sync();
        return copy;
    }

    public void hitWithHammer(Player player, ItemStack hammer, InteractionHand hand) {
        if (level == null || workItem.isEmpty()) {
            return;
        }

        int required = KucieBalance.getRequiredHits(workItem);
        hits++;

        float pitch = 0.85F + Math.min(hits, required) * 0.08F;
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.9F, pitch);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5,
                    8, 0.15, 0.08, 0.15, 0.05
            );
        }

        if (!player.getAbilities().instabuild) {
            hammer.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }

        if (hits >= required) {
            ItemStack result = KucieBalance.getCraftResult(workItem);
            if (!result.isEmpty()) {
                this.workItem = result;
                this.hits = 0;
                level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.0F, 1.2F);
            }
        }

        sync();
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!workItem.isEmpty()) {
            tag.put("WorkItem", workItem.save(new CompoundTag()));
        }
        tag.putInt("Hits", hits);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        workItem = tag.contains("WorkItem") ? ItemStack.of(tag.getCompound("WorkItem")) : ItemStack.EMPTY;
        hits = tag.getInt("Hits");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
