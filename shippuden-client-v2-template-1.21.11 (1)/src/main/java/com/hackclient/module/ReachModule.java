package com.hackclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;

/**
 * Aumenta a distancia de ataque e de interacao com blocos.
 * Em muitos servidores o anti-cheat tambem confere isso do lado do
 * servidor, entao pode nao funcionar online.
 */
public class ReachModule extends Module {
    private static final double REACH = 6.0;

    private Double originalEntityRange;
    private Double originalBlockRange;

    public ReachModule() { super("Reach", Category.COMBAT); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null) return;

        EntityAttributeInstance entityRange =
                client.player.getAttributeInstance(EntityAttributes.GENERIC_ENTITY_INTERACTION_RANGE);
        EntityAttributeInstance blockRange =
                client.player.getAttributeInstance(EntityAttributes.GENERIC_BLOCK_INTERACTION_RANGE);

        if (entityRange != null) {
            if (originalEntityRange == null) originalEntityRange = entityRange.getBaseValue();
            entityRange.setBaseValue(REACH);
        }
        if (blockRange != null) {
            if (originalBlockRange == null) originalBlockRange = blockRange.getBaseValue();
            blockRange.setBaseValue(REACH);
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        EntityAttributeInstance entityRange =
                mc.player.getAttributeInstance(EntityAttributes.GENERIC_ENTITY_INTERACTION_RANGE);
        EntityAttributeInstance blockRange =
                mc.player.getAttributeInstance(EntityAttributes.GENERIC_BLOCK_INTERACTION_RANGE);

        if (entityRange != null && originalEntityRange != null) entityRange.setBaseValue(originalEntityRange);
        if (blockRange != null && originalBlockRange != null) blockRange.setBaseValue(originalBlockRange);

        originalEntityRange = null;
        originalBlockRange = null;
    }
}
