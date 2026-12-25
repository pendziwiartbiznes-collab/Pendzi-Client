package pl.pendzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.List;

public class Hud {
    public record Part(String name, Config.El el) {}
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown, wasRight;
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static int bestCombo, valueColor;

    public static List<Part> parts() {
        Config c = PendziClient.config;
        return List.of(new Part("armor", c.armor), new Part("fps", c.fps), new Part("ping", c.ping),
                new Part("cps", c.cps), new Part("xyz", c.xyz), new Part("totems", c.totems), new Part("gapples", c.gapples), new Part("effects", c.effects),
                new Part("keys", c.keys), new Part("speed", c.speed), new Part("clock", c.clock), new Part("death", c.death),
                new Part("arrows", c.arrows), new Part("memory", c.memory), new Part("playtime", c.playtime),
                new Part("compass", c.compass), new Part("server", c.server), new Part("food", c.food),
                new Part("reach", c.reach), new Part("item", c.item), new Part("logo", c.logo), new Part("waypoints", c.waypoints), new Part("combo", c.combo));
    }

    private static final long START = System.currentTimeMillis();
    private static double lastReach;
    private static int combo;
    private static long lastHit;

    static void countClicks() {
        Minecraft mc = Minecraft.getInstance();
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !wasDown && mc.screen == null) {
            clicks.add(now);
            if (mc.player != null && mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit)
                {
                lastReach = mc.player.getEyePosition().distanceTo(hit.getLocation());
                if (hit.getEntity() instanceof net.minecraft.world.entity.LivingEntity) {
                    combo++;
                    lastHit = now;
                }
            }
        }
        wasDown = down;
        boolean right = GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (right && !wasRight && mc.screen == null) rightClicks.add(now);
        wasRight = right;
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();
        bestCombo = Math.max(bestCombo, combo);
        if (now - lastHit > 3000 || mc.player != null && mc.player.hurtTime > 0) combo = 0;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
    }

    /** Rysuje element i zwraca {szerokość, wysokość} przed skalowaniem. */
    public static int[] draw(GuiGraphics g, Part p) {
        current = p.el();
        g.pose().pushMatrix();
        g.pose().translate(p.el().x, p.el().y);
        g.pose().scale(p.el().scale, p.el().scale);
        int[] size = switch (p.name()) {
            case "armor" -> armor(g);
            case "totems" -> count(g, Items.TOTEM_OF_UNDYING);
            case "gapples" -> count(g, Items.GOLDEN_APPLE);
            case "arrows" -> count(g, Items.ARROW);
            case "effects" -> effects(g);
            case "keys" -> keys(g);
            case "logo" -> logo(g);
            case "waypoints" -> waypoints(g);
            default -> text(g, line(p.name()));
        };
        if (p.el().frame && size[0] > 0) {
            int w = size[0], h = size[1];
            g.fill(-5, -5, w + 5, -4, accent());
            g.fill(-5, h + 4, w + 5, h + 5, accent());
            g.fill(-5, -4, -4, h + 4, accent());
            g.fill(w + 4, -4, w + 5, h + 4, accent());
        }
        g.pose().popMatrix();
        return size;
    }

    /** Odpowiednik pozycji w drugim wymiarze, żeby łatwiej stawiać portale. */
    private static String netherSuffix(Minecraft mc) {
        var dimension = mc.level.dimension();
        int x = mc.player.getBlockX(), z = mc.player.getBlockZ();
        if (dimension == net.minecraft.world.level.Level.OVERWORLD) return "  [Nether " + x / 8 + " " + z / 8 + "]";
        if (dimension == net.minecraft.world.level.Level.NETHER) return "  [Świat " + x * 8 + " " + z * 8 + "]";
        return "";
    }

    private static String line(String name) {
        Minecraft mc = Minecraft.getInstance();
        return switch (name) {
            case "fps" -> {
                valueColor = mc.getFps() >= 60 ? 0 : mc.getFps() >= 30 ? 0xFFFFD75E : 0xFFFF6B6B;
                yield "FPS: " + mc.getFps();
            }
            case "cps" -> "CPS: " + clicks.size() + " | " + rightClicks.size();
            case "ping" -> {
                var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                int ms = info == null ? 0 : info.getLatency();
                valueColor = ms < 80 ? 0 : ms < 150 ? 0xFFFFD75E : 0xFFFF6B6B;
                yield "Ping: " + ms + " ms";
            }
            case "speed" -> {
                double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
                yield String.format("Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20);
            }
            case "clock" -> "Godzina: " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern(PendziClient.config.seconds ? "HH:mm:ss" : "HH:mm"));
            case "death" -> {
                Config c = PendziClient.config;
                if (!c.died) yield "Zgon: brak";
                double dx = mc.player.getX() - c.deathX, dz = mc.player.getZ() - c.deathZ;
                yield "Zgon: " + c.deathX + " " + c.deathY + " " + c.deathZ
                        + (c.deathDistance ? " (" + (int) Math.sqrt(dx * dx + dz * dz) + " m)" : "");
            }
            case "memory" -> {
                Runtime r = Runtime.getRuntime();
                yield "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB";
            }
            case "playtime" -> {
                long s = (System.currentTimeMillis() - START) / 1000;
                yield String.format("Czas gry: %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
            }
            case "compass" -> "Kierunek: " + switch (mc.player.getDirection()) {
                case NORTH -> "północ";
                case SOUTH -> "południe";
                case EAST -> "wschód";
                default -> "zachód";
            };
            case "server" -> "Serwer: " + (mc.getCurrentServer() == null ? "singleplayer" : mc.getCurrentServer().ip);
            case "food" -> String.format("Głód: %d (+%.1f)", mc.player.getFoodData().getFoodLevel(),
                    mc.player.getFoodData().getSaturationLevel());
            case "reach" -> String.format("Zasięg: %.2f", lastReach);
            case "item" -> "Item: " + (mc.player.getMainHandItem().isEmpty() ? "brak"
                    : mc.player.getMainHandItem().getHoverName().getString() + " x" + mc.player.getMainHandItem().getCount());
            case "combo" -> "Combo: " + combo + "  (max " + bestCombo + ")";
            default -> "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                    + mc.player.getBlockZ()
                    + (PendziClient.config.showDirection ? " (" + mc.player.getDirection().getName() + ")" : "") + netherSuffix(mc);
        };
    }

    private static Config.El current;

    private static int accent() {
        return 0xFF8B5CF6;
    }

    public static final String[] BACK_NAMES = {"czarne", "fioletowe", "granatowe", "bordowe", "zielone"};
    private static final int[] BACKS = {0x101218, 0x2A1650, 0x0C1C40, 0x3A0C1C, 0x0C2E1C};
    public static final String[] TEXT_NAMES = {"biały", "fioletowy", "różowy", "błękitny", "zielony", "żółty", "czerwony"};
    private static final int[] TEXT_COLORS = {0xFFFFFFFF, 0xFFB794F6, 0xFFFF7AC8, 0xFF6CC8FF, 0xFF6EE7A0, 0xFFFFD75E, 0xFFFF6B6B};

    private static int textColor() {
        int i = current == null || current.color < 0 ? 0 : current.color;
        return TEXT_COLORS[i % TEXT_COLORS.length];
    }

    private static void str(GuiGraphics g, net.minecraft.client.gui.Font font, String s, int x, int y, int color) {
        g.drawString(font, s, x, y, color, current == null || current.shadow);
    }

    private static void box(GuiGraphics g, int w, int h) {
        if (!PendziClient.config.background || current != null && !current.bg) return;
        int back = PendziClient.config.hudOpacity * 255 / 100 << 24
                | BACKS[current == null ? 0 : Math.floorMod(current.back, BACKS.length)];
        g.fill(-4, -3, w + 4, h + 3, back);
        g.fill(-3, -4, w + 3, -3, back);
        g.fill(-3, h + 3, w + 3, h + 4, back);
        g.fill(-4, -3, -2, h + 3, accent());
    }

    private static int[] text(GuiGraphics g, String s) {
        var font = Minecraft.getInstance().font;
        int w = font.width(s);
        if (current != null && !current.label && s.contains(": ")) {
            s = s.substring(s.indexOf(": ") + 2);
            w = font.width(s);
        }
        box(g, w, 9);
        int split = s.indexOf(": ") + 1;
        String label = s.substring(0, split);
        str(g, font, label, 0, 0, current != null && current.labelColor >= 0
                ? TEXT_COLORS[current.labelColor % TEXT_COLORS.length] : accent());
        str(g, font, s.substring(split), font.width(label), 0, valueColor != 0 ? valueColor : textColor());
        valueColor = 0;
        return new int[]{w, 9};
    }

    private static void key(GuiGraphics g, String label, int x, int y, int w, boolean down) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + w, y + 18, down ? accent() : 0xA0101218);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 5, down ? 0xFF101218 : textColor(), false);
    }

    private static final Identifier WATERMARK = Identifier.fromNamespaceAndPath("pendzi", "textures/watermark.png");

    private static int[] logo(GuiGraphics g) {
        g.pose().pushMatrix();
        g.pose().scale(0.25f, 0.25f);
        g.blit(RenderPipelines.GUI_TEXTURED, WATERMARK, 0, 0, 0f, 0f, 384, 147, 384, 147);
        g.pose().popMatrix();
        return new int[]{96, 37};
    }

    private static int[] waypoints(GuiGraphics g) {
        var mc = Minecraft.getInstance();
        var lines = new java.util.ArrayList<String>();
        String world = PendziClient.world(mc);
        String arrows = "↑↗→↘↓↙←↖";
        var points = new java.util.ArrayList<>(PendziClient.config.points);
        points.sort(java.util.Comparator.comparingDouble((Config.Waypoint w) -> mc.player.distanceToSqr(w.x + 0.5, w.y, w.z + 0.5)));
        for (var w : points) {
            if (lines.size() >= 6) break;
            if (!w.world.equals(world)) continue;
            double dx = w.x + 0.5 - mc.player.getX(), dz = w.z + 0.5 - mc.player.getZ();
            double angle = Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot();
            int i = Math.floorMod((int) Math.round(angle / 45), 8);
            lines.add(arrows.charAt(i) + " " + w.name + "  " + (int) Math.sqrt(dx * dx + dz * dz) + " m");
        }
        if (lines.isEmpty() && mc.screen instanceof EditorScreen) lines.add("↑ Waypoint  0 m");
        int width = 0;
        for (String s : lines) width = Math.max(width, mc.font.width(s));
        if (lines.isEmpty()) return new int[]{0, 0};
        box(g, width, lines.size() * 11 - 2);
        for (int i = 0; i < lines.size(); i++) str(g, mc.font, lines.get(i), 0, i * 11, textColor());
        return new int[]{width, lines.size() * 11 - 2};
    }

    private static int[] keys(GuiGraphics g) {
        var o = Minecraft.getInstance().options;
        key(g, "W", 20, 0, 18, o.keyUp.isDown());
        key(g, "A", 0, 20, 18, o.keyLeft.isDown());
        key(g, "S", 20, 20, 18, o.keyDown.isDown());
        key(g, "D", 40, 20, 18, o.keyRight.isDown());
        Config c = PendziClient.config;
        int y = 40;
        if (c.mouseKeys) {
            key(g, "LPM " + clicks.size(), 0, y, 28, o.keyAttack.isDown());
            key(g, "PPM " + rightClicks.size(), 30, y, 28, o.keyUse.isDown());
            y += 20;
        }
        if (c.spaceKey) {
            key(g, "SPACJA", 0, y, 58, o.keyJump.isDown());
            y += 20;
        }
        return new int[]{58, y - 2};
    }

    private static int[] count(GuiGraphics g, Item item) {
        var inv = Minecraft.getInstance().player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (inv.getItem(i).is(item) || item == Items.ARROW
                    && inv.getItem(i).getItem() instanceof net.minecraft.world.item.ArrowItem) n += inv.getItem(i).getCount();
        box(g, 36, 16);
        g.renderItem(new ItemStack(item), 0, 0);
        str(g, Minecraft.getInstance().font, "x" + n, 19, 4, n == 0 ? 0xFFFF6B6B : textColor());
        return new int[]{36, 16};
    }

    private static int[] effects(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        var lines = new java.util.ArrayList<String>();
        for (var e : mc.player.getActiveEffects()) {
            int s = e.getDuration() / 20;
            String time = e.isInfiniteDuration() ? "**:**" : String.format("%d:%02d", s / 60, s % 60);
            String text = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  " + time;
            if (!e.isInfiniteDuration() && s <= 10 && System.currentTimeMillis() / 300 % 2 == 0) text = "! " + text;
            lines.add(text);
        }
        if (lines.isEmpty() && mc.screen instanceof EditorScreen) lines.add("Efekty  0:00");
        int w = 0, y = 0;
        for (String s : lines) w = Math.max(w, mc.font.width(s));
        if (!lines.isEmpty()) box(g, w, lines.size() * 11 - 2);
        for (String s : lines) {
            str(g, mc.font, s, 0, y, textColor());
            y += 11;
        }
        return new int[]{w, Math.max(0, y - 2)};
    }

    private static int[] armor(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = PendziClient.config;
        int w = c.vertical ? 66 : 250, h = c.vertical ? 88 : 16;
        box(g, w, h);
        int i = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (mc.screen instanceof EditorScreen && stack.isEmpty())
                stack = new ItemStack(slot == EquipmentSlot.HEAD ? Items.DIAMOND_HELMET
                        : slot == EquipmentSlot.CHEST ? Items.DIAMOND_CHESTPLATE
                        : slot == EquipmentSlot.LEGS ? Items.DIAMOND_LEGGINGS
                        : slot == EquipmentSlot.FEET ? Items.DIAMOND_BOOTS : Items.DIAMOND_SWORD);
            int x = c.vertical ? 0 : i * 50, y = c.vertical ? i * 18 : 0;
            i++;
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            int max = stack.getMaxDamage(), left = max - stack.getDamageValue();
            float part = (float) left / max;
            int color = !c.colors ? textColor() : part > 0.5f ? 0xFF7CFC6A : part > 0.2f ? 0xFFFFE14D : 0xFFFF4D4D;
            g.renderItem(stack, x, y);
            g.fill(x + 19, y + 13, x + 45, y + 15, 0xFF3A3D45);
            g.fill(x + 19, y + 13, x + 19 + Math.round(26 * part), y + 15, color);
            str(g, mc.font, c.percent ? Math.round(part * 100) + "%" : String.valueOf(left), x + 19, y + 3, color);
        }
        return new int[]{w, h};
    }
}
