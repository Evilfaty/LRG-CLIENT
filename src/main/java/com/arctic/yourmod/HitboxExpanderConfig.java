package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HitboxExpanderConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/HitboxExpander");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("hitbox_expander.txt");

    private static boolean enabled;
    private static float expandBlocks = 0.35f;
    private static int hitboxColorArgb = 0xFF38BDF8;

    private HitboxExpanderConfig() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static float getExpandBlocks() {
        return expandBlocks;
    }

    public static void setExpandBlocks(float blocks) {
        expandBlocks = Math.max(0f, Math.min(5f, blocks));
        save();
    }

    public static int getHitboxColorArgb() {
        return hitboxColorArgb;
    }

    public static void setHitboxColorArgb(int rgbOrArgb) {
        hitboxColorArgb = 0xFF000000 | (rgbOrArgb & 0xFFFFFF);
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            expandBlocks = 0.35f;
            hitboxColorArgb = 0xFF38BDF8;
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
                expandBlocks = Float.parseFloat(parts[1].trim());
                expandBlocks = Math.max(0f, Math.min(5f, expandBlocks));
            }
            if (parts.length >= 3) {
                String hex = parts[2].trim();
                if (hex.startsWith("0x") || hex.startsWith("0X")) {
                    hex = hex.substring(2);
                }
                int parsed = (int) Long.parseLong(hex, 16);
                hitboxColorArgb = 0xFF000000 | (parsed & 0xFFFFFF);
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read hitbox expander config from {}, using defaults", CONFIG_PATH, e);
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String hex = String.format("%06X", hitboxColorArgb & 0xFFFFFF);
            String line = enabled + ";" + expandBlocks + ";" + hex;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save hitbox expander config", e);
        }
    }
}
