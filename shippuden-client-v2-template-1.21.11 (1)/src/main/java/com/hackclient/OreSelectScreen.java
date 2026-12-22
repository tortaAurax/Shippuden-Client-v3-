package com.hackclient;

import com.hackclient.module.OreEspModule;
import com.hackclient.module.OreEspModule.Ore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class OreSelectScreen extends Screen {
    private final Screen parent;

    public OreSelectScreen(Screen parent) {
        super(Text.literal("Escolher minerios"));
        this.parent = parent;
    }

    private static Text label(Ore ore) {
        return Text.literal(ore.label + ": " + (OreEspModule.isSelected(ore) ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 130, h = 20, gap = 6;
        Ore[] ores = Ore.values();
        int rows = (ores.length + 1) / 2;
        int totalW = w * 2 + gap;
        int x0 = this.width / 2 - totalW / 2;
        int y0 = this.height / 2 - (rows * (h + gap)) / 2 - 5;

        for (int i = 0; i < ores.length; i++) {
            Ore ore = ores[i];
            int x = x0 + (i % 2) * (w + gap);
            int y = y0 + (i / 2) * (h + gap);
            this.addDrawableChild(ButtonWidget.builder(label(ore), b -> {
                OreEspModule.toggleOre(ore);
                b.setMessage(label(ore));
            }).dimensions(x, y, w, h).build());
        }

        int by = y0 + rows * (h + gap) + 4;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("< Voltar"),
                b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(this.width / 2 - 60, by, 120, h).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
