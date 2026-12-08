package com.vibevisual.mod.event;

import com.vibevisual.mod.gui.screen.VibeMainScreen;
import com.vibevisual.mod.gui.screen.VibeWorldLoadScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientGuiHandler {

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() == null) return;

        // 1. Intercept Main Menu
        if (event.getGui() instanceof MainMenuScreen && !(event.getGui() instanceof VibeMainScreen)) {
            event.setGui(new VibeMainScreen());
        }
        // 2. Intercept World Load Progress Screen
        else if (event.getGui() instanceof WorldLoadProgressScreen && !(event.getGui() instanceof VibeWorldLoadScreen)) {
            WorldLoadProgressScreen original = (WorldLoadProgressScreen) event.getGui();
            event.setGui(new VibeWorldLoadScreen(original));
        }
    }
}
