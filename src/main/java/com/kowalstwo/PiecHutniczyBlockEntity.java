package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PiecHutniczyBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler itemHandler = new ItemStackHandler(3);
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 100;
    private int burnTime = 0;

    public PiecHutniczyBlockEntity(BlockPos pos, BlockState state) {
        super(KowalstwoMod.PIEC_HUTNICZY_BE.get(), pos, state);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> PiecHutniczyBlockEntity.this.progress;
                    case 1 -> PiecHutniczyBlockEntity.this.burnTime;
                    case 2 -> PiecHutniczyBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> PiecHutniczyBlockEntity.this.progress = value;
                    case 1 -> PiecHutniczyBlockEntity.this.burnTime = value;
                    case 2 -> PiecHutniczyBlockEntity.this.maxProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.kowalstwo.piec_hutniczy");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new PiecHutniczyMenu(id, playerInventory, this, this.data);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("burnTime", burnTime);
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        burnTime = tag.getInt("burnTime");
        progress = tag.getInt("progress");
    }

    public void onRemoved(Level level, BlockPos pos) {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, inventory);
    }

    private static ItemStack getRecipeResult(ItemStack input) {
        if (input.is(Items.IRON_INGOT)) {
            return new ItemStack(KowalstwoMod.ROZGRZANA_SZTABKA.get());
        }
        return ItemStack.EMPTY;
    }

    private boolean canCraft() {
        ItemStack input = itemHandler.getStackInSlot(0);
        ItemStack output = itemHandler.getStackInSlot(2);
        ItemStack result = getRecipeResult(input);
        if (result.isEmpty()) {
            return false;
        }
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void craftItem() {
        ItemStack result = getRecipeResult(itemHandler.getStackInSlot(0));
        if (result.isEmpty()) {
            return;
        }
        itemHandler.extractItem(0, 1, false);
        ItemStack output = itemHandler.getStackInSlot(2);
        if (output.isEmpty()) {
            itemHandler.setStackInSlot(2, result.copy());
        } else {
            output.grow(result.getCount());
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PiecHutniczyBlockEntity be) {
        boolean wasLit = state.getValue(BlockStateProperties.LIT);
        boolean canCraft = be.canCraft();
        boolean changed = false;

        if (be.burnTime > 0) {
            be.burnTime--;
            changed = true;
        }

        if (canCraft) {
            if (be.burnTime <= 0) {
                ItemStack fuelStack = be.itemHandler.getStackInSlot(1);
                int burn = ForgeHooks.getBurnTime(fuelStack, null);
                if (burn > 0) {
                    be.burnTime = burn;
                    be.itemHandler.extractItem(1, 1, false);
                    changed = true;
                }
            }

            if (be.burnTime > 0) {
                be.progress++;
                changed = true;
                if (be.progress >= be.maxProgress) {
                    be.craftItem();
                    be.progress = 0;
                }
            } else if (be.progress > 0) {
                be.progress = 0;
                changed = true;
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            changed = true;
        }

        boolean isLit = be.burnTime > 0;
        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, isLit), 3);
            changed = true;
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }
}
