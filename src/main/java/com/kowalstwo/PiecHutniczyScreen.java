package com.kowalstwo;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PiecHutniczyScreen extends AbstractContainerScreen<PiecHutniczyMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("kowalstwo", "textures/gui/piec_hutniczy.png");

    public PiecHutniczyScreen(PiecHutniczyMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        if (menu.isCrafting()) {
            int progress = menu.getScaledProgress();
            guiGraphics.fill(x + 79, y + 35, x + 79 + progress, y + 51, 0xFFE58A17);
        }

        if (menu.isBurning()) {
            int flame = menu.getScaledBurnTime();
            guiGraphics.fill(x + 56, y + 36 + (14 - flame), x + 70, y + 50, 0xFFFF5500);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
