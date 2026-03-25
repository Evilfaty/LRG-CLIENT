package com.arctic.yourmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YourMod implements ModInitializer {
    public static final String MOD_ID = "yourmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static int serverReloadTick;

    @Override
    public void onInitialize() {
        HitboxExpanderConfig.load();
        StorageEspConfig.load();
        PlayerEspConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++serverReloadTick % 20 == 0) {
                HitboxExpanderConfig.loadQuiet();
                StorageEspConfig.loadQuiet();
                PlayerEspConfig.loadQuiet();
            }
        });
        LOGGER.info("YourMod loaded!");
    }
}
