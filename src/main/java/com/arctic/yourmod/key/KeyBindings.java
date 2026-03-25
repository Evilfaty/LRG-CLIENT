package com.arctic.yourmod.key;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {
    /** Toggles the Hitbox expander module on/off (in-game); listed under Controls → LRG CLIENT modules. */
    public static KeyBinding TOGGLE_HITBOX_EXPANDER;
    public static KeyBinding TOGGLE_STORAGE_ESP;
    public static KeyBinding TOGGLE_PLAYER_ESP;
    public static KeyBinding TOGGLE_FREECAM;
    public static KeyBinding TOGGLE_AA;
    public static KeyBinding TOGGLE_TRIGGERBOT;

    private KeyBindings() {}

    public static void register() {
        // Do NOT register with KeyBindingHelper: prevents the bindings from showing up in Minecraft Controls.
        // We still use the KeyBinding objects internally for polling + GUI display.
        TOGGLE_HITBOX_EXPANDER = new KeyBinding(
                "key.yourmod.toggle_hitbox_expander",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
        TOGGLE_STORAGE_ESP = new KeyBinding(
                "key.yourmod.toggle_storage_esp",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
        TOGGLE_PLAYER_ESP = new KeyBinding(
                "key.yourmod.toggle_player_esp",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
        TOGGLE_FREECAM = new KeyBinding(
                "key.yourmod.toggle_freecam",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
        TOGGLE_AA = new KeyBinding(
                "key.yourmod.toggle_aa",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
        TOGGLE_TRIGGERBOT = new KeyBinding(
                "key.yourmod.toggle_triggerbot",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.yourmod.modules"
        );
    }
}
