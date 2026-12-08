package com.vibevisual.mod.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.vibevisual.mod.gui.component.WorldCardButton;
import net.minecraft.client.gui.screen.CreateWorldScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.storage.SaveFormat;
import net.minecraft.world.storage.WorldSummary;

import java.util.ArrayList;
import java.util.List;

public class VibeSingleplayerScreen extends Screen {
    private static final ResourceLocation SUNSET_WALLPAPER = new ResourceLocation("vibevisual", "textures/gui/sunset_wallpaper.png");
    private final Screen parentScreen;
    private final List<WorldSummary> worldList = new ArrayList<>();
    private int scrollOffset = 0;

    public VibeSingleplayerScreen(Screen parentScreen) {
        super(new StringTextComponent("Одиночная игра"));
        this.parentScreen = parentScreen;
    }

    @Override
    protected void init() {
        super.init();
        buttons.clear();
        children.clear();
        loadWorlds();

        int cardW = 92;
        int cardH = 98;
        int spacing = 14;
        int totalCards = worldList.size() + 1;
        int totalRowW = totalCards * cardW + (totalCards - 1) * spacing;

        int startX = Math.max(30, (this.width - totalRowW) / 2) + scrollOffset;
        int startY = (this.height - cardH) / 2;

        for (int i = 0; i < worldList.size(); i++) {
            final WorldSummary summary = worldList.get(i);
            int cx = startX + i * (cardW + spacing);
            this.addButton(new WorldCardButton(cx, startY, cardW, cardH, summary, false, b -> {
                if (this.minecraft != null && summary != null) {
                    this.minecraft.loadLevel(summary.getLevelId());
                }
            }));
        }

        int addX = startX + worldList.size() * (cardW + spacing);
        this.addButton(new WorldCardButton(addX, startY, cardW, cardH, null, true, b -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(CreateWorldScreen.create(this));
            }
        }));

        this.addButton(new Button(this.width / 2 - 40, this.height - 35, 80, 20, new StringTextComponent("Назад"), b -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parentScreen);
            }
        }));
    }

    private void loadWorlds() {
        worldList.clear();
        try {
            SaveFormat saveLoader = this.minecraft.getLevelSource();
            worldList.addAll(saveLoader.getLevelList());
        } catch (Exception ignored) {}
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scrollOffset += (int) (delta * 30);
        if (scrollOffset > 0) scrollOffset = 0;
        init();
        return true;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.minecraft.getTextureManager().bind(SUNSET_WALLPAPER);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        blit(matrixStack, 0, 0, 0, 0, this.width, this.height, this.width, this.height);

        drawCenteredString(matrixStack, this.font, "Одиночная игра", this.width / 2, 40, 0xFFFFFF);
        drawCenteredString(matrixStack, this.font, "Выберите мир или создайте новый", this.width / 2, 54, 0xBBBBBB);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }
}
