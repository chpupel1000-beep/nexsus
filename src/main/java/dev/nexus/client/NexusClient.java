package dev.nexus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.TitleScreenEvents;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class NexusClient implements ClientModInitializer {
    public static final String NAME = "NEXUS";
    public static final int PURPLE = 0xFFB56CFF;

    // Visual modules. These are local presentation/settings only.
    public static boolean hudEnabled = true;
    public static boolean coordsEnabled = true;
    public static boolean fpsEnabled = true;
    public static boolean armorEnabled = true;
    public static boolean keystrokesEnabled = false;
    public static boolean clockEnabled = false;
    public static boolean fullbrightEnabled = false;
    public static boolean zoomEnabled = true;
    public static boolean autoSprintEnabled = false;
    public static boolean targetIndicator = false;
    public static boolean cpsEnabled = true;
    public static boolean hitEffects = false;
    public static boolean speedEnabled = false;
    public static boolean playerInfoEnabled = false;
    public static boolean animationsEnabled = true;
    public static boolean compactLayout = false;

    private static KeyBinding openGuiKey;
    private static KeyBinding zoomKey;
    private static double previousGamma = 0.5;
    private static boolean gammaWasCaptured;
    private static boolean zoomHeld;
    private static int previousFov = 70;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexus.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.nexus"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexus.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C,
                "category.nexus"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) client.setScreen(new NexusScreen());
            updateFullbright(client);
            updateZoom(client);
            if (client.player != null && autoSprintEnabled && client.player.forwardSpeed > 0.0f
                    && !client.player.isSneaking() && !client.player.isUsingItem()) {
                client.player.setSprinting(true);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(drawContext));

        // Keep the vanilla title screen intact and provide a direct entry to the NEXUS menu.
        TitleScreenEvents.AFTER_INIT.register((client, titleScreen, scaledWidth, scaledHeight) -> {
            titleScreen.addDrawableChild(ButtonWidget.builder(Text.literal("NEXUS MENU"), button ->
                    client.setScreen(new NexusTitleScreen(titleScreen)))
                .dimensions(scaledWidth / 2 - 100, scaledHeight / 4 + 120, 200, 20).build());
        });
    }

    private static void updateFullbright(MinecraftClient client) {
        if (client.player == null) return;
        if (fullbrightEnabled) {
            if (!gammaWasCaptured) {
                previousGamma = client.options.getGamma().getValue();
                gammaWasCaptured = true;
            }
            client.options.getGamma().setValue(16.0);
        } else if (gammaWasCaptured) {
            client.options.getGamma().setValue(previousGamma);
            gammaWasCaptured = false;
        }
    }

    private static void updateZoom(MinecraftClient client) {
        if (client.player == null) {
            zoomHeld = false;
            return;
        }
        boolean pressed = zoomEnabled && zoomKey.isPressed();
        if (pressed && !zoomHeld) {
            previousFov = client.options.getFov().getValue();
            zoomHeld = true;
        }
        if (zoomHeld && pressed) {
             client.options.getFov().setValue(Math.min(previousFov, 30));
        } else if (zoomHeld) {
            client.options.getFov().setValue(previousFov);
            zoomHeld = false;
        }
    }

    private static void renderHud(net.minecraft.client.gui.DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hudEnabled || client.player == null || client.world == null) return;

        int x = 8;
        int y = 8;
        int line = 12;
        int panelWidth = 142;
        int lines = 1 + (fpsEnabled ? 1 : 0) + (coordsEnabled ? 1 : 0) + (clockEnabled ? 1 : 0);
        ctx.fill(x, y, x + panelWidth, y + 8 + lines * line, 0xA9100B18);
        ctx.fill(x, y, x + 2, y + 8 + lines * line, PURPLE);
        ctx.drawTextWithShadow(client.textRenderer, Text.literal("NEXUS"), x + 8, y + 5, PURPLE);
        int rowY = y + 18;
        if (fpsEnabled) {
            ctx.drawTextWithShadow(client.textRenderer, Text.literal("FPS  " + client.getCurrentFps()), x + 8, rowY, 0xFFE8DDF4);
            rowY += line;
        }
        if (coordsEnabled) {
            var pos = client.player.getPos();
            String coordinates = String.format("XYZ  %s %s %s", MathHelper.floor(pos.x), MathHelper.floor(pos.y), MathHelper.floor(pos.z));
            ctx.drawTextWithShadow(client.textRenderer, Text.literal(coordinates), x + 8, rowY, 0xFFE8DDF4);
            rowY += line;
        }
        if (clockEnabled) {
            ctx.drawTextWithShadow(client.textRenderer, Text.literal("TIME  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))), x + 8, rowY, 0xFFE8DDF4);
        }

        if (armorEnabled) renderArmor(ctx, client);
        if (keystrokesEnabled) renderKeys(ctx, client);
    }

    private static void renderArmor(net.minecraft.client.gui.DrawContext ctx, MinecraftClient client) {
        int x = 8;
        int y = client.getWindow().getScaledHeight() - 30;
        ctx.fill(x, y, x + 92, y + 22, 0xA9100B18);
        ctx.fill(x, y, x + 2, y + 22, PURPLE);
        int index = 0;
        for (var stack : client.player.getArmorItems()) {
            int slotX = x + 7 + index * 20;
            ctx.drawItem(stack, slotX, y + 3);
            if (!stack.isEmpty() && stack.isDamageable()) {
                int remaining = stack.getMaxDamage() - stack.getDamage();
                ctx.drawTextWithShadow(client.textRenderer, Text.literal(Integer.toString(remaining)), slotX + 2, y + 14, 0xFFFFFFFF);
            }
            index++;
        }
    }

    private static void renderKeys(net.minecraft.client.gui.DrawContext ctx, MinecraftClient client) {
        int x = client.getWindow().getScaledWidth() - 72;
        int y = client.getWindow().getScaledHeight() - 62;
        drawKey(ctx, client, x + 24, y, "W", client.options.forwardKey.isPressed());
        drawKey(ctx, client, x, y + 21, "A", client.options.leftKey.isPressed());
        drawKey(ctx, client, x + 24, y + 21, "S", client.options.backKey.isPressed());
        drawKey(ctx, client, x + 48, y + 21, "D", client.options.rightKey.isPressed());
        drawKey(ctx, client, x, y + 42, "SPC", client.options.jumpKey.isPressed());
    }

    private static void drawKey(net.minecraft.client.gui.DrawContext ctx, MinecraftClient client, int x, int y, String label, boolean pressed) {
        int color = pressed ? 0xFF7436B5 : 0xCC17111F;
        ctx.fill(x, y, x + 21, y + 18, color);
        ctx.drawCenteredTextWithShadow(client.textRenderer, Text.literal(label), x + 10, y + 5, 0xFFFFFFFF);
    }
}
