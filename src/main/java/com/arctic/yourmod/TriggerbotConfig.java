package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Triggerbot (TBot-style): delay, hotbar slot, crit preference, mouse simulation vs direct attack, click sound.
 */
public final class TriggerbotConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/Triggerbot");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("triggerbot.txt");

    private static boolean enabled;
    /** Delay between attacks in ticks (0–20); interval is {@code ticks * 50} ms. */
    private static int delayTicks = 10;
    private static int hotbarSlot = 1;
    private static boolean preferredCrits;
    private static boolean mouseSimulation = true;
    private static boolean clickSound;

    private TriggerbotConfig() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static int getDelayTicks() {
        return delayTicks;
    }

    public static void setDelayTicks(int t) {
        delayTicks = Math.max(0, Math.min(20, t));
        save();
    }

    public static int getHotbarSlot() {
        return hotbarSlot;
    }

    public static void setHotbarSlot(int slot) {
        hotbarSlot = Math.max(1, Math.min(9, slot));
        save();
    }

    public static boolean isPreferredCrits() {
        return preferredCrits;
    }

    public static void setPreferredCrits(boolean v) {
        preferredCrits = v;
        save();
    }

    public static boolean isMouseSimulation() {
        return mouseSimulation;
    }

    public static void setMouseSimulation(boolean v) {
        mouseSimulation = v;
        save();
    }

    public static boolean isClickSound() {
        return clickSound;
    }

    public static void setClickSound(boolean v) {
        clickSound = v;
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            delayTicks = 10;
            hotbarSlot = 1;
            preferredCrits = false;
            mouseSimulation = true;
            clickSound = false;
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                return;
            }
            String[] p = raw.split(";");
            if (p.length >= 1) {
                enabled = Boolean.parseBoolean(p[0].trim());
            }
            if (p.length >= 2) {
                delayTicks = Integer.parseInt(p[1].trim());
                delayTicks = Math.max(0, Math.min(20, delayTicks));
            }
            if (p.length >= 3) {
                hotbarSlot = Integer.parseInt(p[2].trim());
                hotbarSlot = Math.max(1, Math.min(9, hotbarSlot));
            }
            if (p.length >= 4) {
                preferredCrits = Boolean.parseBoolean(p[3].trim());
            }
            if (p.length >= 5) {
                mouseSimulation = Boolean.parseBoolean(p[4].trim());
            }
            if (p.length >= 6) {
                clickSound = Boolean.parseBoolean(p[5].trim());
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read Triggerbot config from {}", CONFIG_PATH, e);
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String line = enabled + ";" + delayTicks + ";" + hotbarSlot + ";"
                    + preferredCrits + ";" + mouseSimulation + ";" + clickSound;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save Triggerbot config", e);
        }
    }
}
