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
import java.util.ArrayList;
import java.util.List;

/** Własny ekran główny i menu pod Esc. */
public class MenuScreen extends Screen {
    /** Zwykłe menu Minecrafta otwarte celowo, którego nie podmieniamy. */
    static Screen vanilla;

    private record Entry(String label, Item icon, Runnable action) {}
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("pendzi", "textures/watermark.png");

    private final boolean pause;
    private final List<Entry> entries = new ArrayList<>();
    private final float[] hover = new float[8];

    public MenuScreen(boolean pause) {
        super(Component.literal("Pendzi Client"));
        this.pause = pause;
    }

    @Override
    protected void init() {
        entries.clear();
        if (pause) {
            entries.add(new Entry("Wróć do gry", Items.ENDER_PEARL, () -> minecraft.setScreen(null)));
        } else {
            entries.add(new Entry("Jeden gracz", Items.GRASS_BLOCK, () -> minecraft.setScreen(new SelectWorldScreen(this))));
            entries.add(new Entry("Multiplayer", Items.COMPASS, () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
        }
        entries.add(new Entry("Mody Pendzi", Items.AMETHYST_SHARD, () -> minecraft.setScreen(new EditorScreen())));
        entries.add(new Entry("Opcje", Items.COMPARATOR, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
        entries.add(new Entry("Menu Minecrafta", Items.BOOK, () -> {
            vanilla = pause ? new PauseScreen(true) : new TitleScreen();
            minecraft.setScreen(vanilla);
        }));
        if (pause) {
            entries.add(new Entry(minecraft.isLocalServer() ? "Zapisz i wyjdź" : "Rozłącz", Items.OAK_DOOR,
                    () -> PauseScreen.disconnectFromWorld(minecraft, ClientLevel.DEFAULT_QUIT_MESSAGE)));
        } else {
            entries.add(new Entry("Wyjdź z gry", Items.OAK_DOOR, () -> minecraft.stop()));
        }
    }

    private int side() { return Math.min(190, width / 2); }
    private int entryY(int i) { return Math.max(72, height / 2 - entries.size() * 12 + 20) + i * 25; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (pause) g.fill(0, 0, width, height, 0x99000000);
        else {
            g.fill(0, 0, width, height, 0xFF08080A);
            for (int x = side() + 20; x < width; x += 24)
                for (int y = 12; y < height; y += 24)
                    g.fill(x, y, x + 1, y + 1, 0xFF26262E);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int side = side();
        g.fill(0, 0, side, height, 0xF20E0E11);
        g.fill(side, 0, side + 1, height, 0xFF8B5CF6);
        g.pose().pushMatrix();
        g.pose().translate(side / 2f - 61, 14);
        g.pose().scale(0.32f, 0.32f);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 384, 147, 384, 147);
        g.pose().popMatrix();

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            int y = entryY(i);
            boolean over = mouseX >= 10 && mouseX < side - 10 && mouseY >= y && mouseY < y + 22;
            hover[i] += ((over ? 1 : 0) - hover[i]) * 0.2f;
            int shift = Math.round(hover[i] * 4);
            g.fill(10, y, side - 10, y + 22, over ? 0xFF25252D : 0xFF151519);
            g.fill(10, y, 12 + shift, y + 22, 0xFF8B5CF6);
            g.renderItem(new ItemStack(e.icon()), 20 + shift, y + 3);
            g.drawString(font, e.label(), 42 + shift, y + 7, 0xFFFFFFFF, false);
        }
        g.drawString(font, "Pendzi Client 2.7", 8, height - 12, 0xFF6B6B75, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < entries.size(); i++) {
            int y = entryY(i);
            if (event.button() == 0 && event.x() >= 10 && event.x() < side() - 10 && event.y() >= y && event.y() < y + 22) {
                entries.get(i).action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return pause; }

    @Override
    public boolean isPauseScreen() { return pause; }
}
