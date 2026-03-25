package com.arctic.yourmod.client;

import net.minecraft.client.MinecraftClient;

/**
 * Avoids running world overlay effects while the client is between worlds or not fully connected,
 * when chunk/entity queries can throw or feed bad data into the renderer.
 */
public final class WorldRenderSafety {

    private WorldRenderSafety() {
    }

    /**
     * True when the in-game level and player are present and (on multiplayer) the play network handler exists.
     */
    public static boolean worldEffectsSafe(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null) {
            return false;
        }
        if (!client.isIntegratedServerRunning() && client.getNetworkHandler() == null) {
            return false;
        }
        return true;
    }
}
