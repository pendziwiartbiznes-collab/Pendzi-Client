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

    private int w() { return Math.min(480, width - 16); }
    private int h() { return Math.min(290, height - 16); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int cols() { return Math.clamp(PendziClient.config.columns, 3, 5); }
    private int cardW() { return (w() - 16 - (cols() - 1) * 3) / cols(); }
    private int cardX(int i) { return left() + 8 + (i % cols()) * (cardW() + 3); }
    private int cardY(int i) { return top() + 58 + (i / cols()) * 49 - Math.round(scrollShown); }
    private int settingX(int i, int n) { return left() + 12 + (n > 6 ? (i % 2) * (colW() + 4) : 0); }
    private int settingY(int i, int n) { return top() + 90 + (n > 6 ? i / 2 : i) * 20; }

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
            list.add(new Setting("Gradient od", GRAD_NAMES[c.grad1 % 8], () -> c.grad1 = (c.grad1 + 1) % 8));
            list.add(new Setting("Gradient do", GRAD_NAMES[c.grad2 % 8], () -> c.grad2 = (c.grad2 + 1) % 8));
            list.add(new Setting("Kafelki w rzędzie", "" + cols(), () -> c.columns = cols() >= 5 ? 3 : cols() + 1));
            list.add(new Setting("Animacje", yes(c.animations), () -> c.animations = !c.animations));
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

    private static final String[] GRAD_NAMES = {"fiolet", "róż", "błękit", "turkus", "zieleń", "złoto", "pomarańcz", "czerwień"};
    private static final int[] GRAD = {0xFF8B3DE0, 0xFFE8409A, 0xFF3D7BFF, 0xFF19C3C9, 0xFF2FBF6B, 0xFFE8B020, 0xFFF27A2E, 0xFFE5484D};

    private final Map<String, Float> anim = new HashMap<>();
    private final long opened = System.currentTimeMillis();
    private long lastFrame = System.currentTimeMillis();
    private float scrollShown, step = 1;

    private static int mix(int a, int b, float t) {
        t = Math.clamp(t, 0f, 1f);
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255, to = b >>> shift & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }

    private float animate(String key, boolean target) {
        float goal = target ? 1 : 0;
        float now = anim.getOrDefault(key, goal);
        now += (goal - now) * step;
        anim.put(key, now);
        return now;
    }

    /** Gładki prostokąt z poziomym gradientem, rysowany w prawdziwych pikselach ekranu. */
    private void round(GuiGraphics g, int x, int y, int w, int h, int r, int from, int to) {
        float k = (float) minecraft.getWindow().getGuiScale();
        int pw = Math.round(w * k), ph = Math.round(h * k), pr = Math.round(r * k);
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(1 / k, 1 / k);
        int i = 0;
        while (i < pw) {
            int edge = Math.min(i, pw - 1 - i);
            int step = edge < pr ? 1 : Math.max(1, Math.round(k));
            if (from == to && edge >= pr) step = pw - pr - i;
            int next = Math.min(pw, i + Math.max(1, step));
            int inset = 0;
            if (edge < pr) {
                double d = pr - edge - 0.5;
                inset = (int) Math.round(pr - Math.sqrt(pr * pr - d * d));
            }
            g.fill(i, inset, next, ph - inset, mix(from, to, (float) i / pw));
            i = next;
        }
        g.pose().popMatrix();
    }

    private void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        round(g, x, y, w, h, r, color, color);
    }

    private int first() { return GRAD[PendziClient.config.grad1 % GRAD.length]; }
    private int second() { return GRAD[PendziClient.config.grad2 % GRAD.length]; }

    private void button(GuiGraphics g, String label, int x, int y, int w, boolean active, boolean hover) {
        if (active) round(g, x, y, w, 16, 7, first(), second());
        else round(g, x, y, w, 16, 7, hover ? 0xFF48336A : BUTTON);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 4, WHITE, false);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Config c = PendziClient.config;
        long time = System.currentTimeMillis();
        step = c.animations ? (float) (1 - Math.exp(-(time - lastFrame) / 60.0)) : 1;
        lastFrame = time;
        scrollShown += (scroll - scrollShown) * step;
        if (c.christmas) {
            for (int i = 0; i < c.snow; i++) {
                int x = (int) ((i * 97L + (long) (Math.sin(time / 900.0 + i) * 8) + width) % width);
                int y = (int) ((time / (25 + i % 5 * 8) + i * 53L) % height);
                g.fill(x, y, x + 2, y + 2, 0xCCFFFFFF);
            }
        }
        if (editing) {
            g.drawCenteredString(font, "Przeciągaj elementy, scroll = rozmiar", width / 2, height / 2 - 20, WHITE);
            button(g, "Wróć do menu", width / 2 - 55, height / 2, 110, true, false);
            g.nextStratum();
            for (Hud.Part p : Hud.parts())
                if (p.el().on) sizes.put(p.name(), Hud.draw(g, p));
            return;
        }
        float intro = c.animations ? Math.min(1f, (time - opened) / 220f) : 1;
        float ease = 1 - (1 - intro) * (1 - intro) * (1 - intro);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f + (1 - ease) * 24);
        g.pose().scale(0.9f + 0.1f * ease, 0.9f + 0.1f * ease);
        g.pose().translate(-width / 2f, -height / 2f);
        drawMenu(g, mouseX, mouseY);
        g.pose().popMatrix();
    }

    private void drawMenu(GuiGraphics g, int mouseX, int mouseY) {
        Config c = PendziClient.config;
        int x = left(), y = top();
        round(g, x - 1, y - 1, w() + 2, h() + 2, 13, first(), second());
        round(g, x, y, w(), h(), 12, BG);
        g.pose().pushMatrix();
        g.pose().translate(x + 10, y + 9);
        g.pose().scale(0.22f, 0.22f);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 720, 79, 720, 79);
        g.pose().popMatrix();
        button(g, "Ustawienia", x + w() - 152, y + 10, 68, "global".equals(open),
                in(mouseX, mouseY, x + w() - 152, y + 10, 68, 16));
        button(g, "Edytuj HUD", x + w() - 80, y + 10, 72, false, in(mouseX, mouseY, x + w() - 80, y + 10, 72, 16));
        for (int i = 0; i < TABS.length; i++)
            button(g, TABS[i], x + 8 + i * 62, y + 35, 58, i == tab, in(mouseX, mouseY, x + 8 + i * 62, y + 35, 58, 16));

        if (open != null) {
            drawDetails(g, mouseX, mouseY);
            return;
        }
        g.enableScissor(x, y + 56, x + w(), y + h() - 6);
        List<Mod> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            boolean on = m.on().getAsBoolean();
            boolean over = in(mouseX, mouseY, cx, cy, cw, 46) && mouseY >= y + 56 && mouseY < y + h() - 6;
            float hover = animate("h" + m.name(), over), power = animate("o" + m.name(), on);
            cy -= Math.round(hover * 2);
            if (hover > 0.05f || power > 0.05f)
                round(g, cx - 1, cy - 1, cw + 2, 48, 9, mix(CARD, first(), Math.max(hover, power)),
                        mix(CARD, second(), Math.max(hover, power)));
            round(g, cx, cy, cw, 46, 8, mix(CARD, 0xFF30224A, hover));
            g.renderItem(new ItemStack(m.icon()), cx + 6, cy + 6);
            String name = (c.favorites.contains(m.name()) ? "★ " : "") + m.name();
            g.drawString(font, font.plainSubstrByWidth(name, cw - 28), cx + 26, cy + 10, on ? WHITE : GREY, false);
            g.drawString(font, on ? "Włączone" : "Wyłączone", cx + 7, cy + 31, mix(GREY, WHITE, power), false);
            int sx = cx + cw - 29;
            round(g, sx, cy + 28, 23, 13, 6, mix(0xFF4A3D5E, first(), power), mix(0xFF4A3D5E, second(), power));
            round(g, sx + 2 + Math.round(power * 10), cy + 30, 9, 9, 4, WHITE);
        }
        g.disableScissor();
    }

    private void drawDetails(GuiGraphics g, int mouseX, int mouseY) {
        Config c = PendziClient.config;
        int x = left(), y = top();
        g.drawString(font, "global".equals(open) ? "Ustawienia" : open, x + 12, y + 56, second(), false);
        int line = y + 68;
        var desc = Component.literal(DESC.getOrDefault(open, "Wygląd menu i HUD."));
        for (var text : font.split(desc, w() - 24)) {
            g.drawString(font, text, x + 12, line, GREY, false);
            line += 9;
        }
        List<Setting> list = settings();
        int n = list.size();
        for (int i = 0; i < n; i++)
            button(g, list.get(i).label() + ": " + list.get(i).value(), settingX(i, n), settingY(i, n), colW(), false,
                    in(mouseX, mouseY, settingX(i, n), settingY(i, n), colW(), 16));
        if ("global".equals(open)) round(g, x + 12, y + h() - 40, w() - 24, 10, 5, first(), second());
        button(g, "Gotowe", x + w() / 2 - 40, y + h() - 22, 80, true, false);
        if (painting()) {
            for (int i = 0; i < 225; i++) {
                int px = gridX() + i % 15 * 8, py = gridY() + i / 15 * 8, p = c.paint.charAt(i) - '0';
                g.fill(px, py, px + 7, py + 7, p > 0 ? Crosshair.COLORS[(p - 1) % 6] : i == 112 ? 0xFF4A5066 : BUTTON);
            }
        } else if ("Celownik".equals(open)) Crosshair.draw(g, x + w() - 72, y + 144);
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
            if (in(mx, my, x + 8 + i * 62, y + 35, 58, 16)) {
                tab = i;
                scroll = 0;
                scrollShown = 0;
                open = null;
                return true;
            }
        if (open != null) {
            List<Setting> list = settings();
            int n = list.size();
            for (int i = 0; i < n; i++)
                if (in(mx, my, settingX(i, n), settingY(i, n), colW(), 16)) {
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
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            if (!in(mx, my, cx, cy, cw, 46)) continue;
            if (event.button() == 1) {
                if (!c().favorites.remove(m.name())) c().favorites.add(m.name());
            } else if (in(mx, my, cx + cw - 33, cy + 24, 31, 20)) m.toggle().run();
            else open = m.name();
            return true;
        }
        return true;
    }

    private static Config c() { return PendziClient.config; }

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
            int max = Math.max(0, (visible().size() + cols() - 1) / cols() * 49 - (h() - 64));
            scroll = Math.clamp(scroll - (int) (sy * 25), 0, max);
        }
        return true;
    }

    @Override
    public void removed() { PendziClient.config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
