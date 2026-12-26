package pl.pendzi.client.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pendzi.client.Pets;

/** Peta nie da się uderzyć ani popchnąć, więc nie przeszkadza w grze. */
@Mixin(LivingEntity.class)
public class PetMixin {
    @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true, require = 0)
    private void pendzi$pick(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).getId() == Pets.ID) cir.setReturnValue(false);
    }

    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true, require = 0)
    private void pendzi$push(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).getId() == Pets.ID) cir.setReturnValue(false);
    }
}
