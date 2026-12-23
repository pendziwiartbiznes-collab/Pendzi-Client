package pl.pendzi.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import pl.pendzi.client.mixin.OptionAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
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

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, delta) -> {
            if (!config.crosshair) original.render(g, delta);
            else if (Minecraft.getInstance().options.getCameraType().isFirstPerson())
                Crosshair.draw(g, g.guiWidth() / 2, g.guiHeight() / 2);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pendzi", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            Hud.countClicks();
            if (mc.player == null || mc.options.hideGui || mc.screen instanceof EditorScreen) return;
            for (Hud.Part p : Hud.parts())
                if (p.el().on) Hud.draw(g, p);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new EditorScreen());
            swapMenus(mc);
            if (mc.player != null) checkArmor(mc);
            if (config.sprint && mc.player != null && mc.screen == null
                    && (!config.sprintForward || mc.options.keyUp.isDown()))
                mc.options.keySprint.setDown(true);
            if (mc.player != null) trackDeath(mc);
            if (config.sneak && mc.player != null && mc.screen == null)
                mc.options.keyShift.setDown(!config.sneakGround || mc.player.onGround());
            if (config.noRain && mc.level != null) {
                mc.level.setRainLevel(0f);
                if (config.noThunder) mc.level.setThunderLevel(0f);
            }
            if (config.fullbright) setGamma(mc, config.brightness);
        });
    }

    private void swapMenus(Minecraft mc) {
        if (!config.customMenu || mc.getOverlay() != null || mc.screen == null || mc.screen == MenuScreen.vanilla) return;
        if (mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MenuScreen(false));
        else if (mc.screen instanceof PauseScreen pause && pause.showsPauseMenu()) mc.setScreen(new MenuScreen(true));
    }

    private boolean wasDead;

    private void trackDeath(Minecraft mc) {
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead) {
            config.died = true;
            config.deathX = mc.player.getBlockX();
            config.deathY = mc.player.getBlockY();
            config.deathZ = mc.player.getBlockZ();
            config.save();
        }
        wasDead = dead;
    }

    static void setGamma(Minecraft mc, double value) {
        ((OptionAccessor) (Object) mc.options.gamma()).pendzi$setValue(value);
    }

    private void checkArmor(Minecraft mc) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
            ItemStack s = mc.player.getItemBySlot(slot);
            boolean low = s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= s.getMaxDamage() * config.alarmAt / 100.0;
            if (!low) warned.remove(slot);
            else if (warned.add(slot) && config.warning)
                mc.player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1f, config.alarmPitch);
        }
    }
}
