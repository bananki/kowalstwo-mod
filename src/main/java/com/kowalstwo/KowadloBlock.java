package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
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

        // 1. Uderzenie młotem kowalskim
        if (held.is(KowalstwoMod.MLOT_KOWALSKI.get())) {
            if (!kowadlo.getStoredItem().is(KowalstwoMod.ROZGRZANA_SZTABKA.get())) {
                player.displayClientMessage(Component.literal("Najpierw połóż Rozgrzaną Sztabkę na kowadle."), true);
                return InteractionResult.CONSUME;
            }

            held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.9F, 1.2F);

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.LAVA,
                        pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                        8, 0.15, 0.08, 0.15, 0.02);
            }

            boolean finished = kowadlo.addHit();
            if (finished) {
                kowadlo.setStoredItem(new ItemStack(KowalstwoMod.OSTRZE_MIECZA.get()));
                level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.4F);
                player.displayClientMessage(Component.literal("Wykuto Ostrze Miecza! Kliknij prawym (pustą ręką), aby odebrać."), true);
            } else {
                player.displayClientMessage(Component.literal("Kucie: " + kowadlo.getHits() + "/" + KowadloBlockEntity.REQUIRED_HITS), true);
            }
            return InteractionResult.CONSUME;
        }

        // 2. Położenie rozgrzanej sztabki
        if (held.is(KowalstwoMod.ROZGRZANA_SZTABKA.get()) && kowadlo.getStoredItem().isEmpty()) {
            ItemStack one = held.split(1);
            kowadlo.setStoredItem(one);
            level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5F, 1.5F);
            player.displayClientMessage(Component.literal("Położono sztabkę. Uderz Młotem Kowalskim!"), true);
            return InteractionResult.CONSUME;
        }

        // 2b. Złożenie miecza: kliknij Rękojeścią na kowadło, gdy leży na nim Ostrze Miecza
        if (held.is(KowalstwoMod.REKOJESC.get()) && kowadlo.getStoredItem().is(KowalstwoMod.OSTRZE_MIECZA.get())) {
            held.shrink(1);
            kowadlo.setStoredItem(new ItemStack(KowalstwoMod.KOWALSKI_MIECZ.get()));
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.9F, 1.1F);
            player.displayClientMessage(Component.literal("Złożono Kowalski Miecz! Kliknij prawym (pustą ręką), aby odebrać."), true);
            return InteractionResult.CONSUME;
        }

        // 3. Odebranie przedmiotu z kowadła
        if (held.isEmpty() && !kowadlo.getStoredItem().isEmpty()) {
            ItemStack output = kowadlo.getStoredItem().copy();
            kowadlo.setStoredItem(ItemStack.EMPTY);
            player.addItem(output);
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }
}
