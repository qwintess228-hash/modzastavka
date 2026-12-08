package com.vibevisual.mod;

import com.vibevisual.mod.event.ClientGuiHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("vibevisual")
public class VibeVisualMod {
    public static final String MOD_ID = "vibevisual";
    public static final Logger LOGGER = LogManager.getLogger();

    public VibeVisualMod() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientGuiHandler());
            LOGGER.info("VibeVisual UI loaded successfully!");
        }
    }
}
