package com.arctic.yourmod.key;

import com.arctic.yourmod.gui.PandoraClientScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Opens {@link PandoraClientScreen} on the configured key's rising edge. Uses GLFW polling instead of
 * {@link net.minecraft.client.option.KeyBinding} so the key is not listed in Controls.
 */
public final class OpenGuiKeyHandler {

    private static boolean prevDown;

    private OpenGuiKeyHandler() {
    }

    public static void tick(MinecraftClient client) {
        if (client.getWindow() == null) {
            return;
        }
        long window = client.getWindow().getHandle();
        InputUtil.Key key = OpenGuiKeyConfig.getKey();
        boolean down = isPhysicalDown(window, key);

        if (client.currentScreen instanceof PandoraClientScreen pandora && pandora.isCapturingModuleKey()) {
            prevDown = down;
            return;
        }
        if (ModuleKeyBindsConfig.shouldSuppressKeybindActions()) {
            prevDown = down;
            return;
        }

        if (down && !prevDown) {
            client.setScreen(new PandoraClientScreen());
        }
        prevDown = down;
    }

    private static boolean isPhysicalDown(long window, InputUtil.Key key) {
        if (key == null) {
            return false;
        }
        // Treat unbound as "never pressed".
        if (key.getCategory() == InputUtil.Type.KEYSYM && key.getCode() == GLFW.GLFW_KEY_UNKNOWN) {
            return false;
        }
        return switch (key.getCategory()) {
            case KEYSYM -> GLFW.glfwGetKey(window, key.getCode()) == GLFW.GLFW_PRESS;
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
            case SCANCODE -> GLFW.glfwGetKey(window, key.getCode()) == GLFW.GLFW_PRESS;
        };
    }
}
