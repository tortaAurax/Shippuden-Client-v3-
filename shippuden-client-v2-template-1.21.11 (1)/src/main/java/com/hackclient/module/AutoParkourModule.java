package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

/** Pula automaticamente quando voce esta andando e chegaria na beirada de um bloco. */
public class AutoParkourModule extends Module {
    private boolean pressedByModule;

    public AutoParkourModule() { super("AutoParkour", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.currentScreen != null) return;

        if (pressedByModule) {
            boolean physical = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
            client.options.jumpKey.setPressed(physical);
            pressedByModule = false;
            return;
        }

        boolean moving = client.options.forwardKey.isPressed() || client.options.leftKey.isPressed()
                || client.options.rightKey.isPressed() || client.options.backKey.isPressed();
        if (!p.isOnGround() || !moving || p.isSneaking() || p.isTouchingWater()) return;

        Box ahead = p.getBoundingBox().offset(p.getVelocity().x * 2.5, -0.5, p.getVelocity().z * 2.5);
        if (client.world.isSpaceEmpty(p, ahead)) {
            client.options.jumpKey.setPressed(true);
            pressedByModule = true;
        }
    }

    @Override
    public void onDisable() { pressedByModule = false; }
}
