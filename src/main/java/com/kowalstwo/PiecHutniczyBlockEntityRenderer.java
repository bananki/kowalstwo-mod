package com.kowalstwo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PiecHutniczyBlockEntityRenderer implements BlockEntityRenderer<PiecHutniczyBlockEntity> {
    public PiecHutniczyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PiecHutniczyBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack input = be.getInputItem();
        if (input.isEmpty()) {
            return;
        }

        Level level = be.getLevel();
        boolean isLit = be.getBlockState().hasProperty(BlockStateProperties.LIT)
                && be.getBlockState().getValue(BlockStateProperties.LIT);

        Direction facing = be.getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? be.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)
                : Direction.NORTH;

        float bob = isLit
                ? (float) Math.sin((level != null ? level.getGameTime() + partialTick : 0.0F) * 0.35F) * 0.025F
                : 0.0F;

        int light = isLit ? LightTexture.pack(15, 15) : LightTexture.pack(13, 13);

        poseStack.pushPose();
        // Wyraźnie nad/przed piecem, żeby było od razu czytelne z daleka
        poseStack.translate(0.5D, 1.06D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate(0.0D, 0.0D, 0.08D);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(0.68F, 0.68F, 0.68F);

        Minecraft.getInstance().getItemRenderer()
                .renderStatic(input, ItemDisplayContext.FIXED, light, packedOverlay, poseStack, buffer, level, 0);

        poseStack.popPose();
    }
}
