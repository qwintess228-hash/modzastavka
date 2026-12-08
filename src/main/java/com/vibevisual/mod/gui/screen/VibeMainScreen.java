package com.vibevisual.mod.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.vibevisual.mod.gui.component.VibeIconButton;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class VibeMainScreen extends Screen {
    private static final ResourceLocation SUNSET_WALLPAPER = new ResourceLocation("vibevisual", "textures/gui/sunset_wallpaper.png");
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru"));

    public VibeMainScreen() {
        super(new StringTextComponent("VibeMainScreen"));
    }

    @Override
    protected void init() {
        super.init();
        buttons.clear();
        children.clear();

        int buttonSize = 44;
        int spacing = 20;
        int totalWidth = (buttonSize * 4) + (spacing * 3);
        int startX = (this.width - totalWidth) / 2;
        int btnY = (int) (this.height * 0.70f);

        // 1. Singleplayer
        this.addButton(new VibeIconButton(startX, btnY, buttonSize, "Одиночная игра", "play", b -> {
            this.minecraft.setScreen(new VibeSingleplayerScreen(this));
        }));

        // 2. Multiplayer
        this.addButton(new VibeIconButton(startX + (buttonSize + spacing), btnY, buttonSize, "Сетевая игра", "server", b -> {
            this.minecraft.setScreen(new MultiplayerScreen(this));
        }));

        // 3. Settings
        this.addButton(new VibeIconButton(startX + (buttonSize + spacing) * 2, btnY, buttonSize, "Настройки", "gear", b -> {
            this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
        }));

        // 4. Quit
        this.addButton(new VibeIconButton(startX + (buttonSize + spacing) * 3, btnY, buttonSize, "Выход", "power", b -> {
            this.minecraft.stop();
        }));
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        // Draw real HD Minecraft landscape sunset background directly from video
        this.minecraft.getTextureManager().bind(SUNSET_WALLPAPER);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        blit(matrixStack, 0, 0, 0, 0, this.width, this.height, this.width, this.height);

        Date now = new Date();
        String timeStr = timeFormat.format(now);
        String dateStr = dateFormat.format(now);
        if (dateStr.length() > 0) {
            dateStr = dateStr.substring(0, 1).toUpperCase() + dateStr.substring(1);
        }

        // 1. Personalized Greeting in smooth vector typography
        String username = this.minecraft.getUser().getName();
        String greeting = "Здравствуйте, " + username;
        int greetingY = (int) (this.height * 0.36f);
        drawCenteredString(matrixStack, this.font, greeting, this.width / 2, greetingY, 0xFFF1D4);

        // 2. Date
        int dateY = (int) (this.height * 0.44f);
        drawCenteredString(matrixStack, this.font, dateStr, this.width / 2, dateY, 0xEAEAEA);

        // 3. Smooth Clock
        matrixStack.pushPose();
        float clockScale = 3.2f;
        int clockY = (int) (this.height * 0.49f);
        matrixStack.translate(this.width / 2.0f, clockY, 0);
        matrixStack.scale(clockScale, clockScale, 1.0f);
        int clockW = this.font.width(timeStr);
        this.font.drawShadow(matrixStack, timeStr, -clockW / 2.0f, 0, 0xFFFFFF);
        matrixStack.popPose();

        super.render(matrixStack, mouseX, mouseY, partialTicks);
        drawCenteredString(matrixStack, this.font, "Нажмите значок для продолжения", this.width / 2, (int) (this.height * 0.86f), 0x99FFFFFF);
    }
}
