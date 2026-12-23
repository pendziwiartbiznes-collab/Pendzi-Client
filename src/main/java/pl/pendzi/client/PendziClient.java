package pl.pendzi.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.EnumSet;

public class PendziClient implements ClientModInitializer {
    public static Config config;
    public static KeyMapping menu, zoom;
    private final EnumSet<EquipmentSlot> warned = EnumSet.noneOf(EquipmentSlot.class);

    @Override
    public void onInitializeClient() {
        config = Config.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pendzi", "main"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pendzi", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            Hud.countClicks();
            if (mc.player == null || mc.options.hideGui || mc.screen instanceof EditorScreen) return;
            for (Hud.Part p : Hud.parts())
                if (p.el().on) Hud.draw(g, p);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new EditorScreen());
            if (mc.player != null) checkArmor(mc);
        });
    }

    private void checkArmor(Minecraft mc) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
            ItemStack s = mc.player.getItemBySlot(slot);
            boolean low = s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= s.getMaxDamage() * 0.1;
            if (!low) warned.remove(slot);
            else if (warned.add(slot) && config.warning)
                mc.player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1f, 0.6f);
        }
    }
}
