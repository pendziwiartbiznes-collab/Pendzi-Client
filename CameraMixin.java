package pl.pendzi.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.PendziClient;
import net.minecraft.client.Camera;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0), index = 0, require = 0)
    private float pendzi$yaw(float yaw) {
        return PendziClient.looking ? PendziClient.lookYaw : yaw;
    }

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0), index = 1, require = 0)
    private float pendzi$pitch(float pitch) {
        return PendziClient.looking ? PendziClient.lookPitch : pitch;
    }
}
