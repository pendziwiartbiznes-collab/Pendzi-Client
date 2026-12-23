package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;

public class Crosshair {
    public static final String[] STYLES = {"krzyż", "kropka", "kółko", "kwadrat", "namalowany"};
    public static final String[] NAMES = {"biały", "zielony", "czerwony", "niebieski", "żółty", "różowy"};
    static final int[] COLORS = {0xFFFFFFFF, 0xFF34A853, 0xFFEA4335, 0xFF4285F4, 0xFFFBBC04, 0xFFFF5FB0};

    static void draw(GuiGraphics g, int x, int y) {
        Config c = PendziClient.config;
        int color = COLORS[Math.floorMod(c.crossColor, COLORS.length)], s = c.crossSize, gap = c.crossGap;
        switch (Math.floorMod(c.crossStyle, STYLES.length)) {
            case 0 -> {
                g.fill(x - gap - s, y, x - gap, y + 1, color);
                g.fill(x + gap + 1, y, x + gap + 1 + s, y + 1, color);
                g.fill(x, y - gap - s, x + 1, y - gap, color);
                g.fill(x, y + gap + 1, x + 1, y + gap + 1 + s, color);
            }
            case 1 -> g.fill(x - s / 4, y - s / 4, x + s / 4 + 1, y + s / 4 + 1, color);
            case 2 -> {
                for (int a = 0; a < 360; a += 8) {
                    int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * s);
                    int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * s);
                    g.fill(px, py, px + 1, py + 1, color);
                }
            }
            case 4 -> {
                for (int i = 0; i < 225; i++) {
                    int p = c.paint.charAt(i) - '0';
                    int px = x - 7 + i % 15, py = y - 7 + i / 15;
                    if (p > 0) g.fill(px, py, px + 1, py + 1, COLORS[(p - 1) % COLORS.length]);
                }
            }
            default -> {
                g.fill(x - s, y - s, x + s + 1, y - s + 1, color);
                g.fill(x - s, y + s, x + s + 1, y + s + 1, color);
                g.fill(x - s, y - s + 1, x - s + 1, y + s, color);
                g.fill(x + s, y - s + 1, x + s + 1, y + s, color);
            }
        }
    }
}
