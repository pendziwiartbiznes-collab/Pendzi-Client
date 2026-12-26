package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Własny ekran główny i menu pod Esc. */
public class MenuScreen extends Screen {
    /** Zwykłe menu Minecrafta otwarte celowo, którego nie podmieniamy. */
    static Screen vanilla;

    private static class Btn {
        String label;
        Item icon;
        int x, y, w, h;
        Runnable action;
        BooleanSupplier on;
        float hover;
    }

    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("pendzi", "textures/watermark.png");
    private static final long START = System.currentTimeMillis();
    private final boolean pause;
    private final List<Btn> buttons = new ArrayList<>();

    public MenuScreen(boolean pause) {
        super(Component.literal("Pendzi Client"));
        this.pause = pause;
    }

    private Btn add(String label, Item icon, int x, int y, int w, int h, Runnable action) {
        Btn b = new Btn();
        b.label = label;
        b.icon = icon;
        b.x = x;
        b.y = y;
        b.w = w;
        b.h = h;
        b.action = action;
        buttons.add(b);
        return b;
    }

    private void toggle(String label, int i, BooleanSupplier on, Runnable action) {
        add(label, null, width - 130, 84 + i * 21, 118, 18, () -> {
            action.run();
            PendziClient.config.save();
        }).on = on;
    }

    private void openVanilla() {
        vanilla = pause ? new PauseScreen(true) : new TitleScreen();
        minecraft.setScreen(vanilla);
    }

    @Override
    protected void init() {
        buttons.clear();
        int cx = width / 2;
        Runnable mods = () -> minecraft.setScreen(new EditorScreen(this));
        Runnable skin = () -> minecraft.setScreen(new WardrobeScreen(this, 5));
        Runnable capes = () -> minecraft.setScreen(new WardrobeScreen(this, 0));
        Runnable options = () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
        if (!pause) {
            int y = Math.max(80, height / 2 - 40);
            add("Jeden gracz", Items.GRASS_BLOCK, cx - 154, y, 150, 72,
                    () -> minecraft.setScreen(new SelectWorldScreen(this)));
            add("Multiplayer", Items.ENDER_EYE, cx + 4, y, 150, 72,
                    () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
            String[] names = {"Mody", "Skin", "Szafa", "Opcje", "Zwykłe", "Wyjdź"};
            Item[] icons = {Items.AMETHYST_SHARD, Items.ARMOR_STAND, Items.ELYTRA, Items.COMPARATOR, Items.BOOK, Items.OAK_DOOR};
            Runnable[] actions = {mods, skin, capes, options, this::openVanilla, () -> minecraft.stop()};
            for (int i = 0; i < 6; i++)
                add(names[i], icons[i], cx - 154 + i * 52, y + 82, 50, 38, actions[i]);
        } else {
            int y = Math.max(62, height / 2 - 74);
            add("Wróć do gry", Items.ENDER_PEARL, cx - 75, y, 150, 30, () -> minecraft.setScreen(null));
            add("Mody Pendzi", Items.AMETHYST_SHARD, cx - 75, y + 34, 150, 22, mods);
            add("Skin", Items.ARMOR_STAND, cx - 75, y + 60, 62, 22, skin);
            add("Kosmetyki", Items.ELYTRA, cx - 11, y + 60, 86, 22, capes);
            add("Opcje", Items.COMPARATOR, cx - 75, y + 86, 150, 22, options);
            add("Zwykłe menu", Items.BOOK, cx - 75, y + 112, 150, 22, this::openVanilla);
            add(minecraft.isLocalServer() ? "Zapisz i wyjdź" : "Rozłącz", Items.OAK_DOOR, cx - 75, y + 138, 150, 22,
                    () -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE));
            if (width >= 440) {
                Config c = PendziClient.config;
                toggle("Fullbright", 0, () -> c.fullbright, () -> {
                    c.fullbright = !c.fullbright;
                    if (c.fullbright) {
                        double now = minecraft.options.gamma().get();
                        if (now <= 1.0) c.oldGamma = now;
                    } else PendziClient.setGamma(minecraft, c.oldGamma);
                });
                toggle("Auto sprint", 1, () -> c.sprint, () -> {
                    c.sprint = !c.sprint;
                    if (!c.sprint) minecraft.options.keySprint.setDown(false);
                });
                toggle("Celownik", 2, () -> c.crosshair, () -> c.crosshair = !c.crosshair);
                toggle("Bez deszczu", 3, () -> c.noRain, () -> c.noRain = !c.noRain);
                toggle("Stały czas", 4, () -> c.customTime, () -> c.customTime = !c.customTime);
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (pause) {
            g.fill(0, 0, width, height, 0xB0050508);
            return;
        }
        g.fillGradient(0, 0, width, height, 0xFF07070A, 0xFF1A0F2E);
        // powoli unoszące się fioletowe piksele
        long t = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            int x = (int) ((i * 131L + (long) (Math.sin(t / 1400.0 + i) * 14) + width) % width);
            int y = height - (int) ((t / (30 + i % 7 * 9) + i * 47L) % height);
            int size = 1 + i % 3;
            g.fill(x, y, x + size, y + size, (40 + i % 5 * 30) << 24 | 0xA855F7);
        }
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h) {
        Ui.panel(g, x, y, w, h, 0xE614111D);
        g.fill(x + 8, y, x + w - 8, y + 1, Ui.VIOLET);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        LocalDateTime now = LocalDateTime.now();
        String clock = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        String date = now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        g.drawString(font, "Cześć, " + minecraft.getUser().getName(), 10, 8, 0xFFFFFFFF, false);
        g.drawString(font, date, 10, 19, 0xFF8A8A96, false);
        g.drawString(font, clock, width - 10 - font.width(clock), 8, 0xFFB794F6, false);

        g.pose().pushMatrix();
        float scale = pause ? 0.28f : 0.4f;
        g.pose().translate(width / 2f - 192 * scale, pause ? 8 : 12);
        g.pose().scale(scale, scale);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 384, 147, 384, 147);
        g.pose().popMatrix();

        if (pause && width >= 440 && minecraft.player != null) {
            panel(g, 12, 68, 118, 108);
            long s = (System.currentTimeMillis() - START) / 1000;
            var info = minecraft.getConnection() == null ? null
                    : minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
            String[] lines = {"Sesja", "Czas: " + s / 3600 + "h " + s / 60 % 60 + "m", "FPS: " + minecraft.getFps(),
                    "Ping: " + (info == null ? 0 : info.getLatency()) + " ms",
                    "X: " + minecraft.player.getBlockX(), "Y: " + minecraft.player.getBlockY(),
                    "Z: " + minecraft.player.getBlockZ()};
            for (int i = 0; i < lines.length; i++)
                g.drawString(font, lines[i], 20, 76 + i * 14, i == 0 ? 0xFFB794F6 : 0xFFE4E4EA, false);
            panel(g, width - 136, 68, 130, 126);
            g.drawString(font, "Szybkie mody", width - 128, 72, 0xFFB794F6, false);
        }
        if (!pause)
            g.drawCenteredString(font, "Right Shift w grze otwiera mody", width / 2, height - 12, 0xFF6B6B75);

        g.drawString(font, "Pendzi Client 5.0", 8, height - 12, 0xFFB794F6, false);

        // Twoja postać ze skinem i kosmetykami obok kafli
        if (!pause && width >= 420) {
            Identifier skin = PendziClient.config.skin.isEmpty() ? null : Cosmetics.skinTexture(PendziClient.config.skin);
            if (skin == null) skin = Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");
            float size = Math.min(3f, (width - 320) / 56f);
            boolean turned = System.currentTimeMillis() / 4000 % 2 == 1;
            Cosmetics3D.preview(g, skin, PendziClient.config.skinSlim && !PendziClient.config.skin.isEmpty(),
                    width - (width - 320) / 4 - 2, height / 2 - 30, size, turned);
        }

        for (Btn b : buttons) {
            boolean over = mouseX >= b.x && mouseX < b.x + b.w && mouseY >= b.y && mouseY < b.y + b.h;
            b.hover += ((over ? 1 : 0) - b.hover) * 0.2f;
            int y = b.y - Math.round(b.hover * 2);
            boolean active = b.on != null && b.on.getAsBoolean();
            Ui.panel(g, b.x, y, b.w, b.h, over ? 0xF02A2340 : 0xE617131F);
            g.fill(b.x + 3, y + b.h - 2, b.x + 3 + (active ? b.w - 6 : Math.round((b.w - 6) * b.hover)), y + b.h, 0xFF8B5CF6);
            if (b.on != null) {
                g.drawString(font, b.label, b.x + 6, y + 5, 0xFFFFFFFF, false);
                g.fill(b.x + b.w - 14, y + 5, b.x + b.w - 6, y + 13, active ? 0xFF8B5CF6 : 0xFF45454F);
            } else if (b.h >= 60) {
                g.pose().pushMatrix();
                g.pose().translate(b.x + b.w / 2f - 20, y + 8);
                g.pose().scale(2.5f, 2.5f);
                g.renderItem(new ItemStack(b.icon), 0, 0);
                g.pose().popMatrix();
                g.drawCenteredString(font, b.label, b.x + b.w / 2, y + 55, 0xFFFFFFFF);
            } else if (b.h >= 36) {
                g.renderItem(new ItemStack(b.icon), b.x + b.w / 2 - 8, y + 5);
                g.drawCenteredString(font, b.label, b.x + b.w / 2, y + 25, 0xFFFFFFFF);
            } else {
                g.renderItem(new ItemStack(b.icon), b.x + 8, y + (b.h - 16) / 2);
                g.drawString(font, b.label, b.x + 32, y + (b.h - 8) / 2, 0xFFFFFFFF, false);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Btn b : buttons)
            if (event.button() == 0 && event.x() >= b.x && event.x() < b.x + b.w
                    && event.y() >= b.y && event.y() < b.y + b.h) {
                b.action.run();
                return true;
            }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return pause; }

    @Override
    public boolean isPauseScreen() { return pause; }
}
