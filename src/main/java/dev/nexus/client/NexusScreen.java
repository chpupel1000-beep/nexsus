package dev.nexus.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class NexusScreen extends Screen {
    private static final int PANEL = 0xF5100D19, SIDEBAR = 0xFF17111F;
    private static final int ROW = 0xFF211A2B, ROW_HOVER = 0xFF30213D;
    private static final int PURPLE = 0xFFB56CFF, MUTED = 0xFF9B8AA8;
    private enum Category { COMBAT, VISUALS, MOVEMENT, PLAYER, HUD, SETTINGS }
    private Category selected = Category.VISUALS;

    private final Entry[] entries = {
        new Entry("Target Indicator", "Локальный индикатор выбранной цели", Category.COMBAT, () -> NexusClient.targetIndicator, v -> NexusClient.targetIndicator = v),
        new Entry("CPS Counter", "Счётчик кликов в секунду", Category.COMBAT, () -> NexusClient.cpsEnabled, v -> NexusClient.cpsEnabled = v),
        new Entry("Hit Effects", "Визуальная индикация удара", Category.COMBAT, () -> NexusClient.hitEffects, v -> NexusClient.hitEffects = v),
        new Entry("Fullbright", "Повышенная яркость мира", Category.VISUALS, () -> NexusClient.fullbrightEnabled, v -> NexusClient.fullbrightEnabled = v),
        new Entry("Zoom", "Приближение на клавишу C", Category.VISUALS, () -> NexusClient.zoomEnabled, v -> NexusClient.zoomEnabled = v),
        new Entry("Speed Display", "Отображение скорости игрока", Category.MOVEMENT, () -> NexusClient.speedEnabled, v -> NexusClient.speedEnabled = v),
        new Entry("Auto Sprint", "Автоматический спринт", Category.MOVEMENT, () -> NexusClient.autoSprintEnabled, v -> NexusClient.autoSprintEnabled = v),
        new Entry("Player Info", "Информация о текущем игроке", Category.PLAYER, () -> NexusClient.playerInfoEnabled, v -> NexusClient.playerInfoEnabled = v),
        new Entry("HUD", "Основная панель NEXUS", Category.HUD, () -> NexusClient.hudEnabled, v -> NexusClient.hudEnabled = v),
        new Entry("Coordinates", "Координаты игрока", Category.HUD, () -> NexusClient.coordsEnabled, v -> NexusClient.coordsEnabled = v),
        new Entry("FPS Counter", "Счётчик кадров", Category.HUD, () -> NexusClient.fpsEnabled, v -> NexusClient.fpsEnabled = v),
        new Entry("Armor HUD", "Прочность брони", Category.HUD, () -> NexusClient.armorEnabled, v -> NexusClient.armorEnabled = v),
        new Entry("Keystrokes", "Отображение нажатых клавиш", Category.HUD, () -> NexusClient.keystrokesEnabled, v -> NexusClient.keystrokesEnabled = v),
        new Entry("Clock", "Локальное время", Category.HUD, () -> NexusClient.clockEnabled, v -> NexusClient.clockEnabled = v),
        new Entry("Animations", "Плавные эффекты интерфейса", Category.SETTINGS, () -> NexusClient.animationsEnabled, v -> NexusClient.animationsEnabled = v),
        new Entry("Compact Layout", "Компактное расположение модулей", Category.SETTINGS, () -> NexusClient.compactLayout, v -> NexusClient.compactLayout = v)
    };

    public NexusScreen() { super(Text.literal("NEXUS CLIENT")); }

    private static void rounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        // Small clipped corners, drawn without shaders or blur.
        ctx.fill(x + 3, y, x + w - 3, y + h, color);
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Deliberately do not call renderBackground(): the GUI stays crisp and unblurred.
        ctx.fill(0, 0, width, height, 0xFF080610);
        int w = Math.min(620, width - 24), h = Math.min(390, height - 24);
        int x = (width - w) / 2, y = (height - h) / 2;
        rounded(ctx, x, y, w, h, PANEL);
        ctx.fill(x + 8, y, x + w - 8, y + 3, PURPLE);
        rounded(ctx, x + 5, y + 5, 150, h - 10, SIDEBAR);
        ctx.drawTextWithShadow(textRenderer, Text.literal("NEXUS"), x + 18, y + 17, PURPLE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.4"), x + 18, y + 32, MUTED);
        ctx.fill(x + 16, y + 53, x + 143, y + 54, 0xFF44334F);

        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int cy = y + 65 + i * 39;
            boolean active = selected == cats[i];
            boolean hover = mouseX >= x + 13 && mouseX <= x + 146 && mouseY >= cy && mouseY <= cy + 31;
            if (active || hover) rounded(ctx, x + 12, cy, 134, 31, active ? 0xFF49305F : ROW_HOVER);
            if (active) ctx.fill(x + 13, cy + 6, x + 16, cy + 25, PURPLE);
            ctx.drawTextWithShadow(textRenderer, Text.literal(cats[i].name()), x + 25, cy + 11, active ? 0xFFFFFFFF : MUTED);
        }

        int contentX = x + 172;
        ctx.drawTextWithShadow(textRenderer, Text.literal(selected.name()), contentX, y + 20, 0xFFF4EAFB);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Настрой свой игровой интерфейс"), contentX, y + 36, MUTED);
        ctx.fill(contentX, y + 55, x + w - 18, y + 56, 0xFF3B2D46);

        int rowHeight = NexusClient.compactLayout ? 34 : 43;
        int visible = 0;
        for (Entry e : entries) {
            if (e.category != selected) continue;
            int ry = y + 67 + visible * rowHeight;
            if (ry + rowHeight - 4 > y + h - 35) break;
            boolean hover = mouseX >= contentX && mouseX <= x + w - 18 && mouseY >= ry && mouseY <= ry + rowHeight - 5;
            rounded(ctx, contentX, ry, w - 190, rowHeight - 5, hover ? ROW_HOVER : ROW);
            ctx.drawTextWithShadow(textRenderer, Text.literal(e.name), contentX + 11, ry + 5, 0xFFF4EAFB);
            ctx.drawTextWithShadow(textRenderer, Text.literal(e.description), contentX + 11, ry + 18, MUTED);
            boolean on = e.enabled.get();
            int bx = x + w - 76;
            rounded(ctx, bx, ry + 7, 48, 20, on ? 0xFF7440A2 : 0xFF51485B);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(on ? "ON" : "OFF"), bx + 24, ry + 13, 0xFFFFFFFF);
            visible++;
        }
        if (visible == 0) ctx.drawTextWithShadow(textRenderer, Text.literal("Нет доступных настроек"), contentX + 10, y + 82, MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal("NEXUS  |  MADE FOR YOUR GAME"), x + 17, y + h - 20, MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLOSE"), contentX, y + h - 20, MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int w = Math.min(620, width - 24), h = Math.min(390, height - 24);
            int x = (width - w) / 2, y = (height - h) / 2;
            Category[] cats = Category.values();
            for (int i = 0; i < cats.length; i++) {
                int cy = y + 65 + i * 39;
                if (mouseX >= x + 12 && mouseX <= x + 146 && mouseY >= cy && mouseY <= cy + 31) { selected = cats[i]; return true; }
            }
            int rowHeight = NexusClient.compactLayout ? 34 : 43;
            int visible = 0;
            for (Entry e : entries) {
                if (e.category != selected) continue;
                int ry = y + 67 + visible * rowHeight;
                if (ry + rowHeight - 4 > y + h - 35) break;
                if (mouseX >= x + 172 && mouseX <= x + w - 18 && mouseY >= ry && mouseY <= ry + rowHeight - 5) {
                    e.setter.set(!e.enabled.get()); return true;
                }
                visible++;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override public void close() { if (client != null) client.setScreen(null); }
    @Override public boolean shouldPause() { return false; }
    private record Entry(String name, String description, Category category, BoolGetter enabled, BoolSetter setter) {}
    @FunctionalInterface private interface BoolGetter { boolean get(); }
    @FunctionalInterface private interface BoolSetter { void set(boolean value); }
}
