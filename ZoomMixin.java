package pl.pendzi.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pendzi.client.PendziClient;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @org.spongepowered.asm.mixin.Unique private float pendzi$factor = 1;
    @org.spongepowered.asm.mixin.Unique private long pendzi$last;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pendzi$zoom(Camera camera, float delta, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (!useSetting) return;
        var c = PendziClient.config;
        float goal = c.zoom && PendziClient.zoom.isDown() ? c.zoomPower : 1;
        long now = System.nanoTime();
        float t = c.smoothZoom ? (float) (1 - Math.exp(-(now - pendzi$last) / 60_000_000.0)) : 1;
        pendzi$last = now;
        pendzi$factor += (goal - pendzi$factor) * t;
        cir.setReturnValue(cir.getReturnValue() / pendzi$factor);
    }
}
