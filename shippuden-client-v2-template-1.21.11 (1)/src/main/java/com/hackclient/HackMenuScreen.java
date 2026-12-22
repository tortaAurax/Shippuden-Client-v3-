package com.hackclient;

import com.hackclient.module.Module;
import com.hackclient.module.Module.Category;
import com.hackclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Menu estilo Lunar Client: abas de categoria na lateral + lista de modulos. */
public class HackMenuScreen extends Screen {

    private static final int SIDEBAR_W = 90;
    private static final int ROW_H = 22;
    private static final int GAP = 4;
    private static final int PANEL_PAD = 10;

    private Category selected = Category.COMBAT;

    public HackMenuScreen() { super(Text.literal("Hack Client")); }

    private static Map<Category, List<Module>> groupByCategory() {
        Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);
        for (Module m : ModuleManager.all()) {
            byCategory.computeIfAbsent(m.getCategory(), k -> new ArrayList<>()).add(m);
        }
        return byCategory;
    }

    private static String categoryLabel(Category c) {
        return switch (c) {
            case COMBAT -> "Combat";
            case MOVEMENT -> "Movement";
            case RENDER -> "Render";
            case MISC -> "Misc";
        };
    }

    private static Text moduleLabel(Module m) {
        Formatting color = m.isEnabled() ? Formatting.GREEN : Formatting.GRAY;
        return Text.literal(m.getName()).formatted(color)
                .append(Text.literal("  [" + (m.isEnabled() ? "ON" : "OFF") + "]").formatted(color));
    }

    @Override
    protected void init() {
        this.clearChildren();

        int panelX = this.width / 2 - (SIDEBAR_W + 180) / 2;
        int panelY = this.height / 2 - 110;

        // ===== abas de categoria (lateral) =====
        int tabY = panelY + 30;
        for (Category c : Category.values()) {
            Category captured = c;
            Text label = c == selected
                    ? Text.literal("> " + categoryLabel(c)).formatted(Formatting.WHITE, Formatting.BOLD)
                    : Text.literal(categoryLabel(c)).formatted(Formatting.GRAY);
            ButtonWidget tab = ButtonWidget.builder(label, b -> {
                selected = captured;
                this.init();
            }).dimensions(panelX, tabY, SIDEBAR_W, ROW_H).build();
            this.addDrawableChild(tab);
            tabY += ROW_H + GAP;
        }

        // ===== lista de modulos da categoria selecionada =====
        int listX = panelX + SIDEBAR_W + PANEL_PAD;
        int listY = panelY + 30;

        for (Module m : groupByCategory().getOrDefault(selected, List.of())) {
            ButtonWidget btn = ButtonWidget.builder(moduleLabel(m), b -> {
                m.toggle();
                b.setMessage(moduleLabel(m));
            }).dimensions(listX, listY, 180, ROW_H).build();
            this.addDrawableChild(btn);
            listY += ROW_H + GAP;
        }

        if (selected == Category.RENDER) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Escolher minerios >"),
                    b -> MinecraftClient.getInstance().setScreen(new OreSelectScreen(this)))
                    .dimensions(listX, listY, 180, ROW_H).build());
            listY += ROW_H + GAP;
        }
        if (selected == Category.MISC) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Nick customizado >"),
                    b -> MinecraftClient.getInstance().setScreen(new NickScreen(this)))
                    .dimensions(listX, listY, 180, ROW_H).build());
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int panelX = this.width / 2 - (SIDEBAR_W + 180) / 2;
        int panelY = this.height / 2 - 110;
        int panelW = SIDEBAR_W + 180 + PANEL_PAD * 2;
        int panelH = 230;

        ctx.fill(panelX - PANEL_PAD, panelY - 5, panelX - PANEL_PAD + panelW, panelY - 5 + panelH, 0xDD101014);
        ctx.fill(panelX - PANEL_PAD, panelY - 5, panelX - PANEL_PAD + panelW, panelY - 4, 0xFF3A3A50);
        int sepX = panelX + SIDEBAR_W + PANEL_PAD / 2;
        ctx.fill(sepX, panelY - 5, sepX + 1, panelY - 5 + panelH, 0xFF2A2A38);

        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Hack Client").formatted(Formatting.AQUA, Formatting.BOLD),
                this.width / 2, panelY - 20, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
