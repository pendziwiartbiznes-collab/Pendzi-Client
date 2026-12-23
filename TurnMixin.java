package pl.pendzi.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.PendziClient;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public class TurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
    private void pendzi$turn(double yaw, double pitch, CallbackInfo ci) {
        if (PendziClient.turnCamera((Object) this, yaw, pitch)) ci.cancel();
    }
}
