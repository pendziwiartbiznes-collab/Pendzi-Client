package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Szafa z pelerynami: miniatury po lewej, duży podgląd po prawej. */
public class CapeScreen extends Screen {
    private static final String[][] CAPES = {
            {"gwiazdy", "Gwiazdy"}, {"zachod", "Zachód"}, {"torii", "Torii"}, {"sakura", "Sakura"},
            {"pendzi", "Pendzi"}, {"noc", "Noc"}, {"arcane", "Arcane"}, {"angel", "Angel"}};
    private final Screen parent;

    public CapeScreen(Screen parent) {
        super(Component.literal("Peleryny"));
        this.parent = parent;
    }

    private int cell() { return Math.min(58, (width - 150) / 4); }
    private int left() { return (width - cell() * 4 - 130) / 2; }
    private int cellX(int i) { return left() + i % 4 * cell(); }
    private int cellY(int i) { return 40 + i / 4 * 84; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void cape(GuiGraphics g, String id, int x, int y, float scale) {
        Identifier texture = Cosmetics.capeTexture(id);
        if (texture == null) return;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 1f, 1f, 10, 16, 64, 32);
        g.pose().popMatrix();
    }

    private void button(GuiGraphics g, String label, int x, int y, int w, boolean active, int mouseX, int mouseY) {
        g.fill(x, y, x + w, y + 18, active ? 0xFF8B5CF6 : in(mouseX, mouseY, x, y, w, 18) ? 0xFF2C2C36 : 0xFF1A1A20);
        g.drawCenteredString(font, label, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xF208080A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Config c = PendziClient.config;
        g.drawString(font, "Peleryny", left(), 18, 0xFF8B5CF6, false);
        for (int i = 0; i < CAPES.length; i++) {
            int x = cellX(i), y = cellY(i), w = cell() - 4;
            boolean on = CAPES[i][0].equals(c.cape);
            g.fill(x, y, x + w, y + 80, on ? 0xFF8B5CF6 : in(mouseX, mouseY, x, y, w, 80) ? 0xFF3A3A46 : 0xFF202028);
            g.fill(x + 1, y + 1, x + w - 1, y + 79, 0xFF121217);
            cape(g, CAPES[i][0], x + (w - 35) / 2, y + 6, 3.5f);
            g.drawCenteredString(font, CAPES[i][1], x + w / 2, y + 68, 0xFFFFFFFF);
        }
        int px = left() + cell() * 4 + 6;
        g.fill(px, 40, px + 120, height - 58, 0xFF141419);
        if (c.cape.isEmpty()) g.drawCenteredString(font, "Brak peleryny", px + 60, 110, 0xFF77777F);
        else {
            float scale = Math.min(10f, (height - 112) / 16f);
            cape(g, c.cape, Math.round(px + 60 - 5 * scale), 46, scale);
        }
        int y = height - 46;
        button(g, "Animacja: " + (c.capeShine ? "tak" : "nie"), left(), y, 100, c.capeShine, mouseX, mouseY);
        button(g, "Elytra: " + (c.capeElytra ? "tak" : "nie"), left() + 104, y, 90, c.capeElytra, mouseX, mouseY);
        button(g, "Zdejmij", left() + 198, y, 70, false, mouseX, mouseY);
        button(g, "Wróć", px, y, 120, false, mouseX, mouseY);
        g.drawString(font, "Pelerynę widzisz tylko Ty. W grze naciśnij F5.", left(), height - 20, 0xFF6B6B75, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        Config c = PendziClient.config;
        for (int i = 0; i < CAPES.length; i++)
            if (in(mx, my, cellX(i), cellY(i), cell() - 4, 80)) c.cape = CAPES[i][0];
        int y = height - 46;
        if (in(mx, my, left(), y, 100, 18)) c.capeShine = !c.capeShine;
        if (in(mx, my, left() + 104, y, 90, 18)) c.capeElytra = !c.capeElytra;
        if (in(mx, my, left() + 198, y, 70, 18)) c.cape = "";
        if (in(mx, my, left() + cell() * 4 + 6, y, 120, 18)) onClose();
        c.save();
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
