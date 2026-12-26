package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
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
    private static final int BG = 0xFA0B0912, CARD = 0xFF17131F, BUTTON = 0xFF221D30, HOVER = 0xFF2A2340,
            ON = 0xFF8B5CF6, WHITE = 0xFFFFFFFF, GREY = 0xFF938CA8;

    private final Map<String, int[]> sizes = new HashMap<>();
    private final List<Mod> mods = new ArrayList<>();
    private boolean editing;
    private int tab, scroll;
    private String open;
    private int brush = 1;
    private boolean scrolling;
    private Config.El dragged;
    private double offX, offY;

    private final Screen parent;

    public EditorScreen() { this(null); }

    public EditorScreen(Screen parent) {
        super(Component.literal("Pendzi Client"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        if (editing) editing = false;
        else if (open != null) open = null;
        else minecraft.setScreen(parent);
    }

    private static final int SIDE = 96;
    private int w() { return Math.min(540, width - 12); }
    private int h() { return Math.min(300, height - 12); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int mainX() { return left() + SIDE; }
    private int mainW() { return w() - SIDE; }
    private int cols() { return Math.clamp(PendziClient.config.columns, 3, 5); }
    private int cardW() { return (mainW() - 16 - (cols() - 1) * 4) / cols(); }
    private int cardX(int i) { return mainX() + 8 + (i % cols()) * (cardW() + 4); }
    private int cardY(int i) { return top() + 34 + (i / cols()) * 68 - Math.round(scrollShown); }
    private int settingX(int i, int n) { return mainX() + 10 + (n > 6 && !painting() ? (i % 2) * (colW() + 4) : 0); }
    private int settingY(int i, int n) { return top() + 72 + (n > 6 && !painting() ? i / 2 : i) * 20; }
    private int navY(int i) { return top() + 46 + i * 20; }
    private int footY(int i) { return top() + h() - 64 + i * 20; }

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
        hud("Waypointy", "HUD", Items.LODESTONE, c.waypoints, null);
        hud("Combo", "PvP", Items.DIAMOND_SWORD, c.combo, null);
        mods.add(new Mod("Profile", "HUD", Items.BOOKSHELF, () -> true, () -> PendziClient.switchProfile(minecraft, (c.profile + 1) % 3), null));
        mods.add(new Mod("Freelook", "Widok", Items.ENDER_EYE, () -> c.freelook, () -> c.freelook = !c.freelook, null));
        mods.add(new Mod("Zmiana czasu", "Widok", Items.SUNFLOWER, () -> c.customTime, () -> c.customTime = !c.customTime, null));
        mods.add(new Mod("Ukryj ogień", "PvP", Items.BLAZE_POWDER, () -> c.noFire, () -> c.noFire = !c.noFire, null));
        mods.add(new Mod("Bez trzęsienia", "PvP", Items.SHIELD, () -> c.noHurtCam, () -> c.noHurtCam = !c.noHurtCam, null));
        mods.add(new Mod("Fioletowy obrys", "Widok", Items.PURPLE_STAINED_GLASS, () -> c.violetOutline, () -> c.violetOutline = !c.violetOutline, null));
        mods.add(new Mod("Ukryj tablicę", "Widok", Items.PAPER, () -> c.hideScoreboard, () -> c.hideScoreboard = !c.hideScoreboard, null));
        mods.add(new Mod("Ukryj bossbar", "Widok", Items.DRAGON_HEAD, () -> c.hideBossBar, () -> c.hideBossBar = !c.hideBossBar, null));
        mods.add(new Mod("Niskie HP", "PvP", Items.RED_DYE, () -> c.hpWarning, () -> c.hpWarning = !c.hpWarning, null));
        mods.add(new Mod("Podgląd shulkera", "HUD", Items.SHULKER_BOX, () -> c.shulkerPreview, () -> c.shulkerPreview = !c.shulkerPreview, null));
        mods.add(new Mod("Licznik TNT", "PvP", Items.TNT, () -> c.tntTimer, () -> c.tntTimer = !c.tntTimer, null));
        mods.add(new Mod("Kopiowanie czatu", "HUD", Items.WRITABLE_BOOK, () -> c.chatCopy, () -> c.chatCopy = !c.chatCopy, null));
        mods.add(new Mod("Filtr powtórek", "HUD", Items.HOPPER, () -> c.chatFilter, () -> c.chatFilter = !c.chatFilter, null));
        mods.add(new Mod("Zrzuty ekranu", "HUD", Items.ITEM_FRAME, () -> c.shotPreview, () -> c.shotPreview = !c.shotPreview, null));
        mods.add(new Mod("Komunikaty", "PvP", Items.PAPER, () -> c.popups, () -> c.popups = !c.popups, null));
        mods.add(new Mod("Nasze menu", "Widok", Items.ITEM_FRAME, () -> c.customMenu, () -> c.customMenu = !c.customMenu, null));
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

    private void cape(String name, String id, Item icon) {
        Config c = PendziClient.config;
        mods.add(new Mod(name, "Kosmetyki", icon, () -> c.cape.equals(id), () -> c.cape = c.cape.equals(id) ? "" : id, null));
    }

    private void toggleFullbright() {
        Config c = PendziClient.config;
        c.fullbright = !c.fullbright;
        if (c.fullbright) {
            double now = minecraft.options.gamma().get();
            if (now <= 1.0) c.oldGamma = now;
        } else PendziClient.setGamma(minecraft, c.oldGamma);
    }

    private void resetOne(Config.El element) {
        Config old = PendziClient.config;
        List<Hud.Part> mine = Hud.parts();
        PendziClient.config = new Config();
        List<Hud.Part> fresh = Hud.parts();
        PendziClient.config = old;
        for (int i = 0; i < mine.size(); i++)
            if (mine.get(i).el() == element) {
                element.x = fresh.get(i).el().x;
                element.y = fresh.get(i).el().y;
                element.scale = 1f;
            }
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
            Map.entry("Nasze menu", "Własny ekran główny i menu pod Esc."),
            Map.entry("Waypointy", "B zapisuje punkt. Strzałka i odległość na ekranie."),
            Map.entry("Combo", "Trafienia z rzędu, zeruje się po oberwaniu."),
            Map.entry("Profile", "Trzy układy HUD. Klawisz O przełącza."),
            Map.entry("Freelook", "Trzymaj lewy Alt, by się rozejrzeć. Sprawdź regulamin serwera."),
            Map.entry("Zmiana czasu", "Stała pora dnia tylko u Ciebie."),
            Map.entry("Ukryj ogień", "Płomienie nie zasłaniają ekranu."),
            Map.entry("Bez trzęsienia", "Kamera nie trzęsie się po obrażeniach."),
            Map.entry("Fioletowy obrys", "Fioletowa ramka wskazywanego bloku."),
            Map.entry("Ukryj tablicę", "Chowa tablicę wyników z boku."),
            Map.entry("Ukryj bossbar", "Chowa pasek bossa."),
            Map.entry("Niskie HP", "Czerwone krawędzie, gdy masz mało życia."),
            Map.entry("Podgląd shulkera", net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("shulkerboxtooltip")
                    ? "Wyłączony, bo działa mod Shulker Box Tooltip." : "Zawartość shulkera po najechaniu w ekwipunku."),
            Map.entry("Licznik TNT", "Czas do wybuchu nad odpalonym TNT."),
            Map.entry("Kopiowanie czatu", "Przycisk [kopiuj] przy komunikatach. J kopiuje ostatnią wiadomość."),
            Map.entry("Filtr powtórek", "Ukrywa identyczne wiadomości przez 5 sekund."),
            Map.entry("Peleryna Arcane", "Widoczna tylko u Ciebie. Zobaczysz ją pod F5."),
            Map.entry("Peleryna Angel", "Widoczna tylko u Ciebie. Zobaczysz ją pod F5."),
            Map.entry("Peleryna Pendzi", "Fioletowa peleryna z literą P."),
            Map.entry("Peleryna Noc", "Gwiaździste niebo na plecach."),
            Map.entry("Aureola", "Pierścień z cząsteczek nad głową. Widać pod F5."),
            Map.entry("Skrzydła", "Machające skrzydła z cząsteczek. Widać pod F5."),
            Map.entry("Aura", "Cząsteczka krążąca wokół postaci. Widać pod F5."),
            Map.entry("Zrzuty ekranu", "Po F2 miniatura w rogu. N kopiuje, M pokazuje w folderze."),
            Map.entry("Komunikaty", "Napis, gdy pójdzie totem albo kończą się strzały."),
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
            list.add(new Setting("Kafelki w rzędzie", "" + cols(), () -> c.columns = cols() >= 5 ? 3 : cols() + 1));
            list.add(new Setting("Animacje", yes(c.animations), () -> c.animations = !c.animations));
            list.add(new Setting("Krycie tła HUD", c.hudOpacity + "%", () -> c.hudOpacity = c.hudOpacity >= 100 ? 20 : c.hudOpacity + 20));
            list.add(new Setting("Dźwięki menu", yes(c.menuSounds), () -> c.menuSounds = !c.menuSounds));
            list.add(new Setting("Przyciemnienie", yes(c.menuDim), () -> c.menuDim = !c.menuDim));
            list.add(new Setting("Eksport", "do schowka", () -> minecraft.keyboardHandler.setClipboard(c.export())));
            list.add(new Setting("Import", "ze schowka", () -> {
                Config loaded = Config.parse(minecraft.keyboardHandler.getClipboard(), c);
                if (loaded != null) {
                    PendziClient.config = loaded;
                    loaded.save();
                    rebuildWidgets();
                }
            }));
            list.add(new Setting("Tło HUD", yes(c.background), () -> c.background = !c.background));
            list.add(new Setting("Przyciąganie", yes(c.snap), () -> c.snap = !c.snap));
            list.add(new Setting("Układ HUD", "resetuj", this::resetLayout));
            list.add(new Setting("Wszystkie mody", "wyłącz", () -> mods.forEach(m -> {
                if (!m.name().equals("Nasze menu") && !m.name().equals("Profile") && m.on().getAsBoolean()) m.toggle().run();
            })));
            return list;
        }
        Config.El e = element(open);
        if (e != null) {
            list.add(new Setting("Rozmiar", Math.round(e.scale * 100) + "%",
                    () -> e.scale = e.scale >= 1.95f ? 0.5f : e.scale + 0.25f));
            list.add(new Setting("Tło", yes(e.bg), () -> e.bg = !e.bg));
            list.add(new Setting("Kolor tekstu", Hud.TEXT_NAMES[Math.max(0, e.color) % 7], () -> e.color = (Math.max(0, e.color) + 1) % 7));
            list.add(new Setting("Kolor podpisu", e.labelColor < 0 ? "fiolet" : Hud.TEXT_NAMES[e.labelColor % 7],
                    () -> e.labelColor = e.labelColor >= 6 ? -1 : e.labelColor + 1));
            list.add(new Setting("Kolor tła", Hud.BACK_NAMES[e.back % 5], () -> e.back = (e.back + 1) % 5));
            list.add(new Setting("Cień", yes(e.shadow), () -> e.shadow = !e.shadow));
            list.add(new Setting("Ramka", yes(e.frame), () -> e.frame = !e.frame));
            list.add(new Setting("Pozycja", "resetuj", () -> resetOne(e)));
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
                    list.add(new Setting("Grubość", "" + c.thickness, () -> c.thickness = c.thickness % 3 + 1));
                    list.add(new Setting("Kontur", yes(c.outline), () -> c.outline = !c.outline));
                    list.add(new Setting("Kropka", yes(c.centerDot), () -> c.centerDot = !c.centerDot));
                }
                list.add(new Setting("Na graczu", yes(c.targetPlayer), () -> c.targetPlayer = !c.targetPlayer));
                list.add(new Setting("Kolor gracza", Crosshair.NAMES[c.playerColor % 6], () -> c.playerColor = (c.playerColor + 1) % 6));
                list.add(new Setting("Na mobie", yes(c.targetMob), () -> c.targetMob = !c.targetMob));
                list.add(new Setting("Kolor moba", Crosshair.NAMES[c.mobColor % 6], () -> c.mobColor = (c.mobColor + 1) % 6));
            }
            case "FPS", "Ping", "CPS", "Prędkość", "Kierunek", "Serwer", "Głód", "Zasięg", "Pamięć RAM", "Czas gry" ->
                    list.add(new Setting("Podpis", yes(e.label), () -> e.label = !e.label));
            case "Zegar" -> list.add(new Setting("Sekundy", yes(c.seconds), () -> c.seconds = !c.seconds));
            case "Koordynaty" -> list.add(new Setting("Kierunek", yes(c.showDirection), () -> c.showDirection = !c.showDirection));
            case "Śmierć" -> list.add(new Setting("Odległość", yes(c.deathDistance), () -> c.deathDistance = !c.deathDistance));
            case "Klawisze" -> {
                list.add(new Setting("Mysz", yes(c.mouseKeys), () -> c.mouseKeys = !c.mouseKeys));
                list.add(new Setting("Spacja", yes(c.spaceKey), () -> c.spaceKey = !c.spaceKey));
            }
            case "Waypointy" -> {
                list.add(new Setting("Ostatni punkt", "usuń", () -> {
                    if (!c.points.isEmpty()) c.points.removeLast();
                }));
                list.add(new Setting("Wszystkie", "usuń", c.points::clear));
            }
            case "Profile" -> list.add(new Setting("Profil", "" + (c.profile + 1),
                    () -> PendziClient.switchProfile(minecraft, (c.profile + 1) % 3)));
            case "Zmiana czasu" -> list.add(new Setting("Pora",
                    c.time == 1000 ? "rano" : c.time == 6000 ? "południe" : c.time == 12500 ? "zachód" : "noc",
                    () -> c.time = c.time == 1000 ? 6000 : c.time == 6000 ? 12500 : c.time == 12500 ? 18000 : 1000));
            case "Niskie HP" -> list.add(new Setting("Próg serc", "" + c.hpHearts, () -> c.hpHearts = c.hpHearts % 7 + 1));
            case "Aureola", "Skrzydła", "Aura" -> list.add(new Setting("Kolor",
                    Cosmetics.PARTICLE_NAMES[c.particleColor % 5], () -> c.particleColor = (c.particleColor + 1) % 5));
            case "Podgląd shulkera" -> list.add(new Setting("Miejsce", c.shulkerAtCursor ? "przy myszy" : "u góry",
                    () -> c.shulkerAtCursor = !c.shulkerAtCursor));
            case "Peleryna Pendzi", "Peleryna Noc", "Peleryna Arcane", "Peleryna Angel" -> {
                list.add(new Setting("Połysk", yes(c.capeShine), () -> c.capeShine = !c.capeShine));
                list.add(new Setting("Na elytrze", yes(c.capeElytra), () -> c.capeElytra = !c.capeElytra));
            }
            case "Zoom (C)" -> {
                list.add(new Setting("Płynny", yes(c.smoothZoom), () -> c.smoothZoom = !c.smoothZoom));
                list.add(new Setting("Siła", c.zoomPower + "x", () -> c.zoomPower = c.zoomPower >= 8 ? 2 : c.zoomPower + 1));
            }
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
                "Zasięg", "Info o itemie", "Logo", "Waypointy", "Combo"};
        for (int i = 0; i < names.length; i++)
            if (names[i].equals(modName)) return Hud.parts().get(i).el();
        return null;
    }

    private int colW() { return Math.min(128, (mainW() - 24) / 2); }
    private int gridX() { return left() + w() - 132; }
    private int gridY() { return top() + 72; }
    private boolean painting() { return "Celownik".equals(open) && PendziClient.config.crossStyle == 4; }

    private void paintAt(double mx, double my, int button) {
        if (!painting() || !in(mx, my, gridX(), gridY(), 120, 120)) return;
        Config c = PendziClient.config;
        char[] cells = c.paint.toCharArray();
        cells[(int) (my - gridY()) / 8 * 15 + (int) (mx - gridX()) / 8] = (char) ('0' + (button == 1 ? 0 : brush));
        c.paint = new String(cells);
    }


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

    private static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (h < 8 || w < 8) g.fill(x, y, x + w, y + h, color);
        else Ui.rounded(g, x, y, w, h, color);
    }

    private void button(GuiGraphics g, String label, int x, int y, int w, boolean active, boolean hover) {
        box(g, x, y, w, 16, active ? ON : hover ? HOVER : BUTTON);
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
            if (dragged != null) {
                g.fill(width / 2, 0, width / 2 + 1, height, 0x508B5CF6);
                g.fill(0, height / 2, width, height / 2 + 1, 0x508B5CF6);
            }
            g.drawCenteredString(font, "Przeciągaj elementy, scroll = rozmiar", width / 2, height / 2 - 20, WHITE);
            button(g, "Wróć do menu", width / 2 - 55, height / 2, 110, true, false);
            g.nextStratum();
            for (Hud.Part p : Hud.parts())
                if (p.el().on) sizes.put(p.name(), Hud.draw(g, p));
            return;
        }
        if (c.menuDim) g.fill(0, 0, width, height, 0x88000000);
        float intro = c.animations ? Math.min(1f, (time - opened) / 220f) : 1;
        float ease = 1 - (1 - intro) * (1 - intro) * (1 - intro);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f + (1 - ease) * 24);
        g.pose().scale(0.9f + 0.1f * ease, 0.9f + 0.1f * ease);
        g.pose().translate(-width / 2f, -height / 2f);
        drawMenu(g, mouseX, mouseY);
        g.pose().popMatrix();
    }

    private static final Identifier ICON = Identifier.fromNamespaceAndPath("pendzi", "icon.png");

    private void click() {
        if (PendziClient.config.menuSounds)
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }

    private void nav(GuiGraphics g, String label, int y, boolean active, int mouseX, int mouseY) {
        int x = left() + 6;
        boolean over = in(mouseX, mouseY, x, y, SIDE - 12, 18);
        if (active || over) box(g, x, y, SIDE - 12, 18, active ? 0xFF241A3D : HOVER);
        if (active) g.fill(x, y + 3, x + 2, y + 15, ON);
        g.drawString(font, label, x + 8, y + 5, active || over ? WHITE : GREY, false);
    }

    private void drawMenu(GuiGraphics g, int mouseX, int mouseY) {
        int x = left(), y = top();
        box(g, x - 1, y - 1, w() + 2, h() + 2, 0xFF26262E);
        box(g, x, y, w(), h(), BG);
        g.fill(x + 1, y + 3, x + SIDE, y + h() - 3, 0xFF100D19);
        g.fillGradient(x + SIDE + 1, y + 1, x + w() - 1, y + 40, 0x408B5CF6, 0x008B5CF6);
        g.fill(x + SIDE, y, x + SIDE + 1, y + h(), 0xFF22222A);

        g.pose().pushMatrix();
        g.pose().translate(x + 8, y + 8);
        g.pose().scale(24f / 128, 24f / 128);
        g.blit(RenderPipelines.GUI_TEXTURED, ICON, 0, 0, 0f, 0f, 128, 128, 128, 128);
        g.pose().popMatrix();
        g.drawString(font, "Pendzi", x + 37, y + 11, WHITE, false);
        g.drawString(font, "Client", x + 37, y + 21, ON, false);

        for (int i = 0; i < TABS.length; i++)
            nav(g, TABS[i], navY(i), i == tab && !"global".equals(open), mouseX, mouseY);
        nav(g, "Kosmetyki (H)", navY(TABS.length), false, mouseX, mouseY);
        nav(g, "Ustawienia", footY(0), "global".equals(open), mouseX, mouseY);
        if (minecraft.player != null) nav(g, "Edytuj HUD", footY(1), false, mouseX, mouseY);
        nav(g, "Wróć", footY(2), false, mouseX, mouseY);

        if (open != null) {
            drawDetails(g, mouseX, mouseY);
            return;
        }
        List<Mod> list = visible();
        g.drawString(font, TABS[tab], mainX() + 10, y + 13, WHITE, false);
        String count = list.stream().filter(m -> m.on().getAsBoolean()).count() + "/" + list.size() + " włączonych";
        g.drawString(font, count, x + w() - 10 - font.width(count), y + 13, GREY, false);
        g.fill(mainX() + 8, y + 27, x + w() - 8, y + 28, 0xFF22222A);

        g.enableScissor(mainX(), y + 32, x + w(), y + h() - 4);
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            boolean on = m.on().getAsBoolean();
            boolean over = in(mouseX, mouseY, cx, cy, cw, 64) && mouseY >= y + 32 && mouseY < y + h() - 4;
            float hover = animate("h" + m.name(), over), power = animate("o" + m.name(), on);
            box(g, cx, cy, cw, 64, mix(0xFF25252B, ON, hover));
            box(g, cx + 1, cy + 1, cw - 2, 62, mix(CARD, HOVER, hover * 0.5f));
            box(g, cx + cw / 2 - 12, cy + 5, 24, 22, mix(0xFF1F1F25, 0xFF2D2147, power));
            g.renderItem(new ItemStack(m.icon()), cx + cw / 2 - 8, cy + 8 - Math.round(hover * 2));
            if (PendziClient.config.favorites.contains(m.name())) g.drawString(font, "★", cx + 5, cy + 5, ON, false);
            // długie nazwy zmniejszamy zamiast ucinać
            float scale = Math.min(1f, (cw - 6f) / font.width(m.name()));
            g.pose().pushMatrix();
            g.pose().translate(cx + cw / 2f - font.width(m.name()) * scale / 2, cy + 33);
            g.pose().scale(scale, scale);
            g.drawString(font, m.name(), 0, 0, on ? WHITE : GREY, false);
            g.pose().popMatrix();
            box(g, cx + 4, cy + 46, cw - 8, 14, mix(BUTTON, ON, power));
            String state = on ? "Włączony" : "Wyłączony";
            g.drawString(font, state, cx + (cw - font.width(state)) / 2, cy + 49, mix(GREY, WHITE, power), false);
        }
        g.disableScissor();

        if (maxScroll() > 0) {
            int bx = x + w() - 6, by = y + 32, bh = h() - 36;
            boolean over = scrolling || in(mouseX, mouseY, bx - 3, by, 10, bh);
            g.fill(bx, by, bx + 4, by + bh, 0xFF1C1C21);
            int thumb = thumbHeight();
            int ty = by + Math.round((bh - thumb) * Math.clamp(scrollShown / maxScroll(), 0f, 1f));
            g.fill(bx, ty, bx + 4, ty + thumb, over ? 0xFFB794F6 : ON);
        }
    }

    private int maxScroll() {
        return Math.max(0, (visible().size() + cols() - 1) / cols() * 68 - (h() - 40));
    }

    private int thumbHeight() {
        int bar = h() - 36;
        return Math.max(20, bar * bar / (bar + maxScroll()));
    }

    /** Ustawia listę tak, żeby środek suwaka był pod kursorem. */
    private void dragScroll(double my) {
        int bar = h() - 36, thumb = thumbHeight();
        double part = (my - (top() + 32) - thumb / 2.0) / Math.max(1, bar - thumb);
        scroll = (int) Math.round(Math.clamp(part, 0, 1) * maxScroll());
        scrollShown = scroll;
    }

    private void drawDetails(GuiGraphics g, int mouseX, int mouseY) {
        Config c = PendziClient.config;
        int x = mainX() + 10, y = top();
        g.drawString(font, "global".equals(open) ? "Ustawienia" : open, x, y + 13, ON, false);
        int line = y + 32;
        var desc = Component.literal(DESC.getOrDefault(open, "Wygląd menu i HUD."));
        for (var text : font.split(desc, mainW() - 20)) {
            g.drawString(font, text, x, line, GREY, false);
            line += 9;
        }
        List<Setting> list = settings();
        int n = list.size();
        for (int i = 0; i < n; i++)
            button(g, list.get(i).label() + ": " + list.get(i).value(), settingX(i, n), settingY(i, n), colW(), false,
                    in(mouseX, mouseY, settingX(i, n), settingY(i, n), colW(), 16));
        button(g, "Gotowe", mainX() + mainW() / 2 - 40, y + h() - 22, 80, true, false);
        if (painting()) {
            for (int i = 0; i < 225; i++) {
                int px = gridX() + i % 15 * 8, py = gridY() + i / 15 * 8, p = c.paint.charAt(i) - '0';
                g.fill(px, py, px + 7, py + 7, p > 0 ? Crosshair.COLORS[(p - 1) % 6] : i == 112 ? 0xFF4A5066 : BUTTON);
            }
        } else drawPreview(g);
    }

    private int[] previewSize = {60, 12};

    /** Okienko po prawej: tak element będzie wyglądał w grze. */
    private void drawPreview(GuiGraphics g) {
        Config c = PendziClient.config;
        Config.El e = element(open);
        boolean crosshair = "Celownik".equals(open), cape = open.startsWith("Peleryna");
        boolean shulker = "Podgląd shulkera".equals(open), lowHp = "Niskie HP".equals(open);
        if (e == null && !crosshair && !cape && !shulker && !lowHp) return;
        int x = mainX() + 14 + colW() * 2 + 4, y = top() + 72;
        int w = left() + w() - 8 - x, h = h() - 72 - 28;
        if (w < 60) return;
        box(g, x, y, w, h, 0xFF26262E);
        box(g, x + 1, y + 1, w - 2, h - 2, 0xFF17171D);
        g.drawString(font, "Podgląd", x + 6, y + 5, GREY, false);
        int cx = x + w / 2, cy = y + h / 2 + 6;
        g.enableScissor(x + 1, y + 16, x + w - 1, y + h - 1);
        if (crosshair) {
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            g.pose().scale(2, 2);
            Crosshair.draw(g, 0, 0);
            g.pose().popMatrix();
        } else if (minecraft.player == null) {
            g.drawCenteredString(font, "Wejdź do świata", cx, cy, GREY);
        } else if (cape) {
            if (!c.cape.isEmpty()) {
                g.pose().pushMatrix();
                g.pose().translate(cx - 25, cy - 40);
                g.pose().scale(5, 5);
                g.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("pendzi", "textures/cape/" + c.cape + ".png"),
                        0, 0, 1f, 1f, 10, 16, 64, 32);
                g.pose().popMatrix();
            } else g.drawCenteredString(font, "Włącz pelerynę", cx, cy, GREY);
        } else if (lowHp) {
            for (int i = 0; i < 10; i++) {
                int color = (10 - i) * 22 << 24 | 0xFF2020;
                g.fill(x + 1 + i, y + 16 + i, x + w - 1 - i, y + 17 + i, color);
                g.fill(x + 1 + i, y + h - 2 - i, x + w - 1 - i, y + h - 1 - i, color);
                g.fill(x + 1 + i, y + 17 + i, x + 2 + i, y + h - 2 - i, color);
                g.fill(x + w - 2 - i, y + 17 + i, x + w - 1 - i, y + h - 2 - i, color);
            }
            g.drawCenteredString(font, "od " + c.hpHearts + " serc", cx, cy - 4, WHITE);
        } else if (shulker) {
            var items = List.of(new ItemStack(Items.DIAMOND, 64), new ItemStack(Items.GOLDEN_APPLE, 12),
                    new ItemStack(Items.ENDER_PEARL, 16), new ItemStack(Items.TOTEM_OF_UNDYING));
            ItemStack sample = new ItemStack(Items.SHULKER_BOX);
            sample.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
            g.pose().pushMatrix();
            float scale = Math.min(1f, (w - 8) / 172f);
            g.pose().translate(cx, cy);
            g.pose().scale(scale, scale);
            g.pose().translate(-g.guiWidth() / 2f, -41);
            boolean cursor = c.shulkerAtCursor;
            c.shulkerAtCursor = false;
            Extras.shulker(g, sample, 0, 0);
            c.shulkerAtCursor = cursor;
            g.pose().popMatrix();
        } else {
            // rysujemy prawdziwy element HUD w okienku, a potem przywracamy jego miejsce
            Hud.Part part = null;
            for (Hud.Part p : Hud.parts())
                if (p.el() == e) part = p;
            int oldX = e.x, oldY = e.y;
            float oldScale = e.scale;
            e.scale = Math.min(oldScale, Math.min((w - 14f) / Math.max(1, previewSize[0]),
                    (h - 30f) / Math.max(1, previewSize[1])));
            e.x = Math.round(cx - previewSize[0] * e.scale / 2);
            e.y = Math.round(cy - previewSize[1] * e.scale / 2);
            previewSize = Hud.draw(g, part);
            e.x = oldX;
            e.y = oldY;
            e.scale = oldScale;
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
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 6, navY(i), SIDE - 12, 18)) {
                tab = i;
                scroll = 0;
                scrollShown = 0;
                open = null;
                click();
                return true;
            }
        if (in(mx, my, x + 6, navY(TABS.length), SIDE - 12, 18)) {
            click();
            minecraft.setScreen(new WardrobeScreen(this, 0));
            return true;
        }
        if (in(mx, my, x + 6, footY(0), SIDE - 12, 18)) {
            open = "global";
            click();
            return true;
        }
        if (minecraft.player != null && in(mx, my, x + 6, footY(1), SIDE - 12, 18)) {
            editing = true;
            open = null;
            click();
            return true;
        }
        if (in(mx, my, x + 6, footY(2), SIDE - 12, 18)) {
            click();
            onClose();
            return true;
        }
        if (open != null) {
            List<Setting> list = settings();
            int n = list.size();
            for (int i = 0; i < n; i++)
                if (in(mx, my, settingX(i, n), settingY(i, n), colW(), 16)) {
                    list.get(i).next().run();
                    click();
                    return true;
                }
            if (in(mx, my, mainX() + mainW() / 2 - 40, y + h() - 22, 80, 16)) {
                open = null;
                click();
            }
            paintAt(mx, my, event.button());
            return true;
        }
        if (maxScroll() > 0 && in(mx, my, x + w() - 9, y + 32, 10, h() - 36)) {
            scrolling = true;
            dragScroll(my);
            return true;
        }
        if (my < y + 32 || my >= y + h() - 4) return true;
        List<Mod> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            if (!in(mx, my, cx, cy, cw, 64)) continue;
            if (event.button() == 1) {
                if (!c().favorites.remove(m.name())) c().favorites.add(m.name());
            } else if (in(mx, my, cx + 4, cy + 46, cw - 8, 14)) m.toggle().run();
            else open = m.name();
            click();
            return true;
        }
        return true;
    }

    private static Config c() { return PendziClient.config; }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (scrolling) {
            dragScroll(event.y());
            return true;
        }
        if (!editing) {
            paintAt(event.x(), event.y(), event.button());
            return true;
        }
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        int step = PendziClient.config.snap ? 5 : 1;
        dragged.x = Math.clamp((int) (event.x() - offX) / step * step, 0, width - 10);
        dragged.y = Math.clamp((int) (event.y() - offY) / step * step, 0, height - 10);
        if (PendziClient.config.snap)
            for (Hud.Part p : Hud.parts()) {
                int[] size = sizes.get(p.name());
                if (p.el() != dragged || size == null) continue;
                int halfW = Math.round(size[0] * dragged.scale / 2), halfH = Math.round(size[1] * dragged.scale / 2);
                if (Math.abs(dragged.x + halfW - width / 2) < 6) dragged.x = width / 2 - halfW;
                if (Math.abs(dragged.y + halfH - height / 2) < 6) dragged.y = height / 2 - halfH;
            }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        scrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (editing) {
            Config.El e = at(mx, my);
            if (e != null) e.scale = Math.clamp(e.scale + (float) sy * 0.1f, 0.5f, 2.5f);
        } else {
            int max = Math.max(0, (visible().size() + cols() - 1) / cols() * 68 - (h() - 40));
            scroll = Math.clamp(scroll - (int) (sy * 25), 0, max);
        }
        return true;
    }

    @Override
    public void removed() { PendziClient.config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
