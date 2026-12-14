package dev.nexus.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class NexusScreen extends Screen {
    private static final int PANEL = 0xF0100D18, SIDEBAR = 0xFF17111F;
    private static final int ROW = 0xFF211A2B, ROW_HOVER = 0xFF30213D;
    private static final int PURPLE = 0xFFB56CFF, MUTED = 0xFF9B8AA8;
    private enum Category { COMBAT, VISUALS, MOVEMENT, PLAYER, HUD }
    private Category selected = Category.VISUALS;

    private final Entry[] entries = {
        new Entry("Fullbright", "Яркость мира", Category.VISUALS, () -> NexusClient.fullbrightEnabled, v -> NexusClient.fullbrightEnabled = v),
        new Entry("Zoom", "Приближение на C", Category.VISUALS, () -> NexusClient.zoomEnabled, v -> NexusClient.zoomEnabled = v),
        new Entry("Auto Sprint", "Автоматический спринт", Category.MOVEMENT, () -> NexusClient.autoSprintEnabled, v -> NexusClient.autoSprintEnabled = v),
        new Entry("HUD", "Основная панель", Category.HUD, () -> NexusClient.hudEnabled, v -> NexusClient.hudEnabled = v),
        new Entry("Coordinates", "Координаты игрока", Category.HUD, () -> NexusClient.coordsEnabled, v -> NexusClient.coordsEnabled = v),
        new Entry("FPS Counter", "Счётчик кадров", Category.HUD, () -> NexusClient.fpsEnabled, v -> NexusClient.fpsEnabled = v),
        new Entry("Armor HUD", "Прочность брони", Category.HUD, () -> NexusClient.armorEnabled, v -> NexusClient.armorEnabled = v),
        new Entry("Keystrokes", "Отображение клавиш", Category.HUD, () -> NexusClient.keystrokesEnabled, v -> NexusClient.keystrokesEnabled = v),
        new Entry("Clock", "Локальное время", Category.HUD, () -> NexusClient.clockEnabled, v -> NexusClient.clockEnabled = v)
    };

    public NexusScreen() { super(Text.literal("NEXUS")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int w = 430, h = 278, x = (width - w) / 2, y = (height - h) / 2;
        ctx.fill(x, y, x+w, y+h, PANEL);
        ctx.fill(x, y, x+w, y+3, PURPLE);
        ctx.fill(x, y+3, x+116, y+h, SIDEBAR);
        ctx.drawTextWithShadow(textRenderer, Text.literal("NEXUS"), x+15, y+15, PURPLE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.4"), x+15, y+29, MUTED);
        ctx.fill(x+12, y+45, x+104, y+46, 0xFF44334F);

        Category[] cats = Category.values();
        for (int i=0; i<cats.length; i++) {
            int cy=y+58+i*31;
            boolean active=selected==cats[i];
            boolean hover=mouseX>=x+9 && mouseX<=x+107 && mouseY>=cy && mouseY<=cy+25;
            if(active || hover) ctx.fill(x+9,cy,x+107,cy+25,active?0xFF49305F:ROW_HOVER);
            if(active) ctx.fill(x+9,cy+3,x+12,cy+22,PURPLE);
            ctx.drawTextWithShadow(textRenderer,Text.literal(cats[i].name()),x+19,cy+9,active?0xFFFFFFFF:MUTED);
        }
        ctx.drawTextWithShadow(textRenderer,Text.literal(selected.name()),x+132,y+16,0xFFF4EAFB);
        ctx.drawTextWithShadow(textRenderer,Text.literal("Выбери модуль и настрой свой интерфейс"),x+132,y+31,MUTED);
        ctx.fill(x+130,y+48,x+w-14,y+49,0xFF3B2D46);

        int visible=0;
        for(Entry e:entries) {
            if(e.category!=selected) continue;
            int ry=y+59+visible*39;
            boolean hover=mouseX>=x+130 && mouseX<=x+w-14 && mouseY>=ry && mouseY<=ry+33;
            ctx.fill(x+130,ry,x+w-14,ry+33,hover?ROW_HOVER:ROW);
            ctx.drawTextWithShadow(textRenderer,Text.literal(e.name),x+141,ry+6,0xFFF4EAFB);
            ctx.drawTextWithShadow(textRenderer,Text.literal(e.description),x+141,ry+19,MUTED);
            boolean on=e.enabled.get(); int bx=x+w-66;
            ctx.fill(bx,ry+9,bx+43,ry+25,on?0xFF7440A2:0xFF51485B);
            ctx.drawCenteredTextWithShadow(textRenderer,Text.literal(on?"ON":"OFF"),bx+21,ry+13,0xFFFFFFFF);
            visible++;
        }
        if(visible==0) ctx.drawTextWithShadow(textRenderer,Text.literal("Пока пусто — новые функции скоро"),x+141,y+82,MUTED);
        ctx.drawTextWithShadow(textRenderer,Text.literal("NEXUS  |  MADE FOR YOUR GAME"),x+14,y+h-18,MUTED);
        ctx.drawTextWithShadow(textRenderer,Text.literal("RIGHT SHIFT  •  CLOSE"),x+132,y+h-19,MUTED);
        super.render(ctx,mouseX,mouseY,delta);
    }

    @Override
    public boolean mouseClicked(double mouseX,double mouseY,int button) {
        if(button==0) {
            int w=430,h=278,x=(width-w)/2,y=(height-h)/2;
            Category[] cats=Category.values();
            for(int i=0;i<cats.length;i++) {
                int cy=y+58+i*31;
                if(mouseX>=x+9 && mouseX<=x+107 && mouseY>=cy && mouseY<=cy+25) { selected=cats[i]; return true; }
            }
            int visible=0;
            for(Entry e:entries) {
                if(e.category!=selected) continue;
                int ry=y+59+visible*39;
                if(mouseX>=x+130 && mouseX<=x+w-14 && mouseY>=ry && mouseY<=ry+33) {
                    e.setter.set(!e.enabled.get()); return true;
                }
                visible++;
            }
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }
    @Override public void close(){ if(client!=null) client.setScreen(null); }
    @Override public boolean shouldPause(){ return false; }
    private record Entry(String name,String description,Category category,BoolGetter enabled,BoolSetter setter){}
    @FunctionalInterface private interface BoolGetter{boolean get();}
    @FunctionalInterface private interface BoolSetter{void set(boolean value);}
}
