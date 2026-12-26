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
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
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
    public static KeyMapping menu, zoom, waypoint, profile, freelook, copy, sprintKey;
    public static boolean looking;
    public static float lookYaw, lookPitch;
    private static net.minecraft.client.CameraType oldCamera;
    private final EnumSet<EquipmentSlot> warned = EnumSet.noneOf(EquipmentSlot.class);

    @Override
    public void onInitializeClient() {
        config = Config.load();
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            boolean title = screen.getClass() == TitleScreen.class;
            if (!title && !(screen instanceof PauseScreen pause && pause.showsPauseMenu())) return;
            Screens.getButtons(screen).add(Button.builder(Component.literal("Menu Pendzi"), b -> {
                config.customMenu = true;
                MenuScreen.vanilla = null;
                client.setScreen(new MenuScreen(!title));
            }).bounds(4, 4, 90, 20).build());
        });
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pendzi", "main"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        waypoint = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.waypoint",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));
        profile = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.profile",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
        freelook = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.freelook",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));

        copy = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.copy",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
        KeyMapping cosmetics = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.cosmetics",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (cosmetics.consumeClick()) mc.setScreen(new WardrobeScreen(null, 0));
            Render3D.tick(mc);
            Extras.popups(mc);
        });
        Render3D.register();
        sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pendzi.sprint2",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        Shots.register(category);
        Extras.registerChat();

        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (g, delta) -> {
            if (!config.hideScoreboard) original.render(g, delta);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> (g, delta) -> {
            if (!config.hideBossBar) original.render(g, delta);
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, delta) -> {
            if (!config.crosshair) original.render(g, delta);
            else if (Minecraft.getInstance().options.getCameraType().isFirstPerson())
                Crosshair.draw(g, g.guiWidth() / 2, g.guiHeight() / 2);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pendzi", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            Hud.countClicks();
            if (mc.player == null || mc.options.hideGui || mc.screen instanceof EditorScreen) return;
            Extras.lowHealth(g);
            status(g);
            Shots.draw(g);
            for (Hud.Part p : Hud.parts())
                if (p.el().on) Hud.draw(g, p);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new EditorScreen());
            swapMenus(mc);
            while (sprintKey.consumeClick()) {
                config.sprint = !config.sprint;
                if (!config.sprint) mc.options.keySprint.setDown(false);
                if (mc.player != null) mc.player.displayClientMessage(
                        Component.literal("Auto sprint: " + (config.sprint ? "ON" : "OFF")), true);
            }
            Extras.tnt(mc);
            Cosmetics.tick();
            Shots.tick(mc);
            while (copy.consumeClick()) Extras.copyLast(mc);
            updateLook(mc);
            while (waypoint.consumeClick()) addWaypoint(mc);
            while (profile.consumeClick()) switchProfile(mc, (config.profile + 1) % 3);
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

    public static void swapMenus(Minecraft mc) {
        if (config == null || !config.customMenu || mc.getOverlay() != null || mc.screen == null || mc.screen == MenuScreen.vanilla) return;
        if (mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MenuScreen(false));
        else if (mc.screen instanceof PauseScreen pause && pause.showsPauseMenu()) mc.setScreen(new MenuScreen(true));
    }

    static String world(Minecraft mc) {
        String server = mc.getCurrentServer() == null ? "singleplayer" : mc.getCurrentServer().ip;
        return server + " " + mc.level.dimension();
    }

    private void addWaypoint(Minecraft mc) {
        if (mc.player == null) return;
        Config.Waypoint w = new Config.Waypoint();
        w.world = world(mc);
        w.name = "Punkt " + (config.points.size() + 1);
        w.x = mc.player.getBlockX();
        w.y = mc.player.getBlockY();
        w.z = mc.player.getBlockZ();
        config.points.add(w);
        config.save();
        mc.player.displayClientMessage(Component.literal("Zapisano " + w.name), true);
    }

    static void switchProfile(Minecraft mc, int next) {
        var parts = Hud.parts();
        float[][] now = new float[parts.size()][];
        for (int i = 0; i < parts.size(); i++) {
            Config.El e = parts.get(i).el();
            now[i] = new float[]{e.x, e.y, e.scale, e.on ? 1 : 0};
        }
        config.profiles.put("" + config.profile, now);
        config.profile = next;
        float[][] saved = config.profiles.get("" + next);
        if (saved != null)
            for (int i = 0; i < Math.min(saved.length, parts.size()); i++) {
                Config.El e = parts.get(i).el();
                e.x = (int) saved[i][0];
                e.y = (int) saved[i][1];
                e.scale = saved[i][2];
                e.on = saved[i][3] > 0;
            }
        config.save();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("Profil " + (next + 1)), true);
    }

    /** Napis nad hotbarem z lewej: co jest teraz przełączone na stałe. */
    private void status(net.minecraft.client.gui.GuiGraphics g) {
        String text = (config.sprint ? "[Sprint] " : "") + (config.sneak ? "[Skradanie]" : "");
        if (!text.isEmpty())
            g.drawString(Minecraft.getInstance().font, text, 4, g.guiHeight() - 12, 0xFF8B5CF6);
    }

    private void updateLook(Minecraft mc) {
        boolean want = config.freelook && mc.player != null && mc.screen == null && freelook.isDown();
        if (want == looking) return;
        if (want) {
            oldCamera = mc.options.getCameraType();
            lookYaw = mc.player.getYRot();
            lookPitch = mc.player.getXRot();
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
        } else mc.options.setCameraType(oldCamera);
        looking = want;
    }

    /** Podczas freelooka mysz obraca tylko kamerę. */
    public static boolean turnCamera(Object entity, double yaw, double pitch) {
        if (!looking || entity != Minecraft.getInstance().player) return false;
        lookYaw += (float) yaw * 0.15f;
        lookPitch = Math.clamp(lookPitch + (float) pitch * 0.15f, -90f, 90f);
        return true;
    }

    private boolean wasDead;

    private void trackDeath(Minecraft mc) {
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead) {
            config.died = true;
            config.deathX = mc.player.getBlockX();
            config.deathY = mc.player.getBlockY();
            config.deathZ = mc.player.getBlockZ();
            // jeden waypoint na ostatni zgon w tym świecie
            String here = world(mc);
            config.points.removeIf(w -> w.name.equals("Zgon") && w.world.equals(here));
            Config.Waypoint point = new Config.Waypoint();
            point.world = here;
            point.name = "Zgon";
            point.x = config.deathX;
            point.y = config.deathY;
            point.z = config.deathZ;
            config.points.add(point);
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
