package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Auto MLG: coloca agua sozinho antes de uma queda perigosa. Precisa de water bucket na hotbar. */
public class AutoMlgModule extends Module {
    private static final double FALL_TRIGGER = 3.5;
    private static final int SCAN_DISTANCE = 6;
    private static final int SAFE_DISTANCE = 2;

    private int restoreSlot = -1;
    private int cooldown;

    public AutoMlgModule() { super("AutoMLG", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        if (cooldown > 0) {
            cooldown--;
            if (cooldown == 0 && restoreSlot != -1) {
                p.getInventory().setSelectedSlot(restoreSlot);
                restoreSlot = -1;
            }
            return;
        }

        if (p.isOnGround() || p.fallDistance < FALL_TRIGGER) return;

        BlockPos landingSpot = findSolidBelow(mc, p);
        if (landingSpot == null) return;

        int waterSlot = findHotbarSlot(p, Items.WATER_BUCKET);
        if (waterSlot == -1) return;

        restoreSlot = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(waterSlot);

        BlockHitResult hit = new BlockHitResult(
                new Vec3d(landingSpot.getX() + 0.5, landingSpot.getY() + 1.0, landingSpot.getZ() + 0.5),
                Direction.UP, landingSpot, false);

        mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, hit);
        p.swingHand(Hand.MAIN_HAND);

        cooldown = 15;
    }

    private BlockPos findSolidBelow(MinecraftClient mc, ClientPlayerEntity p) {
        int px = p.getBlockX();
        int pz = p.getBlockZ();
        int startY = (int) Math.floor(p.getY());
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int i = 1; i <= SCAN_DISTANCE; i++) {
            pos.set(px, startY - i, pz);
            if (!mc.world.getBlockState(pos).isAir()) {
                return i <= SAFE_DISTANCE ? null : pos.toImmutable();
            }
        }
        return null;
    }

    private int findHotbarSlot(ClientPlayerEntity p, Item item) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = p.getInventory().getStack(i);
            if (stack.getItem() == item) return i;
        }
        return -1;
    }

    @Override
    public void onDisable() {
        restoreSlot = -1;
        cooldown = 0;
    }
}
