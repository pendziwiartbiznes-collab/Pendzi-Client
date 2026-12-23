package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.HashMap;
import java.util.Map;

public class EditorScreen extends Screen {
    private final Map<String, int[]> sizes = new HashMap<>();
    private Config.El dragged;
    private double offX, offY;

    public EditorScreen() { super(Component.literal("Pendzi Client")); }

    @Override
    protected void init() {
        Config c = PendziClient.config;
        int i = 0;
        for (Hud.Part p : Hud.parts())
            toggle(i++, p.name() + ": " + onOff(p.el().on), () -> p.el().on = !p.el().on);
        toggle(i++, "Zbroja: " + (c.percent ? "%" : "numerki"), () -> c.percent = !c.percent);
        toggle(i++, "Układ: " + (c.vertical ? "pion" : "poziom"), () -> c.vertical = !c.vertical);
        toggle(i++, "Tło: " + onOff(c.background), () -> c.background = !c.background);
        toggle(i++, "Kolory: " + onOff(c.colors), () -> c.colors = !c.colors);
        toggle(i, "Alarm 10%: " + onOff(c.warning), () -> c.warning = !c.warning);
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void toggle(int i, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> { action.run(); rebuildWidgets(); })
                .bounds(width / 2 - 112 + (i % 2) * 114, 30 + (i / 2) * 22, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Przeciągnij element | scroll = rozmiar", width / 2, 14, 0xFFF2E3C2);
        for (Hud.Part p : Hud.parts())
            if (p.el().on) sizes.put(p.name(), Hud.draw(g, p));
    }

    private Config.El at(double mx, double my) {
        for (Hud.Part p : Hud.parts()) {
            int[] s = sizes.get(p.name());
            Config.El e = p.el();
            if (e.on && s != null && mx >= e.x && my >= e.y
                    && mx <= e.x + s[0] * e.scale && my <= e.y + s[1] * e.scale) return e;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        dragged = at(event.x(), event.y());
        if (dragged == null) return super.mouseClicked(event, doubleClick);
        offX = event.x() - dragged.x;
        offY = event.y() - dragged.y;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        dragged.x = Math.clamp((int) (event.x() - offX), 0, width - 10);
        dragged.y = Math.clamp((int) (event.y() - offY), 0, height - 10);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        Config.El e = at(mx, my);
        if (e == null) return super.mouseScrolled(mx, my, sx, sy);
        e.scale = Math.clamp(e.scale + (float) sy * 0.1f, 0.5f, 2.5f);
        return true;
    }

    @Override
    public void removed() { PendziClient.config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
