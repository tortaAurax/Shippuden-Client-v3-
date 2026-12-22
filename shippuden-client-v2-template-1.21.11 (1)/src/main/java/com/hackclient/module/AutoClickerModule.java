package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/** Simula clique rapido (drag click) no que estiver na mira, enquanto segurar o botao esquerdo. */
public class AutoClickerModule extends Module {
    private static final int CPS = 14;

    private int tickInterval;
    private int counter;

    public AutoClickerModule() { super("AutoClicker", Category.COMBAT); }

    @Override
    public void onEnable() {
        tickInterval = Math.max(1, 20 / CPS);
        counter = 0;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.options == null) return;
        if (!mc.options.attackKey.isPressed()) {
            counter = 0;
            return;
        }

        counter++;
        if (counter < tickInterval) return;
        counter = 0;

        HitResult target = mc.crosshairTarget;
        if (target instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            if (entity != mc.player) {
                mc.interactionManager.attackEntity(mc.player, entity);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }
}
