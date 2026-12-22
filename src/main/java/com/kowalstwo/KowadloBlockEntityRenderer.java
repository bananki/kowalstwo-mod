package com.kowalstwo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KowadloBlockEntityRenderer implements BlockEntityRenderer<KowadloBlockEntity> {
    public KowadloBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(KowadloBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack stack = be.getStoredItem();
        if (stack.isEmpty()) {
            return;
        }

        Level level = be.getLevel();
        int light = level != null
                ? net.minecraft.client.renderer.LightTexture.pack(
                        level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, be.getBlockPos().above()),
                        level.getBrightness(net.minecraft.world.level.LightLayer.SKY, be.getBlockPos().above()))
                : packedLight;

        poseStack.pushPose();
        // Pozycja na wierzchu kowadła (dopasuj Y, jeśli Twój blok kowadła jest niższy/wyższy)
        poseStack.translate(0.5D, 1.03D, 0.5D);
        // Położenie płasko na kowadle
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(0.55F, 0.55F, 0.55F);

        net.minecraft.client.Minecraft.getInstance().getItemRenderer()
                .renderStatic(stack, ItemDisplayContext.FIXED, light, packedOverlay, poseStack, buffer, level, 0);

        poseStack.popPose();
    }
}
