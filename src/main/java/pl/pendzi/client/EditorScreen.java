package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/** Menu z kafelkami oraz tryb układania HUD. */
public class EditorScreen extends Screen {
    private record Mod(String name, String category, Item icon, BooleanSupplier on, Runnable toggle, String settings) {}
    private record Setting(String label, String value, Runnable next) {}

    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("pendzi", "textures/logo.png");
    private static final String[] TABS = {"Wszystko", "HUD", "PvP", "Widok"};
    private static final int BG = 0xF5180F22, CARD = 0xFF241832, BUTTON = 0xFF35254B,
            ON = 0xFFB650CF, WHITE = 0xFFFFFFFF, GREY = 0xFFA596B5;

    private final Map<String, int[]> sizes = new HashMap<>();
    private final List<Mod> mods = new ArrayList<>();
    private boolean editing;
    private int tab, scroll;
    private String open;
    private int brush = 1;
    private Config.El dragged;
    private double offX, offY;

    public EditorScreen() { super(Component.literal("Pendzi Client")); }

    private int w() { return Math.min(420, width - 16); }
    private int h() { return Math.min(250, height - 16); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int cardW() { return (w() - 22) / 3; }

    private void hud(String name, String category, Item icon, Config.El e, String settings) {
        mods.add(new Mod(name, category, icon, () -> e.on, () -> e.on = !e.on, name));
    }

    @Override
    protected void init() {
        Config c = PendziClient.config;
        mods.clear();
        hud("Logo", "HUD", Items.AMETHYST_SHARD, c.logo, null);
        hud("Status zbroi", "PvP", Items.DIAMOND_CHESTPLATE, c.armor, null);
        hud("FPS", "HUD", Items.PAINTING, c.fps, null);
        hud("Ping", "HUD", Items.REPEATER, c.ping, null);
        hud("CPS", "PvP", Items.STONE_BUTTON, c.cps, null);
        hud("Koordynaty", "HUD", Items.FILLED_MAP, c.xyz, null);
        hud("Totemy", "PvP", Items.TOTEM_OF_UNDYING, c.totems, null);
        hud("Jabłka", "PvP", Items.GOLDEN_APPLE, c.gapples, null);
        hud("Strzały", "PvP", Items.ARROW, c.arrows, null);
        hud("Efekty", "PvP", Items.POTION, c.effects, null);
        hud("Klawisze", "PvP", Items.LEVER, c.keys, null);
        hud("Zasięg", "PvP", Items.FISHING_ROD, c.reach, null);
        hud("Prędkość", "HUD", Items.FEATHER, c.speed, null);
        hud("Zegar", "HUD", Items.CLOCK, c.clock, null);
        hud("Czas gry", "HUD", Items.EXPERIENCE_BOTTLE, c.playtime, null);
        hud("Śmierć", "HUD", Items.SKELETON_SKULL, c.death, null);
        hud("Kierunek", "HUD", Items.COMPASS, c.compass, null);
        hud("Pamięć RAM", "HUD", Items.REDSTONE, c.memory, null);
        hud("Serwer", "HUD", Items.OAK_SIGN, c.server, null);
        hud("Głód", "HUD", Items.COOKED_BEEF, c.food, null);
        hud("Info o itemie", "HUD", Items.CHEST, c.item, null);
        mods.add(new Mod("Celownik", "Widok", Items.TARGET, () -> c.crosshair, () -> c.crosshair = !c.crosshair, null));
        mods.add(new Mod("Zoom (C)", "Widok", Items.SPYGLASS, () -> c.zoom, () -> c.zoom = !c.zoom, null));
        mods.add(new Mod("Fullbright", "Widok", Items.GLOWSTONE, () -> c.fullbright, this::toggleFullbright, null));
        mods.add(new Mod("Bez deszczu", "Widok", Items.WATER_BUCKET, () -> c.noRain, () -> c.noRain = !c.noRain, null));
        mods.add(new Mod("Święta", "Widok", Items.SNOWBALL, () -> c.christmas, () -> c.christmas = !c.christmas, null));
        mods.add(new Mod("Auto sprint", "PvP", Items.LEATHER_BOOTS, () -> c.sprint, () -> {
            c.sprint = !c.sprint;
            if (!c.sprint) minecraft.options.keySprint.setDown(false);
        }, null));
        mods.add(new Mod("Auto skradanie", "PvP", Items.LEATHER_LEGGINGS, () -> c.sneak, () -> {
            c.sneak = !c.sneak;
            if (!c.sneak) minecraft.options.keyShift.setDown(false);
        }, null));
        mods.add(new Mod("Alarm 10%", "PvP", Items.BELL, () -> c.warning, () -> c.warning = !c.warning, null));
    }

    private void toggleFullbright() {
        Config c = PendziClient.config;
        c.fullbright = !c.fullbright;
        if (c.fullbright) {
            double now = minecraft.options.gamma().get();
            if (now <= 1.0) c.oldGamma = now;
        } else PendziClient.setGamma(minecraft, c.oldGamma);
    }

    private void resetLayout() {
        Config old = PendziClient.config;
        PendziClient.config = new Config();
        List<Hud.Part> fresh = Hud.parts();
        PendziClient.config = old;
        List<Hud.Part> mine = Hud.parts();
        for (int i = 0; i < mine.size(); i++) {
            mine.get(i).el().x = fresh.get(i).el().x;
            mine.get(i).el().y = fresh.get(i).el().y;
            mine.get(i).el().scale = 1f;
        }
    }

    private List<Mod> visible() {
        var favorites = PendziClient.config.favorites;
        return mods.stream().filter(m -> tab == 0 || m.category().equals(TABS[tab]))
                .sorted(java.util.Comparator.comparing((Mod m) -> !favorites.contains(m.name()))).toList();
    }

    private static final Map<String, String> DESC = Map.ofEntries(
            Map.entry("Status zbroi", "Wytrzymałość zbroi i przedmiotu w ręce."),
            Map.entry("Logo", "Napis Pendzi Client na ekranie."),
            Map.entry("FPS", "Liczba klatek na sekundę."),
            Map.entry("Ping", "Opóźnienie do serwera w milisekundach."),
            Map.entry("CPS", "Kliknięcia lewym przyciskiem na sekundę."),
            Map.entry("Koordynaty", "Twoja pozycja i kierunek."),
            Map.entry("Totemy", "Ile totemów masz w ekwipunku."),
            Map.entry("Jabłka", "Ile złotych jabłek masz w ekwipunku."),
            Map.entry("Strzały", "Ile zwykłych strzał masz w ekwipunku."),
            Map.entry("Efekty", "Aktywne mikstury i ich czas."),
            Map.entry("Klawisze", "Pokazuje wciskane WASD, mysz i spację."),
            Map.entry("Zasięg", "Odległość ostatniego uderzenia w cel."),
            Map.entry("Prędkość", "Twoja prędkość w blokach na sekundę."),
            Map.entry("Zegar", "Prawdziwa godzina."),
            Map.entry("Czas gry", "Czas od uruchomienia gry."),
            Map.entry("Śmierć", "Miejsce ostatniego zgonu i odległość."),
            Map.entry("Kierunek", "Strona świata, w którą patrzysz."),
            Map.entry("Pamięć RAM", "Zużycie pamięci przez grę."),
            Map.entry("Serwer", "Adres serwera, na którym grasz."),
            Map.entry("Głód", "Głód i ukryte nasycenie."),
            Map.entry("Info o itemie", "Nazwa i ilość przedmiotu w ręce."),
            Map.entry("Celownik", "Własny celownik. Styl 'namalowany': LPM maluje, PPM maże."),
            Map.entry("Zoom (C)", "Przybliża obraz, gdy trzymasz klawisz."),
            Map.entry("Fullbright", "Rozjaśnia ciemne miejsca."),
            Map.entry("Bez deszczu", "Ukrywa deszcz i burzę tylko u Ciebie."),
            Map.entry("Święta", "Padający śnieg w menu."),
            Map.entry("Auto sprint", "Biegniesz bez trzymania klawisza sprintu."),
            Map.entry("Auto skradanie", "Skradasz się bez trzymania klawisza."),
            Map.entry("Alarm 10%", "Dźwięk, gdy przedmiot zaraz się zepsuje."));

    private static String yes(boolean b) { return b ? "tak" : "nie"; }

    private List<Setting> settings() {
        Config c = PendziClient.config;
        List<Setting> list = new ArrayList<>();
        if ("global".equals(open)) {
            list.add(new Setting("Tło HUD", yes(c.background), () -> c.background = !c.background));
            list.add(new Setting("Akcent HUD", Hud.ACCENT_NAMES[c.accent % 6], () -> c.accent = (c.accent + 1) % 6));
            list.add(new Setting("Przyciąganie", yes(c.snap), () -> c.snap = !c.snap));
            list.add(new Setting("Układ HUD", "resetuj", this::resetLayout));
            list.add(new Setting("Wszystkie mody", "wyłącz", () -> mods.forEach(m -> {
                if (m.on().getAsBoolean()) m.toggle().run();
            })));
            return list;
        }
        Config.El e = element(open);
        if (e != null) {
            list.add(new Setting("Rozmiar", Math.round(e.scale * 100) + "%",
                    () -> e.scale = e.scale >= 1.95f ? 0.5f : e.scale + 0.25f));
            list.add(new Setting("Kolor", e.color < 0 ? "globalny" : Hud.ACCENT_NAMES[e.color % 6],
                    () -> e.color = e.color >= 5 ? -1 : e.color + 1));
            list.add(new Setting("Tło", yes(e.bg), () -> e.bg = !e.bg));
        }
        switch (open) {
            case "Status zbroi" -> {
                list.add(new Setting("Wartości", c.percent ? "%" : "liczby", () -> c.percent = !c.percent));
                list.add(new Setting("Układ", c.vertical ? "pion" : "poziom", () -> c.vertical = !c.vertical));
                list.add(new Setting("Kolory zużycia", yes(c.colors), () -> c.colors = !c.colors));
            }
            case "Celownik" -> {
                list.add(new Setting("Styl", Crosshair.STYLES[c.crossStyle % 5], () -> c.crossStyle = (c.crossStyle + 1) % 5));
                if (c.crossStyle == 4) {
                    list.add(new Setting("Pędzel", Crosshair.NAMES[brush - 1], () -> brush = brush % 6 + 1));
                    list.add(new Setting("Płótno", "wyczyść", () -> c.paint = "0".repeat(225)));
                } else {
                    list.add(new Setting("Kolor", Crosshair.NAMES[c.crossColor % 6], () -> c.crossColor = (c.crossColor + 1) % 6));
                    list.add(new Setting("Rozmiar", "" + c.crossSize, () -> c.crossSize = c.crossSize % 10 + 1));
                    list.add(new Setting("Przerwa", "" + c.crossGap, () -> c.crossGap = (c.crossGap + 1) % 7));
                }
            }
            case "Zoom (C)" -> list.add(new Setting("Siła", c.zoomPower + "x", () -> c.zoomPower = c.zoomPower >= 8 ? 2 : c.zoomPower + 1));
            case "Fullbright" -> list.add(new Setting("Jasność", "" + c.brightness, () -> c.brightness = c.brightness >= 16 ? 4 : c.brightness + 4));
            case "Bez deszczu" -> list.add(new Setting("Usuń też burzę", yes(c.noThunder), () -> c.noThunder = !c.noThunder));
            case "Święta" -> {
                list.add(new Setting("Śnieg", "" + c.snow, () -> c.snow = c.snow >= 150 ? 0 : c.snow + 30));
            }
            case "Auto sprint" -> list.add(new Setting("Tylko do przodu", yes(c.sprintForward), () -> c.sprintForward = !c.sprintForward));
            case "Auto skradanie" -> list.add(new Setting("Tylko na ziemi", yes(c.sneakGround), () -> c.sneakGround = !c.sneakGround));
            case "Alarm 10%" -> {
                list.add(new Setting("Próg", c.alarmAt + "%", () -> c.alarmAt = c.alarmAt >= 30 ? 5 : c.alarmAt + 5));
                list.add(new Setting("Ton", c.alarmPitch < 1 ? "niski" : "wysoki", () -> c.alarmPitch = c.alarmPitch < 1 ? 1.6f : 0.6f));
            }
            default -> {}
        }
        return list;
    }

    private Config.El element(String modName) {
        String[] names = {"Status zbroi", "FPS", "Ping", "CPS", "Koordynaty", "Totemy", "Jabłka", "Efekty", "Klawisze",
                "Prędkość", "Zegar", "Śmierć", "Strzały", "Pamięć RAM", "Czas gry", "Kierunek", "Serwer", "Głód",
                "Zasięg", "Info o itemie", "Logo"};
        for (int i = 0; i < names.length; i++)
            if (names[i].equals(modName)) return Hud.parts().get(i).el();
        return null;
    }

    private int colW() { return Math.min(200, w() - 160); }
    private int gridX() { return left() + w() - 132; }
    private int gridY() { return top() + 84; }
    private boolean painting() { return "Celownik".equals(open) && PendziClient.config.crossStyle == 4; }

    private void paintAt(double mx, double my, int button) {
        if (!painting() || !in(mx, my, gridX(), gridY(), 120, 120)) return;
        Config c = PendziClient.config;
        char[] cells = c.paint.toCharArray();
        cells[(int) (my - gridY()) / 8 * 15 + (int) (mx - gridX()) / 8] = (char) ('0' + (button == 1 ? 0 : brush));
        c.paint = new String(cells);
    }

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
    }

    private void button(GuiGraphics g, String label, int x, int y, int w, int color) {
        rounded(g, x, y, w, 16, color);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 4, WHITE, false);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Config c = PendziClient.config;
        if (c.christmas) {
            long t = System.currentTimeMillis();
            for (int i = 0; i < c.snow; i++) {
                int x = (int) ((i * 97L + (long) (Math.sin(t / 900.0 + i) * 8) + width) % width);
                int y = (int) ((t / (25 + i % 5 * 8) + i * 53L) % height);
                g.fill(x, y, x + 2, y + 2, 0xCCFFFFFF);
            }
        }
        if (editing) {
            g.drawCenteredString(font, "Przeciągaj elementy, scroll = rozmiar", width / 2, height / 2 - 20, WHITE);
            button(g, "Wróć do menu", width / 2 - 55, height / 2, 110, ON);
            g.nextStratum();
            for (Hud.Part p : Hud.parts())
                if (p.el().on) sizes.put(p.name(), Hud.draw(g, p));
            return;
        }
        int x = left(), y = top();
        rounded(g, x, y, w(), h(), BG);
        g.pose().pushMatrix();
        g.pose().translate(x + 10, y + 9);
        g.pose().scale(0.22f, 0.22f);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 720, 79, 720, 79);
        g.pose().popMatrix();
        button(g, "Ustawienia", x + w() - 152, y + 10, 68, "global".equals(open) ? ON : BUTTON);
        button(g, "Edytuj HUD", x + w() - 80, y + 10, 72, BUTTON);
        for (int i = 0; i < TABS.length; i++)
            button(g, TABS[i], x + 8 + i * 62, y + 34, 58, i == tab ? ON : BUTTON);

        if (open != null) {
            String title = "global".equals(open) ? "Ustawienia" : open;
            g.drawString(font, title, x + 12, y + 56, ON, false);
            int line = y + 68;
            var desc = Component.literal(DESC.getOrDefault(open, "Wygląd całego HUD."));
            for (var text : font.split(desc, w() - 24)) {
                g.drawString(font, text, x + 12, line, GREY, false);
                line += 9;
            }
            List<Setting> list = settings();
            for (int i = 0; i < list.size(); i++)
                button(g, list.get(i).label() + ": " + list.get(i).value(), x + 12, y + 90 + i * 20, colW(), BUTTON);
            button(g, "Gotowe", x + w() / 2 - 40, y + h() - 22, 80, ON);
            if (painting()) {
                for (int i = 0; i < 225; i++) {
                    int px = gridX() + i % 15 * 8, py = gridY() + i / 15 * 8, p = c.paint.charAt(i) - '0';
                    g.fill(px, py, px + 7, py + 7, p > 0 ? Crosshair.COLORS[(p - 1) % 6] : i == 112 ? 0xFF4A5066 : BUTTON);
                }
            } else if ("Celownik".equals(open)) Crosshair.draw(g, x + w() - 72, y + 144);
            return;
        }

        g.enableScissor(x, y + 56, x + w(), y + h() - 6);
        List<Mod> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = x + 8 + (i % 3) * (cardW() + 3), cy = y + 56 + (i / 3) * 75 - scroll;
            rounded(g, cx, cy, cardW(), 72, CARD);
            g.drawCenteredString(font, (c.favorites.contains(m.name()) ? "★ " : "") + m.name(), cx + cardW() / 2, cy + 6, m.on().getAsBoolean() ? WHITE : GREY);
            g.pose().pushMatrix();
            g.pose().translate(cx + cardW() / 2 - 12, cy + 20);
            g.pose().scale(1.5f, 1.5f);
            g.renderItem(new ItemStack(m.icon()), 0, 0);
            g.pose().popMatrix();
            int bx = cx + 5;
            button(g, "⚙", bx, cy + 51, 18, BUTTON);
            bx += 21;
            boolean on = m.on().getAsBoolean();
            button(g, on ? "Włączone" : "Wyłączone", bx, cy + 51, cx + cardW() - 5 - bx, on ? ON : BUTTON);
        }
        g.disableScissor();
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
        double mx = event.x(), my = event.y();
        if (editing) {
            dragged = at(mx, my);
            if (dragged != null) {
                offX = mx - dragged.x;
                offY = my - dragged.y;
            } else if (in(mx, my, width / 2 - 55, height / 2, 110, 16)) editing = false;
            return true;
        }
        int x = left(), y = top();
        if (in(mx, my, x + w() - 152, y + 10, 68, 16)) {
            open = "global";
            return true;
        }
        if (in(mx, my, x + w() - 80, y + 10, 72, 16)) {
            editing = true;
            open = null;
            return true;
        }
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 8 + i * 62, y + 34, 58, 16)) {
                tab = i;
                scroll = 0;
                open = null;
                return true;
            }
        if (open != null) {
            List<Setting> list = settings();
            for (int i = 0; i < list.size(); i++)
                if (in(mx, my, x + 12, y + 90 + i * 20, colW(), 16)) {
                    list.get(i).next().run();
                    return true;
                }
            if (in(mx, my, x + w() / 2 - 40, y + h() - 22, 80, 16)) open = null;
            paintAt(mx, my, event.button());
            return true;
        }
        if (my < y + 56 || my >= y + h() - 6) return true;
        List<Mod> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = x + 8 + (i % 3) * (cardW() + 3), cy = y + 56 + (i / 3) * 75 - scroll;
            if (event.button() == 1 && in(mx, my, cx, cy, cardW(), 72)) {
                var favorites = PendziClient.config.favorites;
                if (!favorites.remove(m.name())) favorites.add(m.name());
            } else if (in(mx, my, cx + 26, cy + 51, cardW() - 31, 16)) m.toggle().run();
            else if (in(mx, my, cx, cy, cardW(), 72)) open = m.settings() != null ? m.settings() : m.name();
            else continue;
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!editing) {
            paintAt(event.x(), event.y(), event.button());
            return true;
        }
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        int step = PendziClient.config.snap ? 5 : 1;
        dragged.x = Math.clamp((int) (event.x() - offX) / step * step, 0, width - 10);
        dragged.y = Math.clamp((int) (event.y() - offY) / step * step, 0, height - 10);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (editing) {
            Config.El e = at(mx, my);
            if (e != null) e.scale = Math.clamp(e.scale + (float) sy * 0.1f, 0.5f, 2.5f);
        } else {
            int max = Math.max(0, (visible().size() + 2) / 3 * 75 - (h() - 62));
            scroll = Math.clamp(scroll - (int) (sy * 25), 0, max);
        }
        return true;
    }

    @Override
    public void removed() { PendziClient.config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
