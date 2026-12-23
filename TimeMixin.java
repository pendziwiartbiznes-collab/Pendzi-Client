package pl.pendzi.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.PendziClient;
import net.minecraft.client.multiplayer.ClientLevel;

@Mixin(ClientLevel.class)
public class TimeMixin {
    @ModifyVariable(method = "setTimeFromServer", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private long pendzi$time(long dayTime) {
        return PendziClient.config.customTime ? PendziClient.config.time : dayTime;
    }

    @ModifyVariable(method = "setTimeFromServer", at = @At("HEAD"), argsOnly = true, require = 0)
    private boolean pendzi$stop(boolean advance) {
        return !PendziClient.config.customTime && advance;
    }
}
