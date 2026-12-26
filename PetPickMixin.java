package pl.pendzi.client.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pendzi.client.PetMobs;

/** Peta nie da się kliknąć ani uderzyć, więc nie zasłania bloków i graczy. */
@Mixin(LivingEntity.class)
public class PetPickMixin {
    @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
    private void pendzi$noPick(CallbackInfoReturnable<Boolean> cir) {
        if (PetMobs.isPet((LivingEntity) (Object) this)) cir.setReturnValue(false);
    }
}
