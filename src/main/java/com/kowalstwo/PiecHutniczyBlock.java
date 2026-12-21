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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class PiecHutniczyBlock extends Block implements EntityBlock {
    public PiecHutniczyBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PiecHutniczyBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return type == KowalstwoMod.PIEC_HUTNICZY_BE.get()
                ? (lvl, pos, st, be) -> PiecHutniczyBlockEntity.tick(lvl, pos, st, (PiecHutniczyBlockEntity) be)
                : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof PiecHutniczyBlockEntity piec)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // 1. Odbiór rozgrzanej sztabki (pustą ręką, gdy jest gotowy wynik)
        if (held.isEmpty() && !piec.getOutputItem().isEmpty()) {
            ItemStack taken = piec.takeOutput();
            player.addItem(taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
            player.displayClientMessage(Component.literal("Wyjęto Rozgrzaną Sztabkę!"), true);
            return InteractionResult.CONSUME;
        }

        // 2. Dorzucenie paliwa (węgiel / węgiel drzewny / blok węgla / blaze)
        if (piec.addFuel(held)) {
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.5F, 1.1F);
            player.displayClientMessage(Component.literal("Dodano paliwo (" + piec.getFuel() + " ticków)."), true);
            return InteractionResult.CONSUME;
        }

        // 3. Włożenie sztabki żelaza
        if (held.is(Items.IRON_INGOT) && piec.insertInput(held)) {
            level.playSound(null, pos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.6F, 1.0F);
            player.displayClientMessage(Component.literal("Włożono żelazo (" + piec.getInputItem().getCount() + ")."), true);
            return InteractionResult.CONSUME;
        }

        // 4. Sprawdzenie stanu (pustą ręką, gdy brak wyniku)
        if (held.isEmpty()) {
            int pct = (piec.getProgress() * 100) / PiecHutniczyBlockEntity.COOK_TIME_TOTAL;
            player.displayClientMessage(Component.literal(
                    "Żelazo: " + piec.getInputItem().getCount()
                            + " | Gotowe: " + piec.getOutputItem().getCount()
                            + " | Postęp: " + pct + "% | Paliwo: " + piec.getFuel()
            ), true);
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof PiecHutniczyBlockEntity piec && piec.getFuel() > 0 && !piec.getInputItem().isEmpty()) {
            if (level instanceof ServerLevel) return;
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0, 0.03, 0);
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0.01, 0);
        }
    }
}
