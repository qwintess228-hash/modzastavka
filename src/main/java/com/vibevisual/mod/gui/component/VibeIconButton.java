package com.vibevisual.mod.gui.component;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.vibevisual.mod.gui.util.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class VibeIconButton extends Button {
    private final String tooltip;
    private final String iconType;
    private float animHover = 0.0f;

    public VibeIconButton(int x, int y, int size, String tooltip, String iconType, IPressable onPress) {
        super(x, y, size, size, StringTextComponent.EMPTY, onPress);
        this.tooltip = tooltip;
        this.iconType = iconType;
    }

    @Override
    public void renderButton(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        boolean hovered = isHovered();
        if (hovered && animHover < 1.0f) animHover = Math.min(1.0f, animHover + 0.2f);
        else if (!hovered && animHover > 0.0f) animHover = Math.max(0.0f, animHover - 0.2f);

        float cx = this.x + this.width / 2.0f;
        float cy = this.y + this.height / 2.0f;
        float radius = (this.width / 2.0f) + (animHover * 3.0f);

        // Glass frosted ring
        int ringAlpha = (int) (130 + animHover * 125);
        RenderUtils.drawFastCircle(matrixStack, cx, cy, radius + 1.5f, (ringAlpha << 24) | 0xFFFFFF);

        // Translucent background
        int bgAlpha = (int) (85 + animHover * 90);
        RenderUtils.drawFastCircle(matrixStack, cx, cy, radius, (bgAlpha << 24) | 0x242436);

        // Icon
        Minecraft mc = Minecraft.getInstance();
        String symbol = "▶";
        if ("play".equals(iconType)) symbol = "▶";
        else if ("server".equals(iconType)) symbol = "🌐";
        else if ("gear".equals(iconType)) symbol = "⚙";
        else if ("power".equals(iconType)) symbol = "⏻";

        matrixStack.pushPose();
        matrixStack.translate(cx, cy - 5, 0);
        matrixStack.scale(1.4f, 1.4f, 1.0f);
        int sw = mc.font.width(symbol);
        mc.font.drawShadow(matrixStack, symbol, -sw / 2.0f, -2, 0xFFFFFF);
        matrixStack.popPose();

        if (hovered) {
            int tw = mc.font.width(tooltip);
            mc.font.drawShadow(matrixStack, tooltip, cx - tw / 2.0f, cy + radius + 6, 0xFFFFFF);
        }
    }
}
