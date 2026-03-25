package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PlayerEspConfig {

    public enum Mode {
        THREE_D,
        TWO_D,
        SKELETON
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/PlayerEsp");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("player_esp.txt");

    private static boolean enabled;
    private static int alpha = 125;
    private static int boxColorArgb = 0xFF38BDF8;
    private static int maxDistanceBlocks = 64;
    private static Mode mode = Mode.THREE_D;
    private static int lineWidth = 3;
    private static boolean tracers;
    private static boolean skeletonEnabled;

    private PlayerEspConfig() {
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

    public static Mode getMode() {
        return mode;
    }

    public static void setMode(Mode value) {
        mode = value;
        save();
    }

    public static void cycleMode() {
        // UI cycling: only between 3D and 2D. Skeleton is controlled by the skeletonEnabled toggle.
        if (mode == Mode.TWO_D) {
            mode = Mode.THREE_D;
        } else {
            mode = Mode.TWO_D;
        }
        save();
    }

    public static int getLineWidth() {
        return lineWidth;
    }

    public static void setLineWidth(int w) {
        lineWidth = Math.max(1, Math.min(12, w));
        save();
    }

    public static boolean isTracers() {
        return tracers;
    }

    public static void setTracers(boolean value) {
        tracers = value;
        save();
    }

    public static boolean isSkeletonEnabled() {
        return skeletonEnabled;
    }

    public static void setSkeletonEnabled(boolean value) {
        skeletonEnabled = value;
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            alpha = 125;
            boxColorArgb = 0xFF38BDF8;
            maxDistanceBlocks = 64;
            mode = Mode.THREE_D;
            lineWidth = 3;
            tracers = false;
            skeletonEnabled = false;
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
            if (parts.length >= 4) {
                String hex = parts[2].trim();
                if (hex.startsWith("0x") || hex.startsWith("0X")) {
                    hex = hex.substring(2);
                }
                int parsed = (int) Long.parseLong(hex, 16);
                boxColorArgb = 0xFF000000 | (parsed & 0xFFFFFF);
                maxDistanceBlocks = Integer.parseInt(parts[3].trim());
                maxDistanceBlocks = Math.max(8, Math.min(256, maxDistanceBlocks));
            }
            if (parts.length >= 5) {
                int m = Integer.parseInt(parts[4].trim());
                int clamped = Math.max(0, Math.min(2, m));
                if (clamped == 1) {
                    mode = Mode.TWO_D;
                } else if (clamped == 2) {
                    // Legacy configs: "SKELETON" mode used to mean skeleton-only.
                    // We now map it to 3D outline + skeleton overlay.
                    mode = Mode.THREE_D;
                    skeletonEnabled = true;
                } else {
                    mode = Mode.THREE_D;
                }
            }
            if (parts.length >= 6) {
                lineWidth = Integer.parseInt(parts[5].trim());
                lineWidth = Math.max(1, Math.min(12, lineWidth));
            }
            if (parts.length >= 7) {
                tracers = Boolean.parseBoolean(parts[6].trim());
            }
            if (parts.length >= 8) {
                skeletonEnabled = Boolean.parseBoolean(parts[7].trim());
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read player ESP config from {}", CONFIG_PATH, e);
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String hex = String.format("%06X", boxColorArgb & 0xFFFFFF);
            int modeOrd = mode.ordinal();
            String line = enabled + ";" + alpha + ";" + hex + ";" + maxDistanceBlocks + ";" + modeOrd + ";" + lineWidth + ";" + tracers + ";" + skeletonEnabled;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save player ESP config", e);
        }
    }
}
