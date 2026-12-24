package pl.pendzi.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pendzi.client.Extras;

@Mixin(AbstractContainerScreen.class)
public class ShulkerMixin {
    @Shadow protected Slot hoveredSlot;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void pendzi$preview(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (hoveredSlot != null) Extras.shulker(g, hoveredSlot.getItem(), mouseX, mouseY);
    }
}
