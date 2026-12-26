package pl.pendzi.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.Pets;

/** Na kozie Twoja postać siedzi i jest trochę wyżej. */
@Mixin(AvatarRenderer.class)
public class RideMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void pendzi$sit(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (Pets.riding && entity == Minecraft.getInstance().player) {
            state.isPassenger = true;
            state.isCrouching = false;
            state.y += Pets.SEAT;
        }
    }
}
