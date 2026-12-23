package pl.pendzi.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.io.InputStream;

@Mixin(LoadingOverlay.class)
public class LoadingMixin {
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;

    @Unique private static final Identifier PENDZI_LOGO = Identifier.fromNamespaceAndPath("pendzi", "loading_logo");
    @Unique private static boolean pendzi$loaded, pendzi$failed;

    // tekstura czytana prosto z jara, bo zasoby gry jeszcze się wtedy ładują
    @Unique
    private static void pendzi$load() {
        if (pendzi$loaded || pendzi$failed) return;
        try (InputStream in = LoadingMixin.class.getResourceAsStream("/assets/pendzi/textures/loading.png")) {
            NativeImage image = NativeImage.read(in);
            Minecraft.getInstance().getTextureManager().register(PENDZI_LOGO, new DynamicTexture(() -> "pendzi_loading", image));
            pendzi$loaded = true;
        } catch (Exception e) {
            pendzi$failed = true;
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void pendzi$render(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        pendzi$load();
        if (!pendzi$loaded) return;
        float fade = fadeOutStart < 0 ? 0 : (System.nanoTime() / 1000000L - fadeOutStart) / 1000f;
        float alpha = 1 - Math.clamp(fade - 1, 0f, 1f);
        int a = (int) (alpha * 255);
        if (a < 5) return;

        int w = g.guiWidth(), h = g.guiHeight();
        g.nextStratum();
        g.fill(0, 0, w, h, a << 24 | 0x08080A);

        float scale = Math.min(w * 0.55f, 300f) / 768f;
        g.pose().pushMatrix();
        g.pose().translate(w / 2f - 384 * scale, h / 2f - 294 * scale / 2 - 15);
        g.pose().scale(scale, scale);
        g.blit(RenderPipelines.GUI_TEXTURED, PENDZI_LOGO, 0, 0, 0f, 0f, 768, 294, 768, 294, 768, 294, a << 24 | 0xFFFFFF);
        g.pose().popMatrix();

        int barW = Math.min(w / 2, 220), x = (w - barW) / 2, y = (int) (h / 2f + 294 * scale / 2) + 8;
        g.fill(x, y, x + barW, y + 5, a << 24 | 0x1C1C21);
        g.fill(x, y, x + Math.round(barW * Math.clamp(currentProgress, 0f, 1f)), y + 5, a << 24 | 0x8B5CF6);
    }
}
