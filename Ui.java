package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;

/** Wspólny wygląd: kolory i zaokrąglone panele. */
class Ui {
    static final int BG = 0xFA0B0912, PANEL = 0xFF14111D, CARD = 0xFF1B1727, HOVER = 0xFF2A2340,
            LINE = 0xFF2E2845, VIOLET = 0xFF8B5CF6, LILAC = 0xFFC4A7FF, WHITE = 0xFFFFFFFF, GREY = 0xFF938CA8;

    static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    /** Panel z cieniem i cienką ramką. */
    static void panel(GuiGraphics g, int x, int y, int w, int h, int fill) {
        rounded(g, x - 3, y - 1, w + 6, h + 6, 0x30000000);
        rounded(g, x - 1, y - 1, w + 2, h + 2, LINE);
        rounded(g, x, y, w, h, fill);
    }

    static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
