package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class KowadloBlock extends Block implements EntityBlock {
    public KowadloBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KowadloBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                   InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof KowadloBlockEntity kowadlo)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // Uderzenie młotem kowalskim
        if (held.is(KowalstwoMod.MLOT_KOWALSKI.get())) {
            if (!kowadlo.hasWorkItem()) {
                return InteractionResult.CONSUME;
            }
            kowadlo.hitWithHammer(player, held, hand);
            return InteractionResult.CONSUME;
        }

        // Odłożenie materiału na kowadło
        if (!kowadlo.hasWorkItem() && isAllowedInput(held)) {
            ItemStack single = held.copy();
            single.setCount(1);
            kowadlo.setWorkItem(single);

            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }

            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
            player.displayClientMessage(Component.translatable("message.kowalstwo.placed_ingot"), true);
            return InteractionResult.CONSUME;
        }

        // Odebranie przedmiotu pustą ręką (jeśli nic nie było bite albo gotowe)
        if (held.isEmpty() && kowadlo.hasWorkItem()) {
            ItemStack extracted = kowadlo.takeWorkItem();
            if (!player.getInventory().add(extracted)) {
                player.drop(extracted, false);
            }
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }

    private static boolean isAllowedInput(ItemStack stack) {
        return stack.is(KowalstwoMod.STALOWA_SZTABKA.get())
                || stack.is(KowalstwoMod.ROZGRZANA_SZTABKA.get())
                || stack.is(KowalstwoMod.HARTOWANE_OSTRZE.get())
                || stack.is(Items.COPPER_INGOT)
                || stack.is(Items.GOLD_INGOT);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof KowadloBlockEntity kowadlo && kowadlo.hasWorkItem()) {
                Block.popResource(level, pos, kowadlo.takeWorkItem());
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
