package com.hackclient.module;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

/** Ao acertar um ataque, solta o W por 2 ticks para resetar o sprint. */
public class WTapModule extends Module {
    private int ticksLeft;

    public WTapModule() {
        super("WTap", Category.COMBAT);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (isEnabled() && world.isClient() && entity instanceof LivingEntity) {
                ticksLeft = 2;
            }
            return ActionResult.PASS;
        });
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || ticksLeft <= 0) return;

        client.options.forwardKey.setPressed(false);
        client.player.setSprinting(false);
        ticksLeft--;

        if (ticksLeft == 0) {
            // devolve o estado real da tecla (assume W como tecla de andar)
            boolean physical = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS;
            client.options.forwardKey.setPressed(physical);
        }
    }

    @Override
    public void onDisable() {
        ticksLeft = 0;
    }
}
