package com.arctic.yourmod.key;

import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Applies keys to hitbox {@link KeyBinding} and briefly suppresses actions after any rebind (hitbox or open-GUI key).
 * Module keys persist via a small config file (not Minecraft Controls).
 */
public final class ModuleKeyBindsConfig {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("module_keys.txt");

    private static int suppressKeybindActionTicks;

    private ModuleKeyBindsConfig() {
    }

    public static void load() {
        // Default is "unbound" (KeyBindings.register() creates unknown keys).
        if (!Files.isRegularFile(CONFIG_PATH)) {
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                return;
            }
            String[] parts = raw.split(";");
            for (String part : parts) {
                if (part == null || part.isBlank()) {
                    continue;
                }
                String[] kv = part.split("=", 2);
                if (kv.length != 2) {
                    continue;
                }
                String id = kv[0].trim();
                String keyTranslation = kv[1].trim();
                if (id.isEmpty()) {
                    continue;
                }
                ClientModule module = ClientModule.fromConfigId(id);
                if (module == null) {
                    continue;
                }
                InputUtil.Key key;
                if (keyTranslation.isEmpty() || keyTranslation.equalsIgnoreCase("UNBOUND")) {
                    key = InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN);
                } else {
                    key = InputUtil.fromTranslationKey(keyTranslation);
                }
                module.binding().setBoundKey(key);
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read module keys from {}", CONFIG_PATH, e);
        }
    }

    public static void saveBinding(ClientModule module, InputUtil.Key key) {
        KeyBinding kb = module.binding();
        kb.setBoundKey(key);
        suppressAfterRebind();
        saveAll();
    }

    private static void saveAll() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            StringBuilder sb = new StringBuilder();
            for (ClientModule m : ClientModule.values()) {
                if (sb.length() > 0) {
                    sb.append(';');
                }
                KeyBinding kb = m.binding();
                String val = (kb == null || kb.isUnbound()) ? "" : kb.getBoundKeyTranslationKey();
                sb.append(m.configId()).append('=').append(val);
            }
            Files.writeString(CONFIG_PATH, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save module keys to {}", CONFIG_PATH, e);
        }
    }

    /** Same suppress window as after {@link #saveBinding}; used when saving {@link OpenGuiKeyConfig}. */
    public static void suppressAfterRebind() {
        suppressKeybindActionTicks = 4;
    }

    public static boolean shouldSuppressKeybindActions() {
        return suppressKeybindActionTicks > 0;
    }

    public static void tickSuppressKeybindActions() {
        if (suppressKeybindActionTicks > 0) {
            suppressKeybindActionTicks--;
        }
    }
}
