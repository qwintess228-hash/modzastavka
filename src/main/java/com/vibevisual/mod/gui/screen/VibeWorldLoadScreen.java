package com.vibevisual.mod.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.vibevisual.mod.gui.util.RenderUtils;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.chunk.listener.TrackingChunkStatusListener;

import java.lang.reflect.Field;

public class VibeWorldLoadScreen extends Screen {
    private final WorldLoadProgressScreen originalScreen;
    private TrackingChunkStatusListener progressTracker = null;

    private static final String[] LEFT_HAND = {
        "                                              ",
        "                            .-===:.           ",
        "                        .==============.      ",
        "                     .===================:    ",
        "                 .:========================:  ",
        "       .:-=================================-. ",
        "   .:=======================================- ",
        " .==========================================: ",
        " :=========================================-  ",
        "  .-=====================================-.   ",
        "      .:-============================-:.      ",
        "               .::-------------::.            "
    };

    private static final String[] RIGHT_HAND = {
        "                                              ",
        "           .:===-.                            ",
        "      .==============.                        ",
        "    :===================.                     ",
        "  :========================:.                 ",
        " .=================================-:.        ",
        " -=======================================:.   ",
        " :==========================================. ",
        "  -=========================================: ",
        "   .-=====================================-.  ",
        "      .:-============================-:.      ",
        "            .::-------------::.               "
    };

    public VibeWorldLoadScreen(WorldLoadProgressScreen originalScreen) {
        super(new StringTextComponent("LoadingWorld"));
        this.originalScreen = originalScreen;
        extractTracker();
    }

    private void extractTracker() {
        if (originalScreen == null) return;
        try {
            for (Field field : WorldLoadProgressScreen.class.getDeclaredFields()) {
                if (TrackingChunkStatusListener.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    this.progressTracker = (TrackingChunkStatusListener) field.get(originalScreen);
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        fill(matrixStack, 0, 0, this.width, this.height, 0xFF0D0D12);

        String title = "Загрузка территории...";
        drawCenteredString(matrixStack, this.font, title, this.width / 2, (int) (this.height * 0.16f), 0xFFFFFF);

        int centerY = (int) (this.height * 0.28f);
        int gap = 16;
        int leftX = (this.width / 2) - 170 - gap;
        int rightX = (this.width / 2) + gap;

        for (int i = 0; i < LEFT_HAND.length; i++) {
            this.font.draw(matrixStack, LEFT_HAND[i], leftX, centerY + (i * 9), 0xEEEEEE);
        }
        for (int i = 0; i < RIGHT_HAND.length; i++) {
            this.font.draw(matrixStack, RIGHT_HAND[i], rightX, centerY + (i * 9), 0xEEEEEE);
        }

        int percent = 0;
        if (progressTracker != null) {
            try {
                percent = Math.max(0, Math.min(100, progressTracker.getProgress()));
            } catch (Exception ignored) {}
        }

        String percentStr = percent + "%";
        matrixStack.pushPose();
        matrixStack.translate(this.width / 2.0f, (int) (this.height * 0.58f), 0);
        matrixStack.scale(1.8f, 1.8f, 1.0f);
        int pw = this.font.width(percentStr);
        this.font.drawShadow(matrixStack, percentStr, -pw / 2.0f, 0, 0xFFFFFF);
        matrixStack.popPose();

        int barW = 180;
        int barH = 4;
        int barX = (this.width - barW) / 2;
        int barY = (int) (this.height * 0.66f);
        RenderUtils.drawFastRect(matrixStack, barX, barY, barW, barH, 0x55333344);

        int filledW = (int) (barW * (percent / 100.0f));
        if (filledW > 0) {
            RenderUtils.drawFastRect(matrixStack, barX, barY, filledW, barH, 0xFF55FF88);
        }

        int pillW = 135;
        int pillH = 22;
        int pillX = (this.width - pillW) / 2;
        int pillY = (int) (this.height * 0.78f);

        RenderUtils.drawFastRect(matrixStack, pillX, pillY, pillW, pillH, 0xCC1A1A24);

        long time = System.currentTimeMillis();
        float pulse = (float) (Math.sin(time / 180.0) * 0.5 + 0.5);
        int dotAlpha = (int) (160 + pulse * 95);
        int dotColor = (dotAlpha << 24) | 0x55FF77;

        RenderUtils.drawFastCircle(matrixStack, pillX + 16, pillY + 11, 3.2f, dotColor);
        this.font.draw(matrixStack, "Загрузка мира...", pillX + 26, pillY + 7, 0xEEEEEE);
    }
}
