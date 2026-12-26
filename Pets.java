package pl.pendzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** Pety: prawdziwe moby z gry, istniejące tylko u Ciebie. Chodzą po blokach jak pies. */
public class Pets {
    public static final int ID = -424242;
    record Kind(String name, EntityType<?> type, Item egg, double height, boolean flies) {}
    static final Map<String, Kind> ALL = new LinkedHashMap<>();

    private static void add(String id, String name, EntityType<?> type, Item egg, double height, boolean flies) {
        ALL.put(id, new Kind(name, type, egg, height, flies));
    }

    static {
        add("wolf", "Piesek", EntityType.WOLF, Items.WOLF_SPAWN_EGG, 0.55, false);
        add("cat", "Kotek", EntityType.CAT, Items.CAT_SPAWN_EGG, 0.45, false);
        add("fox", "Lis", EntityType.FOX, Items.FOX_SPAWN_EGG, 0.45, false);
        add("pig", "Świnka", EntityType.PIG, Items.PIG_SPAWN_EGG, 0.55, false);
        add("cow", "Krówka", EntityType.COW, Items.COW_SPAWN_EGG, 0.7, false);
        add("sheep", "Owieczka", EntityType.SHEEP, Items.SHEEP_SPAWN_EGG, 0.65, false);
        add("chicken", "Kurka", EntityType.CHICKEN, Items.CHICKEN_SPAWN_EGG, 0.45, false);
        add("rabbit", "Królik", EntityType.RABBIT, Items.RABBIT_SPAWN_EGG, 0.4, false);
        add("panda", "Panda", EntityType.PANDA, Items.PANDA_SPAWN_EGG, 0.65, false);
        add("goat", "Koza", EntityType.GOAT, Items.GOAT_SPAWN_EGG, 0.65, false);
        add("turtle", "Żółw", EntityType.TURTLE, Items.TURTLE_SPAWN_EGG, 0.3, false);
        add("frog", "Żabka", EntityType.FROG, Items.FROG_SPAWN_EGG, 0.35, false);
        add("axolotl", "Aksolotl", EntityType.AXOLOTL, Items.AXOLOTL_SPAWN_EGG, 0.3, false);
        add("warden", "Warden", EntityType.WARDEN, Items.WARDEN_SPAWN_EGG, 0.8, false);
        add("creeper", "Creeper", EntityType.CREEPER, Items.CREEPER_SPAWN_EGG, 0.65, false);
        add("enderman", "Enderman", EntityType.ENDERMAN, Items.ENDERMAN_SPAWN_EGG, 0.9, false);
        add("zombie", "Zombie", EntityType.ZOMBIE, Items.ZOMBIE_SPAWN_EGG, 0.7, false);
        add("skeleton", "Szkielet", EntityType.SKELETON, Items.SKELETON_SPAWN_EGG, 0.7, false);
        add("iron_golem", "Golem", EntityType.IRON_GOLEM, Items.IRON_GOLEM_SPAWN_EGG, 0.85, false);
        add("snow_golem", "Bałwanek", EntityType.SNOW_GOLEM, Items.SNOW_GOLEM_SPAWN_EGG, 0.7, false);
        add("slime", "Slime", EntityType.SLIME, Items.SLIME_SPAWN_EGG, 0.45, false);
        add("bee", "Pszczółka", EntityType.BEE, Items.BEE_SPAWN_EGG, 0.35, true);
        add("allay", "Allay", EntityType.ALLAY, Items.ALLAY_SPAWN_EGG, 0.4, true);
        add("parrot", "Papuga", EntityType.PARROT, Items.PARROT_SPAWN_EGG, 0.45, true);
    }

    private static final Random RANDOM = new Random();
    private static LivingEntity pet;
    private static String kind = "", shownName = "";
    private static Vec3 goal;
    private static double fall;
    private static float yaw;
    private static int think;
    private static boolean following;

    private static void remove() {
        if (pet != null && pet.level() instanceof net.minecraft.client.multiplayer.ClientLevel level)
            level.removeEntity(ID, Entity.RemovalReason.DISCARDED);
        pet = null;
    }

    static void tick(Minecraft mc) {
        Config c = PendziClient.config;
        Kind wanted = ALL.get(c.pet);
        var p = mc.player;
        if (mc.level == null || p == null || wanted == null || p.isSpectator()) {
            remove();
            return;
        }
        if (mc.isPaused()) return;
        if (pet == null || pet.isRemoved() || pet.level() != mc.level || !kind.equals(c.pet)) {
            remove();
            if (!(wanted.type().create(mc.level, EntitySpawnReason.LOAD) instanceof LivingEntity spawned)) return;
            pet = spawned;
            kind = c.pet;
            shownName = "";
            pet.setId(ID);
            pet.setSilent(true);
            var scale = pet.getAttribute(Attributes.SCALE);
            if (scale != null) scale.setBaseValue(Math.min(1.0, wanted.height() / Math.max(0.1, pet.getBbHeight())));
            teleport(p.position(), p.getYRot());
            mc.level.addEntity(pet);
        }
        String name = (c.petName.isBlank() ? wanted.name() : c.petName) + " §7[" + mc.getUser().getName() + "]";
        if (!name.equals(shownName)) {
            shownName = name;
            pet.setCustomName(Component.literal(name));
            pet.setCustomNameVisible(true);
        }
        move(mc, wanted);
    }

    private static void teleport(Vec3 player, float facing) {
        // pojawia się za graczem, z boku
        double angle = Math.toRadians(facing + 140);
        pet.setPos(player.x - Math.sin(angle) * 1.5, player.y + 0.1, player.z + Math.cos(angle) * 1.5);
        pet.setOldPosAndRot();
        goal = null;
        fall = 0;
    }

    private static void move(Minecraft mc, Kind wanted) {
        var p = mc.player;
        double toPlayer = pet.position().distanceTo(p.position());
        if (toPlayer > 16 || pet.getY() < p.getY() - 10) teleport(p.position(), p.getYRot());
        // jak pies: rusza za Tobą dopiero, gdy odejdziesz, a czasem sam sobie pospaceruje
        double flat = Math.hypot(p.getX() - pet.getX(), p.getZ() - pet.getZ());
        if (flat > 6) following = true;
        if (flat < 2.5) following = false;
        if (following) goal = p.position();
        else if (--think <= 0) {
            think = 40 + RANDOM.nextInt(100);
            if (RANDOM.nextInt(3) == 0) goal = null;
            else {
                // częściej w polu widzenia gracza
                double angle = Math.toRadians(p.getYRot() + RANDOM.nextInt(150) - 75);
                double reach = 2 + RANDOM.nextDouble() * 3;
                goal = p.position().add(-Math.sin(angle) * reach, 0, Math.cos(angle) * reach);
            }
        }
        double dx = 0, dz = 0, speed = 0;
        if (goal != null) {
            double gx = goal.x - pet.getX(), gz = goal.z - pet.getZ(), distance = Math.hypot(gx, gz);
            if (distance > (following ? 2.0 : 0.4)) {
                speed = following ? Math.min(p.isSprinting() ? 0.36 : 0.26, 0.08 + distance * 0.03) : 0.09;
                dx = gx / distance * speed;
                dz = gz / distance * speed;
                yaw = Mth.rotLerp(0.35f, yaw, (float) Math.toDegrees(Math.atan2(-gx, gz)));
            } else if (!following) goal = null;
        }
        if (speed == 0)
            yaw = Mth.rotLerp(0.1f, yaw, (float) Math.toDegrees(Math.atan2(-(p.getX() - pet.getX()), p.getZ() - pet.getZ())));

        if (wanted.flies()) fall = Mth.clamp((p.getY() + 1.2 - pet.getY()) * 0.12, -0.25, 0.25);
        else {
            fall = Math.max(-1.0, fall - 0.08);
            if (pet.isInWater()) fall = 0.08;
        }
        pet.setOldPosAndRot();
        pet.move(MoverType.SELF, new Vec3(dx, fall, dz));
        if (!wanted.flies() && pet.onGround()) fall = 0;
        if (!wanted.flies() && speed > 0 && pet.horizontalCollision && pet.onGround()) fall = 0.42;

        pet.setYRot(yaw);
        pet.setYBodyRot(yaw);
        pet.setYHeadRot(yaw);
        pet.walkAnimation.update((float) Math.min(1.0, speed * 6), 0.4f, 1f);
    }
}
