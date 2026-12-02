package com.example.macelegit;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MaceScreen extends Screen {
    private ButtonWidget mainBtn, playersBtn, mobsBtn;

    public MaceScreen() {
        super(Text.literal("Mace Legit"));
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int cx = width / 2 - 100;
        int y = height / 2 - 50;

        mainBtn = addDrawableChild(ButtonWidget.builder(label("Mace Legit", Config.maceLegit), b -> {
            Config.maceLegit = !Config.maceLegit;
            b.setMessage(label("Mace Legit", Config.maceLegit));
        }).dimensions(cx, y, 200, 20).build());

        playersBtn = addDrawableChild(ButtonWidget.builder(label("Players", Config.players), b -> {
            Config.players = !Config.players;
            b.setMessage(label("Players", Config.players));
        }).dimensions(cx, y + 30, 200, 20).build());

        mobsBtn = addDrawableChild(ButtonWidget.builder(label("Mobs", Config.mobs), b -> {
            Config.mobs = !Config.mobs;
            b.setMessage(label("Mobs", Config.mobs));
        }).dimensions(cx, y + 55, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx, y + 90, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 75, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Settings"), width / 2, height / 2 - 62, 0xFFAAAAAA);
    }
}
