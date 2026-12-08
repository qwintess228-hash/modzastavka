package com.vibevisual.mod.gui.component;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.vibevisual.mod.gui.util.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.storage.WorldSummary;

public class WorldCardButton extends Button {
    private final WorldSummary summary;
    private final boolean isAddCard;
    private float animScale = 0.0f;

    public WorldCardButton(int x, int y, int width, int height, WorldSummary summary, boolean isAddCard, IPressable onPress) {
        super(x, y, width, height, StringTextComponent.EMPTY, onPress);
        this.summary = summary;
        this.isAddCard = isAddCard;
    }

    @Override
    public void renderButton(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        boolean hovered = isHovered();
        if (hovered && animScale < 1.0f) animScale = Math.min(1.0f, animScale + 0.15f);
        else if (!hovered && animScale > 0.0f) animScale = Math.max(0.0f, animScale - 0.15f);

        float curX = this.x - (animScale * 1.5f);
        float curY = this.y - (animScale * 2.0f);
        float curW = this.width + (animScale * 3.0f);
        float curH = this.height + (animScale * 4.0f);

        // Полупрозрачная стеклянная карточка с белой окантовкой
        int borderAlpha = (int) (100 + animScale * 140);
        int bgAlpha = (int) (80 + animScale * 70);
        RenderUtils.drawFastRect(matrixStack, curX - 1, curY - 1, curW + 2, curH + 2, (borderAlpha << 24) | 0xFFFFFF);
        RenderUtils.drawFastRect(matrixStack, curX, curY, curW, curH, (bgAlpha << 24) | 0x1E1E2C);

        Minecraft mc = Minecraft.getInstance();

        if (isAddCard) {
            // Кнопка "+" создания мира
            int plusY = (int) (curY + (curH / 2.0f) - 18);
            matrixStack.pushPose();
            matrixStack.translate(curX + curW / 2.0f, plusY, 0);
            matrixStack.scale(1.8f, 1.8f, 1.0f);
            int pw = mc.font.width("+");
            mc.font.drawShadow(matrixStack, "+", -pw / 2.0f, 0, 0xFFFFFF);
            matrixStack.popPose();

            String title = "Создать";
            int tw = mc.font.width(title);
            mc.font.drawShadow(matrixStack, title, curX + curW / 2.0f - tw / 2.0f, curY + curH - 18, 0xEEEEEE);
        } else {
            // Стильное компактное превью мира
            int imgPadding = 5;
            int imgH = (int) (curH - 32);
            int imgW = (int) (curW - (imgPadding * 2));
            RenderUtils.drawFastRect(matrixStack, curX + imgPadding, curY + imgPadding, imgW, imgH, 0x55334466);

            // Иконка кубика травы / мира
            String worldGlyph = "🌍";
            int gw = mc.font.width(worldGlyph);
            mc.font.drawShadow(matrixStack, worldGlyph, curX + curW / 2.0f - gw / 2.0f, curY + imgH / 2.0f - 4, 0xDDDDDD);

            // Название мира
            String name = summary != null ? summary.getLevelName() : "Мир";
            if (name.length() > 11) name = name.substring(0, 9) + "...";
            mc.font.drawShadow(matrixStack, name, curX + 6, curY + curH - 24, 0xFFFFFF);

            // Режим игры (Выживание / Творческий)
            String mode = summary != null && summary.getGameMode() != null ? summary.getGameMode().getName() : "Выживание";
            mc.font.drawShadow(matrixStack, mode, curX + 6, curY + curH - 13, 0xAAAAAA);
        }
    }
}
