package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class StorageEspConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/StorageEsp");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("storage_esp.txt");

    private static boolean enabled;
    private static int alpha = 125;
    private static boolean donutBypass;
    /** RGB fill color for boxes (alpha comes from {@link #alpha}). */
    private static int boxColorArgb = 0xFF9C5B00;
    /** Max distance from camera to storage block center (blocks). */
    private static int maxDistanceBlocks = 64;

    private StorageEspConfig() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static int getAlpha() {
        return alpha;
    }

    public static void setAlpha(int a) {
        alpha = Math.max(1, Math.min(255, a));
        save();
    }

    public static boolean isDonutBypass() {
        return donutBypass;
    }

    public static void setDonutBypass(boolean value) {
        donutBypass = value;
        save();
    }

    public static int getBoxColorArgb() {
        return boxColorArgb;
    }

    public static void setBoxColorArgb(int rgbOrArgb) {
        boxColorArgb = 0xFF000000 | (rgbOrArgb & 0xFFFFFF);
        save();
    }

    public static int getMaxDistanceBlocks() {
        return maxDistanceBlocks;
    }

    public static void setMaxDistanceBlocks(int blocks) {
        maxDistanceBlocks = Math.max(8, Math.min(256, blocks));
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            alpha = 125;
            donutBypass = false;
            boxColorArgb = 0xFF9C5B00;
            maxDistanceBlocks = 64;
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
                alpha = Integer.parseInt(parts[1].trim());
                alpha = Math.max(1, Math.min(255, alpha));
            }
            if (parts.length >= 3) {
                donutBypass = Boolean.parseBoolean(parts[2].trim());
            }
            if (parts.length >= 6) {
                // Legacy: enabled;alpha;donut;tracers;hex;max
                String hex = parts[4].trim();
                if (hex.startsWith("0x") || hex.startsWith("0X")) {
                    hex = hex.substring(2);
                }
                int parsed = (int) Long.parseLong(hex, 16);
                boxColorArgb = 0xFF000000 | (parsed & 0xFFFFFF);
                maxDistanceBlocks = Integer.parseInt(parts[5].trim());
                maxDistanceBlocks = Math.max(8, Math.min(256, maxDistanceBlocks));
            } else if (parts.length >= 5) {
                String p3 = parts[3].trim();
                boolean p3Hex = p3.length() == 6 && p3.matches("[0-9A-Fa-f]+");
                if (p3Hex) {
                    // New: enabled;alpha;donut;hex;max
                    int parsed = (int) Long.parseLong(p3, 16);
                    boxColorArgb = 0xFF000000 | (parsed & 0xFFFFFF);
                    maxDistanceBlocks = Integer.parseInt(parts[4].trim());
                    maxDistanceBlocks = Math.max(8, Math.min(256, maxDistanceBlocks));
                } else {
                    // Legacy without max: enabled;alpha;donut;tracers;hex
                    String hex = parts[4].trim();
                    if (hex.startsWith("0x") || hex.startsWith("0X")) {
                        hex = hex.substring(2);
                    }
                    int parsed = (int) Long.parseLong(hex, 16);
                    boxColorArgb = 0xFF000000 | (parsed & 0xFFFFFF);
                    maxDistanceBlocks = 64;
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read storage ESP config from {}", CONFIG_PATH, e);
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String hex = String.format("%06X", boxColorArgb & 0xFFFFFF);
            String line = enabled + ";" + alpha + ";" + donutBypass + ";" + hex + ";" + maxDistanceBlocks;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save storage ESP config", e);
        }
    }
}
