package pl.pendzi.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.Pets;

/** Na kozie patrzysz trochę z góry. */
@Mixin(Camera.class)
public abstract class RideCameraMixin {
    @Shadow private Vec3 position;

    @Shadow protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("TAIL"), require = 0)
    private void pendzi$seat(CallbackInfo ci) {
        if (Pets.riding) setPosition(position.add(0, Pets.SEAT, 0));
    }
}
