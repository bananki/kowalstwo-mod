package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class HartowanieEvents {
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.WATER_CAULDRON)) {
            return;
        }

        int levelValue = state.getValue(LayeredCauldronBlock.LEVEL);
        if (levelValue <= 0) {
            return;
        }

        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        ItemStack result = ItemStack.EMPTY;

        if (held.is(KowalstwoMod.ROZGRZANA_SZTABKA.get())) {
            result = new ItemStack(KowalstwoMod.STALOWA_SZTABKA.get());
        } else if (held.is(KowalstwoMod.OSTRZE_MIECZA.get())) {
            result = new ItemStack(KowalstwoMod.HARTOWANE_OSTRZE.get());
        }

        if (result.isEmpty()) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));

        if (level.isClientSide) {
            return;
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }

        LayeredCauldronBlock.lowerFillLevel(state, level, pos);

        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.9F, 1.2F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.POOF,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.95D,
                    pos.getZ() + 0.5D,
                    14, 0.25D, 0.15D, 0.25D, 0.03D
            );
        }
    }
}
