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
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pendzi$zoom(Camera camera, float delta, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (useSetting && PendziClient.config.zoom && PendziClient.zoom.isDown()) cir.setReturnValue(cir.getReturnValue() / PendziClient.config.zoomPower);
    }
}
