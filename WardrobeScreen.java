package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Szafa Pendzi: peleryny, skrzydła, dodatki, pety i skin z podglądem. */
class WardrobeScreen extends Screen {
    static final String[] TABS = {"Peleryny", "Skrzydła", "Głowa", "Ciało", "Pety", "Skin"};
    private static final String[][] CAPES = {
            {"gwiazdy", "Gwiazdy"}, {"zachod", "Zachód"}, {"torii", "Torii"}, {"sakura", "Sakura"},
            {"pendzi", "Pendzi"}, {"noc", "Noc"}, {"arcane", "Arcane"}, {"angel", "Angel"}};
    private record Entry(String id, String name, boolean on) {}

    private final Screen parent;
    private int tab, page;
    private boolean back = true;
    private float yaw = 205;
    private boolean turning;
    private String message = "Przeciągnij PNG 64x64 albo kliknij Wgraj";

    WardrobeScreen(Screen parent, int tab) {
        super(Component.literal("Kosmetyki"));
        this.parent = parent;
        this.tab = tab;
    }

    private int w() { return Math.min(460, width - 12); }
    private int h() { return Math.min(260, height - 12); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int listW() { return w() - 140; }
    private int cols() { return Math.max(3, listW() / 78); }
    private int rows() { return Math.max(1, (h() - 92) / 68); }
    private int cardW() { return (listW() - 8 - (cols() - 1) * 4) / cols(); }

    private List<Entry> entries() {
        Config c = PendziClient.config;
        List<Entry> list = new ArrayList<>();
        if (tab == 0)
            for (String[] cape : CAPES) list.add(new Entry(cape[0], cape[1], cape[0].equals(c.cape)));
        else if (tab == 4)
            for (Models.Item pet : Models.PETS.values()) list.add(new Entry(pet.id(), pet.name(), pet.id().equals(c.pet)));
        else if (tab == 5) {
            try {
                Files.createDirectories(SkinScreen.DIR);
                try (var files = Files.list(SkinScreen.DIR)) {
                    files.map(p -> p.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".png")).sorted()
                            .forEach(n -> list.add(new Entry(n, n.substring(0, n.length() - 4), n.equals(c.skin))));
                }
            } catch (Exception e) {
                message = "Nie mogę odczytać folderu ze skinami";
            }
        } else
            for (Models.Item item : Models.ITEMS.values()) {
                boolean fits = tab == 1 ? item.slot().equals("wings") : tab == 2 ? item.slot().equals("head") || item.slot().equals("face")
                        : !item.slot().equals("wings") && !item.slot().equals("head") && !item.slot().equals("face");
                if (fits) list.add(new Entry(item.id(), item.name(), item.id().equals(c.worn.get(item.slot()))));
            }
        return list;
    }

    private void pick(Entry e) {
        Config c = PendziClient.config;
        if (tab == 0) c.cape = e.on() ? "" : e.id();
        else if (tab == 4) c.pet = e.on() ? "" : e.id();
        else if (tab == 5) c.skin = e.on() ? "" : e.id();
        else {
            Models.Item item = Models.ITEMS.get(e.id());
            if (e.on()) c.worn.remove(item.slot());
            else c.worn.put(item.slot(), item.id());
            look(item.slot().equals("wings") || item.slot().equals("back"));
        }
        c.save();
    }

    private void look(boolean fromBack) {
        back = fromBack;
        yaw = back ? 205 : 25;
    }

    private void clear() {
        Config c = PendziClient.config;
        c.cape = "";
        c.pet = "";
        c.worn.clear();
        c.save();
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        for (Path path : paths) {
            try {
                var image = ImageIO.read(path.toFile());
                if (image == null || image.getWidth() != 64 || image.getHeight() != 64) {
                    message = "Skin musi być plikiem PNG 64x64";
                    continue;
                }
                String name = path.getFileName().toString();
                Files.createDirectories(SkinScreen.DIR);
                Files.copy(path, SkinScreen.DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                Cosmetics.forgetSkin(name);
                PendziClient.config.skin = name;
                PendziClient.config.save();
                message = "Założono: " + name;
                tab = 5;
            } catch (Exception e) {
                message = "Nie udało się wczytać pliku";
            }
        }
    }

    private Identifier skinNow() {
        Config c = PendziClient.config;
        if (!c.skin.isEmpty()) {
            Identifier own = Cosmetics.skinTexture(c.skin);
            if (own != null) return own;
        }
        if (minecraft.player != null) return minecraft.player.getSkin().body().texturePath();
        return Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");
    }

    private void button(GuiGraphics g, String label, int x, int y, int w, boolean active, int mx, int my) {
        Ui.rounded(g, x, y, w, 18, active ? Ui.VIOLET : Ui.in(mx, my, x, y, w, 18) ? Ui.HOVER : Ui.CARD);
        g.drawCenteredString(font, label, x + w / 2, y + 5, Ui.WHITE);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xE607050E, 0xF21C0F38);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Config c = PendziClient.config;
        int x = left(), y = top();
        Ui.panel(g, x, y, w(), h(), Ui.BG);
        int tabW = (w() - 16) / TABS.length;
        for (int i = 0; i < TABS.length; i++)
            button(g, TABS[i], x + 8 + i * tabW, y + 8, tabW - 4, i == tab, mouseX, mouseY);

        List<Entry> list = entries();
        int per = cols() * rows(), pages = Math.max(1, (list.size() + per - 1) / per);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < per && page * per + i < list.size(); i++) {
            Entry e = list.get(page * per + i);
            int cx = x + 8 + i % cols() * (cardW() + 4), cy = y + 34 + i / cols() * 68;
            boolean over = Ui.in(mouseX, mouseY, cx, cy, cardW(), 64);
            Ui.rounded(g, cx, cy, cardW(), 64, e.on() ? Ui.VIOLET : over ? Ui.HOVER : Ui.LINE);
            Ui.rounded(g, cx + 1, cy + 1, cardW() - 2, 62, over ? Ui.CARD : Ui.PANEL);
            int mid = cx + cardW() / 2;
            if (tab == 0) {
                Identifier cape = Cosmetics.capeTexture(e.id());
                if (cape != null) {
                    g.pose().pushMatrix();
                    g.pose().translate(mid - 15, cy + 4);
                    g.pose().scale(3, 3);
                    g.blit(RenderPipelines.GUI_TEXTURED, cape, 0, 0, 1f, 1f, 10, 16, 64, 32);
                    g.pose().popMatrix();
                }
            } else if (tab == 5) {
                Identifier skin = Cosmetics.skinTexture(e.id());
                if (skin != null) {
                    g.pose().pushMatrix();
                    g.pose().translate(mid - 20, cy + 8);
                    g.pose().scale(5, 5);
                    g.blit(RenderPipelines.GUI_TEXTURED, skin, 0, 0, 8f, 8f, 8, 8, 64, 64);
                    g.pose().popMatrix();
                }
            } else {
                Models.Item item = tab == 4 ? Models.PETS.get(e.id()) : Models.ITEMS.get(e.id());
                Cosmetics3D.icon(g, item, mid, cy + 26, 40);
            }
            float scale = Math.min(1f, (cardW() - 6f) / Math.max(1, font.width(e.name())));
            g.pose().pushMatrix();
            g.pose().translate(mid - font.width(e.name()) * scale / 2, cy + 52);
            g.pose().scale(scale, scale);
            g.drawString(font, e.name(), 0, 0, e.on() ? Ui.LILAC : Ui.WHITE, false);
            g.pose().popMatrix();
        }

        int by = y + h() - 26;
        if (tab == 5) {
            g.drawString(font, font.plainSubstrByWidth(message, listW() - 8), x + 8, by - 14, Ui.GREY, false);
            button(g, "+ Wgraj z pliku", x + 8, by, 100, true, mouseX, mouseY);
            button(g, c.skinSlim ? "Ręce cienkie" : "Ręce zwykłe", x + 112, by, 80, false, mouseX, mouseY);
        } else {
            button(g, "Zdejmij wszystko", x + 8, by, 110, false, mouseX, mouseY);
            if (tab == 1) button(g, "Machanie: " + (c.wingFlap ? "tak" : "nie"), x + 122, by, 100, c.wingFlap, mouseX, mouseY);
            if (tab == 0) button(g, "Animacja: " + (c.capeShine ? "tak" : "nie"), x + 122, by, 100, c.capeShine, mouseX, mouseY);
        }
        if (pages > 1) button(g, (page + 1) + "/" + pages + " >", x + listW() - 50, by, 46, false, mouseX, mouseY);

        int px = x + listW() + 4;
        Ui.panel(g, px, y + 34, 128, h() - 68, Ui.PANEL);
        float scale = Math.min(4.4f, (h() - 84) / 34f);
        g.enableScissor(px, y + 34, px + 128, y + h() - 34);
        Cosmetics3D.preview(g, skinNow(), c.skinSlim && !c.skin.isEmpty(), px + 64, y + 34 + Math.round((h() - 68 - 32 * scale) / 2), scale, yaw);
        g.disableScissor();
        Models.Item pet = Models.PETS.get(c.pet);
        if (pet != null) Cosmetics3D.icon(g, pet, px + 106, y + h() - 52, 26);
        button(g, back ? "Widok: tył" : "Widok: przód", px, by, 62, false, mouseX, mouseY);
        button(g, "Wróć", px + 66, by, 62, false, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        Config c = PendziClient.config;
        int x = left(), y = top(), by = y + h() - 26, px = x + listW() + 4;
        int tabW = (w() - 16) / TABS.length;
        for (int i = 0; i < TABS.length; i++)
            if (Ui.in(mx, my, x + 8 + i * tabW, y + 8, tabW - 4, 18)) {
                tab = i;
                page = 0;
                if (i == 0 || i == 1) look(true);
                if (i == 2 || i == 5) look(false);
                return true;
            }
        // złapanie postaci myszką
        turning = event.button() == 0 && Ui.in(mx, my, px, y + 34, 128, h() - 68);
        if (turning) return true;
        List<Entry> list = entries();
        int per = cols() * rows();
        for (int i = 0; i < per && page * per + i < list.size(); i++)
            if (Ui.in(mx, my, x + 8 + i % cols() * (cardW() + 4), y + 34 + i / cols() * 68, cardW(), 64)) {
                pick(list.get(page * per + i));
                return true;
            }
        if (tab == 5) {
            if (Ui.in(mx, my, x + 8, by, 100, 18)) {
                String file = TinyFileDialogs.tinyfd_openFileDialog("Wybierz skin PNG 64x64", "", null, null, false);
                if (file != null) onFilesDrop(List.of(Path.of(file)));
            }
            if (Ui.in(mx, my, x + 112, by, 80, 18)) c.skinSlim = !c.skinSlim;
        } else {
            if (Ui.in(mx, my, x + 8, by, 110, 18)) clear();
            if (tab == 1 && Ui.in(mx, my, x + 122, by, 100, 18)) c.wingFlap = !c.wingFlap;
            if (tab == 0 && Ui.in(mx, my, x + 122, by, 100, 18)) c.capeShine = !c.capeShine;
        }
        if (list.size() > per && Ui.in(mx, my, x + listW() - 50, by, 46, 18)) page = (page + 1) % ((list.size() + per - 1) / per);
        if (Ui.in(mx, my, px, by, 62, 18)) look(!back);
        if (Ui.in(mx, my, px + 66, by, 62, 18)) onClose();
        c.save();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!turning) return super.mouseDragged(event, dragX, dragY);
        yaw = (yaw + (float) dragX * 2) % 360;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int per = cols() * rows(), pages = Math.max(1, (entries().size() + per - 1) / per);
        page = Math.floorMod(page - (int) Math.signum(vertical), pages);
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
