package pl.pendzi.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.PendziClient;

@Mixin(Minecraft.class)
public class MenuSwapMixin {
    // podmiana od razu, żeby zwykłe menu nie mignęło
    @Inject(method = "setScreen", at = @At("TAIL"), require = 0)
    private void pendzi$swap(Screen screen, CallbackInfo ci) {
        PendziClient.swapMenus((Minecraft) (Object) this);
    }
}
