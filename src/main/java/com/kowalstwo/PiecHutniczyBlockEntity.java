package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PiecHutniczyBlockEntity extends BlockEntity {
    public static final int COOK_TIME_TOTAL = 200; // 10 sekund

    private ItemStack inputItem = ItemStack.EMPTY;
    private ItemStack outputItem = ItemStack.EMPTY;
    private int fuel = 0;
    private int progress = 0;

    public PiecHutniczyBlockEntity(BlockPos pos, BlockState state) {
        super(KowalstwoMod.PIEC_HUTNICZY_BE.get(), pos, state);
    }

    public ItemStack getInputItem() {
        return inputItem;
    }

    public ItemStack getOutputItem() {
        return outputItem;
    }

    public int getFuel() {
        return fuel;
    }

    public int getProgress() {
        return progress;
    }

    public boolean addFuel(ItemStack held) {
        int add = 0;
        if (held.is(Items.COAL)) add = 400;
        else if (held.is(Items.CHARCOAL)) add = 400;
        else if (held.is(Items.COAL_BLOCK)) add = 4000;
        else if (held.is(Items.BLAZE_POWDER)) add = 600;
        else if (held.is(Items.BLAZE_ROD)) add = 1200;

        if (add <= 0 || fuel > 4000) return false;
        held.shrink(1);
        fuel += add;
        setChanged();
        return true;
    }

    public boolean insertInput(ItemStack held) {
        if (!held.is(Items.IRON_INGOT)) return false;
        if (!inputItem.isEmpty() && (!inputItem.is(Items.IRON_INGOT) || inputItem.getCount() >= inputItem.getMaxStackSize())) {
            return false;
        }
        if (inputItem.isEmpty()) {
            inputItem = held.split(1);
        } else {
            inputItem.grow(1);
            held.shrink(1);
        }
        setChanged();
        return true;
    }

    public ItemStack takeOutput() {
        if (outputItem.isEmpty()) return ItemStack.EMPTY;
        ItemStack copy = outputItem.copy();
        outputItem = ItemStack.EMPTY;
        setChanged();
        return copy;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PiecHutniczyBlockEntity be) {
        if (level.isClientSide) return;

        boolean canSmelt = !be.inputItem.isEmpty()
                && be.inputItem.is(Items.IRON_INGOT)
                && (be.outputItem.isEmpty() || (be.outputItem.is(KowalstwoMod.ROZGRZANA_SZTABKA.get())
                && be.outputItem.getCount() < be.outputItem.getMaxStackSize()));

        boolean changed = false;

        if (canSmelt && be.fuel > 0) {
            be.fuel--;
            be.progress++;
            changed = true;

            if (be.progress >= COOK_TIME_TOTAL) {
                be.progress = 0;
                be.inputItem.shrink(1);
                if (be.outputItem.isEmpty()) {
                    be.outputItem = new ItemStack(KowalstwoMod.ROZGRZANA_SZTABKA.get());
                } else {
                    be.outputItem.grow(1);
                }
            }
        } else if (be.progress > 0) {
            be.progress = Math.max(0, be.progress - 2);
            changed = true;
        }

        if (changed) {
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Fuel", fuel);
        tag.putInt("Progress", progress);
        if (!inputItem.isEmpty()) tag.put("Input", inputItem.save(new CompoundTag()));
        if (!outputItem.isEmpty()) tag.put("Output", outputItem.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        fuel = tag.getInt("Fuel");
        progress = tag.getInt("Progress");
        inputItem = tag.contains("Input") ? ItemStack.of(tag.getCompound("Input")) : ItemStack.EMPTY;
        outputItem = tag.contains("Output") ? ItemStack.of(tag.getCompound("Output")) : ItemStack.EMPTY;
    }
}
