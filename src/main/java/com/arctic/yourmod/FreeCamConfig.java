package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * FreeCam settings.
 *
 * Current implementation only provides enable + movement speed (blocks/second).
 */
public final class FreeCamConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/FreeCam");
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("freecam.txt");

    private static boolean enabled;
    /** Blocks per second. */
    private static float speed = 5.0f;

    private FreeCamConfig() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static float getSpeed() {
        return speed;
    }

    public static void setSpeed(float blocksPerSecond) {
        speed = Math.max(0.1f, Math.min(20.0f, blocksPerSecond));
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            speed = 5.0f;
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                return;
            }
            String[] parts = raw.split(";");
            if (parts.length >= 1) {
                enabled = Boolean.parseBoolean(parts[0].trim());
            }
            if (parts.length >= 2) {
                speed = Float.parseFloat(parts[1].trim());
                speed = Math.max(0.1f, Math.min(20.0f, speed));
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read FreeCam config from {}", CONFIG_PATH, e);
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String line = enabled + ";" + speed;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save FreeCam config", e);
        }
    }
}

