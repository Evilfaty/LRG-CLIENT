package com.arctic.yourmod.client;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TomiClientGuiStyle {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/TomiClientGuiStyle");
    private static final int DEFAULT_ACCENT = 0xFFA78BFA;

    private static int accentArgb = DEFAULT_ACCENT;

    private TomiClientGuiStyle() {
    }

    public static int getAccentArgb() {
        return accentArgb;
    }

    public static void setAccentArgb(int rgbOrArgb) {
        accentArgb = 0xFF000000 | (rgbOrArgb & 0xFFFFFF);
        save();
    }

    public static void load() {
        Path file = configFile();
        if (!Files.isRegularFile(file)) {
            accentArgb = DEFAULT_ACCENT;
            return;
        }
        try {
            String line = Files.readString(file, StandardCharsets.UTF_8).trim();
            if (line.startsWith("0x") || line.startsWith("0X")) {
                line = line.substring(2);
            }
            int parsed = (int) Long.parseLong(line, 16);
            accentArgb = 0xFF000000 | (parsed & 0xFFFFFF);
        } catch (Exception e) {
            LOGGER.warn("Could not read accent color from {}, using default", file, e);
            accentArgb = DEFAULT_ACCENT;
        }
    }

    private static void save() {
        try {
            Path file = configFile();
            Files.createDirectories(file.getParent());
            String hex = String.format("%06X", accentArgb & 0xFFFFFF);
            Files.writeString(file, hex, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save accent color", e);
        }
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("gui_accent.txt");
    }
}
