package com.hackclient.module;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class CrosshairModule extends Module {
    public CrosshairModule() {
        super("Crosshair", Category.RENDER);

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, tickCounter) -> {
            ModuleManager.ORE_ESP.render(ctx);
            if (!isEnabled()) {
                vanilla.render(ctx, tickCounter);
                return;
            }
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;

            int cx = mc.getWindow().getScaledWidth() / 2;
            int cy = mc.getWindow().getScaledHeight() / 2;

            boolean onPlayer = mc.crosshairTarget != null
                    && mc.crosshairTarget.getType() == HitResult.Type.ENTITY
                    && ((EntityHitResult) mc.crosshairTarget).getEntity() instanceof PlayerEntity;

            int color = onPlayer ? 0xFFFF0000 : 0xFFFFFFFF;

            // ===== AJUSTE O TAMANHO AQUI =====
            int plus = 4;
            int d = 7;
            int arm = 3;
            int dashLen = 3;
            int dashGap = 2;
            int barW = 30;
            int barH = 2;
            // =================================

            ctx.fill(cx - plus, cy, cx + plus + 1, cy + 1, color);
            ctx.fill(cx, cy - plus, cx + 1, cy + plus + 1, color);

            ctx.fill(cx - d, cy - d, cx - d + arm, cy - d + 1, color);
            ctx.fill(cx - d, cy - d, cx - d + 1, cy - d + arm, color);
            ctx.fill(cx + d - arm + 1, cy - d, cx + d + 1, cy - d + 1, color);
            ctx.fill(cx + d, cy - d, cx + d + 1, cy - d + arm, color);
            ctx.fill(cx - d, cy + d, cx - d + arm, cy + d + 1, color);
            ctx.fill(cx - d, cy + d - arm + 1, cx - d + 1, cy + d + 1, color);
            ctx.fill(cx + d - arm + 1, cy + d, cx + d + 1, cy + d + 1, color);
            ctx.fill(cx + d, cy + d - arm + 1, cx + d + 1, cy + d + 1, color);

            if (onPlayer) {
                int o = d + dashGap;
                ctx.fill(cx - o - dashLen, cy, cx - o, cy + 1, color);
                ctx.fill(cx + o + 1, cy, cx + o + 1 + dashLen, cy + 1, color);
                ctx.fill(cx, cy - o - dashLen, cx + 1, cy - o, color);
                ctx.fill(cx, cy + o + 1, cx + 1, cy + o + 1 + dashLen, color);
            }

            float progress = mc.player.getAttackCooldownProgress(0.0f);
            if (progress < 1.0f) {
                int bx = cx - barW / 2;
                int by = cy + d + dashGap + dashLen + 5;
                ctx.fill(bx, by, bx + barW, by + barH, 0xAA000000);
                ctx.fill(bx, by, bx + (int) (barW * progress), by + barH, 0xFFFFFFFF);
            }
        });
    }
}
