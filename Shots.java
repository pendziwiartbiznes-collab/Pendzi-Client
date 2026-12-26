package pl.pendzi.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import java.io.File;
import java.nio.file.Files;

/** Miniatura ostatniego zrzutu ekranu z kopiowaniem i otwieraniem folderu. */
class Shots {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("pendzi", "last_shot");
    private static KeyMapping copy, open;
    private static long newest = System.currentTimeMillis(), shownUntil, pendingSize = -1;
    private static int ticks, width, height;
    private static File file;

    static void register(KeyMapping.Category category) {
        copy = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.shotcopy",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, category));
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.shotopen",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, category));
    }

    static void tick(Minecraft mc) {
        boolean visible = System.currentTimeMillis() < shownUntil;
        while (copy.consumeClick()) if (visible) copyImage(mc);
        while (open.consumeClick()) if (visible) openFolder();
        if (!PendziClient.config.shotPreview || ++ticks % 10 != 0) return;
        File[] files = FabricLoader.getInstance().getGameDir().resolve("screenshots").toFile()
                .listFiles((dir, name) -> name.endsWith(".png"));
        if (files == null) return;
        File latest = null;
        for (File f : files)
            if (f.lastModified() > newest && (latest == null || f.lastModified() > latest.lastModified())) latest = f;
        if (latest == null) return;
        // czekamy, aż gra skończy zapisywać plik
        if (latest.length() != pendingSize) {
            pendingSize = latest.length();
            return;
        }
        newest = latest.lastModified();
        pendingSize = -1;
        try (var in = Files.newInputStream(latest.toPath())) {
            NativeImage image = NativeImage.read(in);
            width = image.getWidth();
            height = image.getHeight();
            mc.getTextureManager().register(ID, new DynamicTexture(() -> "pendzi_shot", image));
            file = latest;
            shownUntil = System.currentTimeMillis() + 8000;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void draw(GuiGraphics g) {
        if (file == null || System.currentTimeMillis() >= shownUntil) return;
        var font = Minecraft.getInstance().font;
        int w = 110, h = w * height / Math.max(1, width);
        int x = g.guiWidth() - w - 6, y = g.guiHeight() - h - 30;
        g.fill(x - 2, y - 2, x + w + 2, y + h + 14, 0xF00E0E13);
        g.fill(x - 2, y - 3, x + w + 2, y - 2, 0xFF8B5CF6);
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale((float) w / width, (float) w / width);
        g.blit(RenderPipelines.GUI_TEXTURED, ID, 0, 0, 0f, 0f, width, height, width, height);
        g.pose().popMatrix();
        g.drawString(font, "N kopiuj  M folder", x + 2, y + h + 3, 0xFFFFFFFF, false);
    }

    /** Kopiowanie obrazka działa tylko na Windowsie, przez PowerShell. */
    private static void copyImage(Minecraft mc) {
        try {
            var builder = new ProcessBuilder("powershell", "-NoProfile", "-STA", "-Command",
                    "Add-Type -AssemblyName System.Windows.Forms,System.Drawing;"
                            + "[Windows.Forms.Clipboard]::SetImage([Drawing.Image]::FromFile($env:PENDZI_SHOT))");
            builder.environment().put("PENDZI_SHOT", file.getAbsolutePath());
            builder.start();
            mc.player.displayClientMessage(Component.literal("Zrzut skopiowany"), true);
        } catch (Exception e) {
            mc.player.displayClientMessage(Component.literal("Nie udało się skopiować"), true);
        }
    }

    private static void openFolder() {
        try {
            new ProcessBuilder("explorer.exe", "/select," + file.getAbsolutePath()).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
