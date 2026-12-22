package com.hackclient.module;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Ore ESP: marca minerios escolhidos com quadrados coloridos na tela, mesmo atras de paredes. */
public class OreEspModule extends Module {

    public enum Ore {
        DIAMOND("Diamante", 0xFF55FFFF, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE),
        EMERALD("Esmeralda", 0xFF00FF55, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE),
        GOLD("Ouro", 0xFFFFD700, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE),
        IRON("Ferro", 0xFFD8AF93, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE),
        COAL("Carvao", 0xFF888888, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE),
        COPPER("Cobre", 0xFFE07B39, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE),
        LAPIS("Lapis", 0xFF3355FF, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE),
        REDSTONE("Redstone", 0xFFFF2222, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE),
        DEBRIS("Netherite", 0xFFB5651D, Blocks.ANCIENT_DEBRIS),
        QUARTZ("Quartzo", 0xFFEFEFEF, Blocks.NETHER_QUARTZ_ORE),
        NETHER_GOLD("Ouro do Nether", 0xFFFFE066, Blocks.NETHER_GOLD_ORE);

        public final String label;
        public final int color;
        public final Block[] blocks;

        Ore(String label, int color, Block... blocks) {
            this.label = label;
            this.color = color;
            this.blocks = blocks;
        }
    }

    private static final int RADIUS = 24;
    private static final int MAX_RESULTS = 400;

    private static final Set<Ore> SELECTED = EnumSet.of(Ore.DIAMOND);
    private static Map<Block, Ore> lookup;

    private List<int[]> found = new ArrayList<>(); // x, y, z, cor
    private int tickCounter;

    public OreEspModule() { super("OreESP", Category.RENDER); }

    public static boolean isSelected(Ore ore) { return SELECTED.contains(ore); }

    public static void toggleOre(Ore ore) {
        if (!SELECTED.remove(ore)) SELECTED.add(ore);
    }

    private static Map<Block, Ore> lookup() {
        if (lookup == null) {
            lookup = new HashMap<>();
            for (Ore o : Ore.values()) {
                for (Block b : o.blocks) lookup.put(b, o);
            }
        }
        return lookup;
    }

    @Override
    public void onEnable() { tickCounter = 0; }

    @Override
    public void onDisable() { found = new ArrayList<>(); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        if (tickCounter++ % 10 != 0) return;

        Map<Block, Ore> map = lookup();
        List<int[]> result = new ArrayList<>();
        BlockPos origin = mc.player.getBlockPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        outer:
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    Ore ore = map.get(block);
                    if (ore != null && SELECTED.contains(ore)) {
                        result.add(new int[]{pos.getX(), pos.getY(), pos.getZ(), ore.color});
                        if (result.size() >= MAX_RESULTS) break outer;
                    }
                }
            }
        }
        found = result;
    }

    /** Chamado todo frame pelo HUD (veja CrosshairModule). */
    public void render(DrawContext ctx) {
        if (!isEnabled() || found.isEmpty()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();
        double tanHalf = Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);
        double aspect = (double) w / h;

        Vec3d eye = mc.player.getEyePos();
        double yaw = Math.toRadians(mc.player.getYaw());
        double pitch = Math.toRadians(mc.player.getPitch());
        Vec3d forward = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d up = right.crossProduct(forward);

        for (int[] o : found) {
            Vec3d d = new Vec3d(o[0] + 0.5 - eye.x, o[1] + 0.5 - eye.y, o[2] + 0.5 - eye.z);
            double z = d.dotProduct(forward);
            if (z < 0.5) continue;

            double sx = w / 2.0 + (d.dotProduct(right) / (z * tanHalf * aspect)) * (w / 2.0);
            double sy = h / 2.0 - (d.dotProduct(up) / (z * tanHalf)) * (h / 2.0);
            if (sx < -20 || sx > w + 20 || sy < -20 || sy > h + 20) continue;

            int size = (int) Math.max(3, Math.min(30, (h / 2.0) / (z * tanHalf)));
            int half = size / 2;
            int x = (int) sx, y = (int) sy, c = o[3];

            ctx.fill(x - half, y - half, x + half + 1, y - half + 1, c);   // topo
            ctx.fill(x - half, y + half, x + half + 1, y + half + 1, c);   // base
            ctx.fill(x - half, y - half, x - half + 1, y + half + 1, c);   // esquerda
            ctx.fill(x + half, y - half, x + half + 1, y + half + 1, c);   // direita
        }
    }
}
