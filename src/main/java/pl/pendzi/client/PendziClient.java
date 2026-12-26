package pl.pendzi.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PendziClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyMapping toggleHudKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pendziclient.toggle_hud",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
            }
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("pendziclient", "client_hud"),
                (graphics, tickCounter) -> renderHud(graphics, Minecraft.getInstance())
        );
    }

    private static void renderHud(GuiGraphics graphics, Minecraft client) {
        if (!hudEnabled || client.player == null || client.options.hideGui) {
            return;
        }

        int x = 8;
        int y = 8;
        int white = 0xFFFFFFFF;
        int pink = 0xFFFF72D2;
        int purple = 0xFFCA8BFF;

        graphics.fill(x - 4, y - 4, x + 116, y + 57, 0x990D0618);
        graphics.fill(x - 4, y - 4, x + 116, y - 2, pink);

        graphics.drawString(client.font, "PENDZI CLIENT", x, y, pink, true);
        graphics.drawString(client.font, "FPS: " + client.getFps(), x, y + 14, white, true);

        double dx = client.player.getX() - client.player.xo;
        double dz = client.player.getZ() - client.player.zo;
        int cpsPlaceholder = 0;

        graphics.drawString(client.font,
                String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ()),
                x, y + 27, purple, true);
        graphics.drawString(client.font, "HUD: RIGHT SHIFT", x, y + 40, white, true);
    }
}
