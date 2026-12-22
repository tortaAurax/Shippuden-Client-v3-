package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Pula sozinho no tick em que voce leva dano, estando no chao. */
public class JumpResetModule extends Module {
    private boolean pressedByModule;

    public JumpResetModule() { super("JumpReset", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;

        if (pressedByModule) {
            // solta o pulo, respeitando o estado real da tecla
            boolean physical = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
            client.options.jumpKey.setPressed(physical);
            pressedByModule = false;
            return;
        }

        if (client.player.hurtTime == client.player.maxHurtTime - 1 && client.player.isOnGround()) {
            client.options.jumpKey.setPressed(true);
            pressedByModule = true;
        }
    }

    @Override
    public void onDisable() {
        pressedByModule = false;
    }
}
