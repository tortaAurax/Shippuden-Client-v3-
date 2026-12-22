package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;

import java.util.List;

/** Ataca sozinho o player mais proximo dentro do alcance, respeitando o cooldown. */
public class KillAuraModule extends Module {
    private static final double RANGE = 4.0;

    public KillAuraModule() { super("KillAura", Category.COMBAT); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        Box area = mc.player.getBoundingBox().expand(RANGE);
        List<Entity> candidates = mc.world.getOtherEntities(mc.player, area, e ->
                e instanceof PlayerEntity p && p.isAlive() && !p.isSpectator());

        Entity target = null;
        double best = Double.MAX_VALUE;
        for (Entity e : candidates) {
            double dist = mc.player.squaredDistanceTo(e);
            if (dist < best) {
                best = dist;
                target = e;
            }
        }

        if (target != null) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
