package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Skin z pliku PNG, widoczny tylko u Ciebie. */
public class SkinScreen extends Screen {
    static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("pendzi-skins");
    private final Screen parent;
    private final List<String> files = new ArrayList<>();
    private int perPage() { return Math.clamp((height - 150) / 21, 1, 6); }
    private String message = "Kliknij Wgraj z pliku (PNG 64x64)";
    private int page;

    public SkinScreen(Screen parent) {
        super(Component.literal("Skin"));
        this.parent = parent;
    }

    @Override
    protected void init() { refresh(); }

    private void refresh() {
        files.clear();
        try {
            Files.createDirectories(DIR);
            try (var stream = Files.list(DIR)) {
                stream.map(p -> p.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".png"))
                        .sorted().forEach(files::add);
            }
        } catch (Exception e) {
            message = "Nie mogę odczytać folderu ze skinami";
        }
        page = Math.min(page, Math.max(0, files.size() - 1) / perPage());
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
                Files.createDirectories(DIR);
                Files.copy(path, DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                Cosmetics.forgetSkin(name);
                use(name);
            } catch (Exception e) {
                message = "Nie udało się wczytać pliku";
            }
        }
        refresh();
    }

    private void pickFile() {
        String chosen = TinyFileDialogs.tinyfd_openFileDialog("Wybierz skin PNG 64x64", "", null, null, false);
        if (chosen != null) onFilesDrop(List.of(Path.of(chosen)));
    }

    private void use(String name) {
        PendziClient.config.skin = name;
        PendziClient.config.save();
        message = name.isEmpty() ? "Przywrócono Twój zwykły skin" : "Założono: " + name;
    }

    private int left() { return width / 2 - 170; }

    private void button(GuiGraphics g, String label, int x, int y, int w, boolean active, int mouseX, int mouseY) {
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 18;
        g.fill(x, y, x + w, y + 18, active ? 0xFF8B5CF6 : over ? 0xFF2C2C36 : 0xFF1A1A20);
        g.drawString(font, font.plainSubstrByWidth(label, w - 8), x + 6, y + 5, 0xFFFFFFFF, false);
    }

    private void part(GuiGraphics g, Identifier texture, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, w, h, 64, 64);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xF208080A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Config c = PendziClient.config;
        int x = left();
        g.drawString(font, "Twój skin", x, 24, 0xFF8B5CF6, false);
        g.drawString(font, message, x, 38, 0xFFA0A0AA, false);
        for (int i = 0; i < perPage() && page * perPage() + i < files.size(); i++) {
            String name = files.get(page * perPage() + i);
            button(g, name, x, 54 + i * 21, 180, name.equals(c.skin), mouseX, mouseY);
        }
        if (files.size() > perPage()) button(g, "Następna strona", x, 54 + perPage() * 21, 180, false, mouseX, mouseY);
        button(g, "+ Wgraj z pliku", x, height - 68, 180, true, mouseX, mouseY);
        button(g, c.skinSlim ? "Ręce: cienkie" : "Ręce: zwykłe", x, height - 46, 88, false, mouseX, mouseY);
        button(g, "Zdejmij", x + 92, height - 46, 88, false, mouseX, mouseY);
        button(g, "Wróć", x, height - 24, 180, false, mouseX, mouseY);

        g.fill(x + 200, 54, x + 340, height - 24, 0xFF141419);
        Identifier texture = c.skin.isEmpty() ? null : Cosmetics.skinTexture(c.skin);
        if (texture == null) {
            g.drawCenteredString(font, "Brak skina", x + 270, 110, 0xFF77777F);
            return;
        }
        // przód postaci złożony z kawałków tekstury
        int arm = c.skinSlim ? 3 : 4;
        g.pose().pushMatrix();
        g.pose().translate(x + 270, 62);
        float scale = Math.min(4f, (height - 100) / 34f);
        g.pose().scale(scale, scale);
        part(g, texture, -4, 0, 8, 8, 8, 8);
        part(g, texture, -4, 0, 40, 8, 8, 8);
        part(g, texture, -4, 8, 20, 20, 8, 12);
        part(g, texture, -4 - arm, 8, 44, 20, arm, 12);
        part(g, texture, 4, 8, 36, 52, arm, 12);
        part(g, texture, -4, 20, 4, 20, 4, 12);
        part(g, texture, 0, 20, 20, 52, 4, 12);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left();
        Config c = PendziClient.config;
        if (mx >= x && mx < x + 180) {
            for (int i = 0; i < perPage() && page * perPage() + i < files.size(); i++)
                if (my >= 54 + i * 21 && my < 72 + i * 21) {
                    use(files.get(page * perPage() + i));
                    return true;
                }
            if (files.size() > perPage() && my >= 54 + perPage() * 21 && my < 72 + perPage() * 21) page = (page + 1) % ((files.size() + perPage() - 1) / perPage());
            if (my >= height - 68 && my < height - 50) pickFile();
            if (my >= height - 46 && my < height - 28) {
                if (mx < x + 90) {
                    c.skinSlim = !c.skinSlim;
                    c.save();
                } else use("");
            }
            if (my >= height - 24 && my < height - 6) onClose();
        }
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
