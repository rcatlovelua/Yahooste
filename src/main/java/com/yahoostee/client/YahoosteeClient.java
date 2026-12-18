package com.yahoostee.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class YahoosteeClient implements ClientModInitializer {
    public static final String MOD_ID = "yahoostee";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Yahoostee 1.2-mc26.2 (Build 26200) Initialized!");
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraftClient) ->
                YahoosteeUpdateService.check(minecraftClient));
    }
}
