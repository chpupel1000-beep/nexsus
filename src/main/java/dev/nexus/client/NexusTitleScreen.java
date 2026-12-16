package dev.nexus.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class NexusTitleScreen extends Screen {
    private final Screen parent;
    private static final int PURPLE = 0xFFB56CFF;
    private static final int TEXT = 0xFFF4EAFB;
    private static final int MUTED = 0xFFB6A7C2;

    public NexusTitleScreen(Screen parent) {
        super(Text.literal("NEXUS CLIENT"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (width - buttonWidth) / 2;
        int y = height / 2 - 12;
        int gap = 29;
        addDrawableChild(ButtonWidget.builder(Text.literal("ОДИНОЧНАЯ ИГРА"), b ->
                client.setScreen(new SelectWorldScreen(this)))
            .dimensions(x, y, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("СЕТЕВАЯ ИГРА"), b ->
                client.setScreen(new MultiplayerScreen(this)))
            .dimensions(x, y + gap, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("НАСТРОЙКИ"), b ->
                client.setScreen(new OptionsScreen(this, client.options)))
            .dimensions(x, y + gap * 2, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("ВНЕШНИЙ ВИД / CLICKGUI"), b ->
                client.setScreen(new NexusScreen()))
            .dimensions(x, y + gap * 3, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("ВЕРНУТЬСЯ"), b -> client.setScreen(parent))
            .dimensions(x, y + gap * 4, buttonWidth, 22).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Solid backdrop: no vanilla blur shader.
        ctx.fill(0, 0, width, height, 0xFF090610);
        for (int i = 0; i < height; i += 4) {
            int alpha = Math.max(0, 22 - (i * 22 / Math.max(1, height)));
            ctx.fill(0, i, width, i + 4, (alpha << 24) | 0x24102E);
        }
        ctx.fill(width / 2 - 2, 0, width / 2 + 2, height, 0x187A42B5);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("NEXUS"), width / 2, height / 2 - 112, PURPLE);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("CLIENT  •  1.21.4"), width / 2, height / 2 - 91, MUTED);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("YOUR GAME. YOUR STYLE."), width / 2, height / 2 + 160, TEXT);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
