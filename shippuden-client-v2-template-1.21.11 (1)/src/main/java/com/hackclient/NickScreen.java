package com.hackclient;

import com.hackclient.module.NickModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class NickScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;

    public NickScreen(Screen parent) {
        super(Text.literal("Nick customizado"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, this.height / 2 - 30, 200, 20,
                Text.literal("Nick"));
        field.setMaxLength(16);
        field.setText(NickModule.getNick());
        this.addDrawableChild(field);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Salvar"), b -> {
            NickModule.setNick(field.getText());
            MinecraftClient.getInstance().setScreen(parent);
        }).dimensions(this.width / 2 - 100, this.height / 2, 95, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Limpar"), b -> {
            NickModule.setNick("");
            field.setText("");
        }).dimensions(this.width / 2 + 5, this.height / 2, 95, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("< Voltar"),
                b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(this.width / 2 - 60, this.height / 2 + 40, 120, 20).build());

        this.setInitialFocus(field);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("So visual: muda como voce VE seu proprio nome. Outros nao veem."),
                this.width / 2, this.height / 2 - 55, 0xFFAAAAAA);
    }

    @Override
    public boolean shouldPause() { return false; }
}
