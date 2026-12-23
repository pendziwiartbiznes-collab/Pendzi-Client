package pl.pendzi.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.PendziClient;
import net.minecraft.client.renderer.LevelRenderer;

@Mixin(LevelRenderer.class)
public class OutlineMixin {
    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true, require = 0)
    private int pendzi$color(int color) {
        return PendziClient.config.violetOutline ? 0xFF8B5CF6 : color;
    }
}
