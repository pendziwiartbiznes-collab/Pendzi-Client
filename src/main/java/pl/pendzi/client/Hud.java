package pl.pendzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.List;

public class Hud {
    public record Part(String name, Config.El el) {}
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    public static List<Part> parts() {
        Config c = PendziClient.config;
        return List.of(new Part("armor", c.armor), new Part("fps", c.fps), new Part("ping", c.ping),
                new Part("cps", c.cps), new Part("xyz", c.xyz), new Part("totems", c.totems), new Part("gapples", c.gapples));
    }

    static void countClicks() {
        Minecraft mc = Minecraft.getInstance();
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !wasDown && mc.screen == null) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
    }

    /** Rysuje element i zwraca {szerokość, wysokość} przed skalowaniem. */
    public static int[] draw(GuiGraphics g, Part p) {
        g.pose().pushMatrix();
        g.pose().translate(p.el().x, p.el().y);
        g.pose().scale(p.el().scale, p.el().scale);
        int[] size = switch (p.name()) {
            case "armor" -> armor(g);
            case "totems" -> count(g, Items.TOTEM_OF_UNDYING);
            case "gapples" -> count(g, Items.GOLDEN_APPLE);
            default -> text(g, line(p.name()));
        };
        g.pose().popMatrix();
        return size;
    }

    private static String line(String name) {
        Minecraft mc = Minecraft.getInstance();
        return switch (name) {
            case "fps" -> "FPS: " + mc.getFps();
            case "cps" -> "CPS: " + clicks.size();
            case "ping" -> {
                var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                yield "Ping: " + (info == null ? 0 : info.getLatency()) + " ms";
            }
            default -> "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                    + mc.player.getBlockZ() + " (" + mc.player.getDirection().getName() + ")";
        };
    }

    private static void box(GuiGraphics g, int w, int h) {
        if (PendziClient.config.background) g.fill(-2, -2, w + 2, h + 2, 0x90302218);
    }

    private static int[] text(GuiGraphics g, String s) {
        var font = Minecraft.getInstance().font;
        int w = font.width(s);
        box(g, w, 9);
        g.drawString(font, s, 0, 0, 0xFFF2E3C2);
        return new int[]{w, 9};
    }

    private static int[] count(GuiGraphics g, Item item) {
        var inv = Minecraft.getInstance().player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (inv.getItem(i).is(item)) n += inv.getItem(i).getCount();
        box(g, 36, 16);
        g.renderItem(new ItemStack(item), 0, 0);
        g.drawString(Minecraft.getInstance().font, "x" + n, 19, 4, 0xFFF2E3C2);
        return new int[]{36, 16};
    }

    private static int[] armor(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = PendziClient.config;
        int w = c.vertical ? 66 : 250, h = c.vertical ? 88 : 16;
        box(g, w, h);
        int i = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            int x = c.vertical ? 0 : i * 50, y = c.vertical ? i * 18 : 0;
            i++;
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            int max = stack.getMaxDamage(), left = max - stack.getDamageValue();
            float part = (float) left / max;
            int color = !c.colors ? 0xFFF2E3C2 : part > 0.5f ? 0xFF7CFC6A : part > 0.2f ? 0xFFFFE14D : 0xFFFF4D4D;
            g.renderItem(stack, x, y);
            g.drawString(mc.font, c.percent ? Math.round(part * 100) + "%" : String.valueOf(left), x + 19, y + 4, color);
        }
        return new int[]{w, h};
    }
}
