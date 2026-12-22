package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class FlyModule extends Module {
    public FlyModule() { super("Fly", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null) return;
        client.player.getAbilities().allowFlying = true;
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            mc.player.getAbilities().allowFlying = false;
            mc.player.getAbilities().flying = false;
        }
    }
}
