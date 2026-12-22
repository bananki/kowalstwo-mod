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
import net.minecraft.world.level.LightLayer;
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

        int light = isLit
                ? LightTexture.pack(15, 15)
                : (level != null
                        ? LightTexture.pack(
                                level.getBrightness(LightLayer.BLOCK, be.getBlockPos()),
                                level.getBrightness(LightLayer.SKY, be.getBlockPos()))
                        : packedLight);

        Direction facing = be.getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? be.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        // Wysunięcie lekko do przodu/góry, żeby było widać w palenisku/otworze pieca
        poseStack.translate(0.5D, 0.42D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate(0.0D, 0.0D, 0.34D);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(0.45F, 0.45F, 0.45F);

        Minecraft.getInstance().getItemRenderer()
                .renderStatic(input, ItemDisplayContext.FIXED, light, packedOverlay, poseStack, buffer, level, 0);

        poseStack.popPose();
    }
}
