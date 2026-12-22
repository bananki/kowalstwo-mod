package com.kowalstwo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;

public class PiecHutniczyBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public PiecHutniczyBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(LIT, false);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof PiecHutniczyBlockEntity piec) {
                piec.onRemoved(level, pos);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof PiecHutniczyBlockEntity piec)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // 1. Najpierw odbierz gotowy wynik, jeśli jest i gracz ma pustą rękę lub shift
        if (player.isShiftKeyDown() || held.isEmpty()) {
            ItemStack taken = piec.takeOutput();
            if (!taken.isEmpty()) {
                if (!player.getInventory().add(taken)) {
                    player.drop(taken, false);
                }
                player.displayClientMessage(Component.literal("Odebrano: " + taken.getCount() + "x rozgrzana sztabka"), true);
                return InteractionResult.CONSUME;
            }
        }

        // 2. Wrzucanie sztabki żelaza
        if (held.is(Items.IRON_INGOT) && piec.insertInput(held)) {
            player.displayClientMessage(Component.literal("Wrzucono żelazo do pieca"), true);
            return InteractionResult.CONSUME;
        }

        // 3. Wrzucanie paliwa
        if (ForgeHooks.getBurnTime(held, null) > 0 && piec.insertFuel(held)) {
            player.displayClientMessage(Component.literal("Wrzucono paliwo do pieca"), true);
            return InteractionResult.CONSUME;
        }

        // 4. Status pieca
        player.displayClientMessage(Component.literal(piec.getStatusText()), true);
        return InteractionResult.CONSUME;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PiecHutniczyBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, KowalstwoMod.PIEC_HUTNICZY_BE.get(),
                PiecHutniczyBlockEntity::tick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }

        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;

        if (random.nextDouble() < 0.25D) {
            level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.85F, 0.9F + random.nextFloat() * 0.2F, false);
        }

        Direction dir = state.getValue(FACING);
        double offset = 0.53D;
        double spread = random.nextDouble() * 0.4D - 0.2D;
        double px = x + (dir.getStepX() != 0 ? dir.getStepX() * offset : spread);
        double pz = z + (dir.getStepZ() != 0 ? dir.getStepZ() * offset : spread);
        double py = pos.getY() + 0.2D + random.nextDouble() * 0.35D;

        level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0.0D, 0.02D, 0.0D);
        level.addParticle(ParticleTypes.FLAME, px, py, pz, 0.0D, 0.01D, 0.0D);

        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.LAVA, x, pos.getY() + 1.02D, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
