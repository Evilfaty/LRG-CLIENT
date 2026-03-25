package com.arctic.yourmod.key;

import net.minecraft.client.option.KeyBinding;

/**
 * Client-side combat modules with a dedicated toggle keybind (listed in Controls).
 */
public enum ClientModule {
    HITBOX_EXPANDER("hitbox_expander"),
    STORAGE_ESP("storage_esp"),
    PLAYER_ESP("player_esp"),
    FREECAM("freecam"),
    AA("aa"),
    TRIGGERBOT("triggerbot");

    private final String configId;

    ClientModule(String configId) {
        this.configId = configId;
    }

    public String configId() {
        return configId;
    }

    public KeyBinding binding() {
        return switch (this) {
            case HITBOX_EXPANDER -> KeyBindings.TOGGLE_HITBOX_EXPANDER;
            case STORAGE_ESP -> KeyBindings.TOGGLE_STORAGE_ESP;
            case PLAYER_ESP -> KeyBindings.TOGGLE_PLAYER_ESP;
            case FREECAM -> KeyBindings.TOGGLE_FREECAM;
            case AA -> KeyBindings.TOGGLE_AA;
            case TRIGGERBOT -> KeyBindings.TOGGLE_TRIGGERBOT;
        };
    }

    public static ClientModule fromConfigId(String id) {
        for (ClientModule m : values()) {
            if (m.configId.equals(id)) {
                return m;
            }
        }
        return null;
    }
}
