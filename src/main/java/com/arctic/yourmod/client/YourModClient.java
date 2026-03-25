package com.arctic.yourmod.client;

import com.arctic.yourmod.TriggerbotConfig;
import com.arctic.yourmod.AimAssistConfig;
import com.arctic.yourmod.HitboxExpanderConfig;
import com.arctic.yourmod.PlayerEspConfig;
import com.arctic.yourmod.StorageEspConfig;
import com.arctic.yourmod.FreeCamConfig;
import com.arctic.yourmod.key.KeyBindings;
import com.arctic.yourmod.key.ModuleKeyBindsConfig;
import com.arctic.yourmod.key.ModuleToggleInput;
import com.arctic.yourmod.key.OpenGuiKeyConfig;
import com.arctic.yourmod.key.OpenGuiKeyHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class YourModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TomiClientGuiStyle.load();
        HitboxExpanderConfig.load();
        StorageEspConfig.load();
        PlayerEspConfig.load();
        FreeCamConfig.load();
        AimAssistConfig.load();
        TriggerbotConfig.load();
        OpenGuiKeyConfig.load();
        HitboxExpanderWorldRenderer.register();
        StorageEspWorldRenderer.register();
        PlayerEspWorldRenderer.register();
        KeyBindings.register();
        ModuleKeyBindsConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModuleKeyBindsConfig.tickSuppressKeybindActions();
            OpenGuiKeyHandler.tick(client);
            AimAssistHandler.tick(client);
            TriggerbotHandler.tick(client);

            boolean suppress = ModuleKeyBindsConfig.shouldSuppressKeybindActions();
            boolean guiOpen = client.currentScreen != null;

            ModuleToggleInput.tick(client, suppress, guiOpen);
            FreeCamHandler.tick(client);
        });
    }
}
