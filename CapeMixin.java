package pl.pendzi.client.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pendzi.client.Cosmetics;

@Mixin(AbstractClientPlayer.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true, require = 0)
    private void pendzi$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        cir.setReturnValue(Cosmetics.apply(this, cir.getReturnValue()));
    }
}
