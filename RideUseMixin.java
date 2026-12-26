package pl.pendzi.client.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.Pets;

/** Shift + prawy klik na kozę nie stawia bloku i nie używa przedmiotu. */
@Mixin(Minecraft.class)
public class RideUseMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void pendzi$goat(CallbackInfo ci) {
        if (Pets.click((Minecraft) (Object) this)) ci.cancel();
    }
}
