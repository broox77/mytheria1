package com.example.funvisuals;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.module.AutoSwapModule;
import com.example.funvisuals.module.VisualModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FunVisualsMod implements ClientModInitializer {
    public static final String MOD_ID = "funvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        AutoSwapModule.init();
        VisualModule.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
        LOGGER.info("FunVisuals initialized");
    }
}
