package com.arctic.yourmod.key;

import com.arctic.yourmod.TriggerbotConfig;
import com.arctic.yourmod.HitboxExpanderConfig;
import com.arctic.yourmod.AimAssistConfig;
import com.arctic.yourmod.PlayerEspConfig;
import com.arctic.yourmod.StorageEspConfig;
import com.arctic.yourmod.FreeCamConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Module toggles use GLFW polling from each binding's translation key. {@link KeyBinding#isPressed()} is
 * inconsistent across bindings in some setups (e.g. only some keys update); physical polling matches Controls.
 */
public final class ModuleToggleInput {

    private static boolean prevHitbox;
    private static boolean prevStorage;
    private static boolean prevPlayerEsp;
    private static boolean prevFreeCam;
    private static boolean prevAA;
    private static boolean prevTriggerbot;

    private ModuleToggleInput() {
    }

    public static void tick(MinecraftClient client, boolean suppressActions, boolean blockTogglesBecauseUi) {
        if (client.getWindow() == null) {
            return;
        }
        long window = client.getWindow().getHandle();

        if (suppressActions || blockTogglesBecauseUi) {
            prevHitbox = physicalDown(window, KeyBindings.TOGGLE_HITBOX_EXPANDER);
            prevStorage = physicalDown(window, KeyBindings.TOGGLE_STORAGE_ESP);
            prevPlayerEsp = physicalDown(window, KeyBindings.TOGGLE_PLAYER_ESP);
            prevFreeCam = physicalDown(window, KeyBindings.TOGGLE_FREECAM);
            prevAA = physicalDown(window, KeyBindings.TOGGLE_AA);
            prevTriggerbot = physicalDown(window, KeyBindings.TOGGLE_TRIGGERBOT);
            return;
        }

        prevHitbox = edge(window, KeyBindings.TOGGLE_HITBOX_EXPANDER, prevHitbox,
                () -> HitboxExpanderConfig.setEnabled(!HitboxExpanderConfig.isEnabled()));
        prevStorage = edge(window, KeyBindings.TOGGLE_STORAGE_ESP, prevStorage,
                () -> StorageEspConfig.setEnabled(!StorageEspConfig.isEnabled()));
        prevPlayerEsp = edge(window, KeyBindings.TOGGLE_PLAYER_ESP, prevPlayerEsp,
                () -> PlayerEspConfig.setEnabled(!PlayerEspConfig.isEnabled()));
        prevFreeCam = edge(window, KeyBindings.TOGGLE_FREECAM, prevFreeCam,
                () -> FreeCamConfig.setEnabled(!FreeCamConfig.isEnabled()));
        prevAA = edge(window, KeyBindings.TOGGLE_AA, prevAA,
                () -> AimAssistConfig.setEnabled(!AimAssistConfig.isEnabled()));

        prevTriggerbot = edge(window, KeyBindings.TOGGLE_TRIGGERBOT, prevTriggerbot,
                () -> TriggerbotConfig.setEnabled(!TriggerbotConfig.isEnabled()));
    }

    private static boolean edge(long window, KeyBinding kb, boolean prev, Runnable onRisingEdge) {
        boolean d = physicalDown(window, kb);
        if (d && !prev) {
            onRisingEdge.run();
        }
        return d;
    }

    private static boolean physicalDown(long window, KeyBinding kb) {
        if (kb == null || kb.isUnbound()) {
            return false;
        }
        InputUtil.Key key;
        try {
            key = InputUtil.fromTranslationKey(kb.getBoundKeyTranslationKey());
        } catch (Exception e) {
            return kb.isPressed();
        }
        if (key.getCategory() == InputUtil.Type.KEYSYM && key.getCode() == GLFW.GLFW_KEY_UNKNOWN) {
            return kb.isPressed();
        }
        return isPhysicalDown(window, key);
    }

    private static boolean isPhysicalDown(long window, InputUtil.Key key) {
        return switch (key.getCategory()) {
            case KEYSYM -> GLFW.glfwGetKey(window, key.getCode()) == GLFW.GLFW_PRESS;
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
            case SCANCODE -> GLFW.glfwGetKey(window, key.getCode()) == GLFW.GLFW_PRESS;
        };
    }
}
