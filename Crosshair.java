package pl.pendzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class Crosshair {
    public static final String[] STYLES = {"krzyż", "kropka", "kółko", "kwadrat", "namalowany"};
    public static final String[] NAMES = {"biały", "zielony", "czerwony", "niebieski", "żółty", "różowy"};
    static final int[] COLORS = {0xFFFFFFFF, 0xFF34A853, 0xFFEA4335, 0xFF4285F4, 0xFFFBBC04, 0xFFFF5FB0};

    static void draw(GuiGraphics g, int x, int y) {
        Config c = PendziClient.config;
        int color = COLORS[Math.floorMod(c.crossColor, COLORS.length)];
        boolean override = false;
        var mc = Minecraft.getInstance();
        if (mc.screen == null && mc.hitResult instanceof EntityHitResult hit) {
            if (c.targetPlayer && hit.getEntity() instanceof Player) {
                color = COLORS[Math.floorMod(c.playerColor, COLORS.length)];
                override = true;
            } else if (c.targetMob && hit.getEntity() instanceof LivingEntity && !(hit.getEntity() instanceof Player)) {
                color = COLORS[Math.floorMod(c.mobColor, COLORS.length)];
                override = true;
            }
        }
        if (c.outline && c.crossStyle != 4) {
            shape(g, x - 1, y, 0xFF000000, false);
            shape(g, x + 1, y, 0xFF000000, false);
            shape(g, x, y - 1, 0xFF000000, false);
            shape(g, x, y + 1, 0xFF000000, false);
        }
        shape(g, x, y, color, override);
    }

    private static void shape(GuiGraphics g, int x, int y, int color, boolean override) {
        Config c = PendziClient.config;
        int s = c.crossSize, gap = c.crossGap, t = c.thickness;
        if (c.centerDot && c.crossStyle != 4) g.fill(x, y, x + 1, y + 1, color);
        switch (Math.floorMod(c.crossStyle, STYLES.length)) {
            case 0 -> {
                g.fill(x - gap - s, y, x - gap, y + t, color);
                g.fill(x + gap + t, y, x + gap + t + s, y + t, color);
                g.fill(x, y - gap - s, x + t, y - gap, color);
                g.fill(x, y + gap + t, x + t, y + gap + t + s, color);
            }
            case 1 -> g.fill(x - s / 4, y - s / 4, x + s / 4 + t, y + s / 4 + t, color);
            case 2 -> {
                for (int a = 0; a < 360; a += 8) {
                    int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * s);
                    int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * s);
                    g.fill(px, py, px + t, py + t, color);
                }
            }
            case 3 -> {
                g.fill(x - s, y - s, x + s + 1, y - s + t, color);
                g.fill(x - s, y + s + 1 - t, x + s + 1, y + s + 1, color);
                g.fill(x - s, y - s + t, x - s + t, y + s + 1 - t, color);
                g.fill(x + s + 1 - t, y - s + t, x + s + 1, y + s + 1 - t, color);
            }
            default -> {
                for (int i = 0; i < 225; i++) {
                    int p = c.paint.charAt(i) - '0';
                    int px = x - 7 + i % 15, py = y - 7 + i / 15;
                    if (p > 0) g.fill(px, py, px + 1, py + 1, override ? color : COLORS[(p - 1) % COLORS.length]);
                }
            }
        }
    }
}
