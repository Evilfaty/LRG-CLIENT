package com.arctic.yourmod.key;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Stores which key opens the LRG CLIENT screen. Not registered as a vanilla {@link net.minecraft.client.option.KeyBinding},
 * so it does not appear in Options → Controls; only the in-mod Click GUI key button edits this.
 */
public final class OpenGuiKeyConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/OpenGuiKey");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("open_gui_key.txt");

    private static InputUtil.Key boundKey = InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN);

    private OpenGuiKeyConfig() {
    }

    public static InputUtil.Key getKey() {
        return boundKey;
    }

    /**
     * Sets the open-GUI key, persists it, and triggers the same post-rebind suppress used for module keys.
     */
    public static void setKey(InputUtil.Key key) {
        boundKey = key;
        ModuleKeyBindsConfig.suppressAfterRebind();
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            return;
        }
        try {
            String line = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8).trim();
            if (line.isEmpty()) {
                return;
            }
            boundKey = InputUtil.fromTranslationKey(line);
        } catch (Exception e) {
            LOGGER.warn("Could not read open GUI key from {}, using default", CONFIG_PATH, e);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, boundKey.getTranslationKey(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save open GUI key", e);
        }
    }
}
