package pl.pendzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
    /** Siedzisz na kozie. Widać to tylko u Ciebie, serwer widzi zwykłe chodzenie. */
    public static boolean riding;
    public static final double SEAT = 0.3; // o ile wyżej siedzisz (w blokach)
    private static int age, ram;
    private static boolean grounded = true;
    private static boolean useLocked; // jedno kliknięcie = jedno wsiadanie albo zsiadanie
    private static float ridePrev, rideNow;

    /** Kierunek kozy, płynnie między tickami. Ciało jeźdźca patrzy w tę samą stronę. */
    public static float rideYaw(float partialTick) {
        return Mth.rotLerp(partialTick, ridePrev, rideNow);
    }
    record Kind(String name, EntityType<?> type, Item egg, boolean flies) {}
    static final Map<String, Kind> ALL = new LinkedHashMap<>();

    private static void add(String id, String name, EntityType<?> type, Item egg, boolean flies) {
        ALL.put(id, new Kind(name, type, egg, flies));
    }

    static {
        add("wolf", "Piesek", EntityType.WOLF, Items.WOLF_SPAWN_EGG, false);
        add("cat", "Kotek", EntityType.CAT, Items.CAT_SPAWN_EGG, false);
        add("fox", "Lis", EntityType.FOX, Items.FOX_SPAWN_EGG, false);
        add("pig", "Świnka", EntityType.PIG, Items.PIG_SPAWN_EGG, false);
        add("cow", "Krówka", EntityType.COW, Items.COW_SPAWN_EGG, false);
        add("sheep", "Owieczka", EntityType.SHEEP, Items.SHEEP_SPAWN_EGG, false);
        add("chicken", "Kurka", EntityType.CHICKEN, Items.CHICKEN_SPAWN_EGG, false);
        add("rabbit", "Królik", EntityType.RABBIT, Items.RABBIT_SPAWN_EGG, false);
        add("panda", "Panda", EntityType.PANDA, Items.PANDA_SPAWN_EGG, false);
        add("goat", "Koza", EntityType.GOAT, Items.GOAT_SPAWN_EGG, false);
        add("turtle", "Żółw", EntityType.TURTLE, Items.TURTLE_SPAWN_EGG, false);
        add("frog", "Żabka", EntityType.FROG, Items.FROG_SPAWN_EGG, false);
        add("axolotl", "Aksolotl", EntityType.AXOLOTL, Items.AXOLOTL_SPAWN_EGG, false);
        add("warden", "Warden", EntityType.WARDEN, Items.WARDEN_SPAWN_EGG, false);
        add("creeper", "Creeper", EntityType.CREEPER, Items.CREEPER_SPAWN_EGG, false);
        add("enderman", "Enderman", EntityType.ENDERMAN, Items.ENDERMAN_SPAWN_EGG, false);
        add("zombie", "Zombie", EntityType.ZOMBIE, Items.ZOMBIE_SPAWN_EGG, false);
        add("skeleton", "Szkielet", EntityType.SKELETON, Items.SKELETON_SPAWN_EGG, false);
        add("iron_golem", "Golem", EntityType.IRON_GOLEM, Items.IRON_GOLEM_SPAWN_EGG, false);
        add("snow_golem", "Bałwanek", EntityType.SNOW_GOLEM, Items.SNOW_GOLEM_SPAWN_EGG, false);
        add("slime", "Slime", EntityType.SLIME, Items.SLIME_SPAWN_EGG, false);
        add("bee", "Pszczółka", EntityType.BEE, Items.BEE_SPAWN_EGG, true);
        add("allay", "Allay", EntityType.ALLAY, Items.ALLAY_SPAWN_EGG, true);
        add("parrot", "Papuga", EntityType.PARROT, Items.PARROT_SPAWN_EGG, true);
    }

    private static final Random RANDOM = new Random();
    private static LivingEntity pet;
    private static String kind = "", shownName = "";
    private static Vec3 goal;
    private static double fall;
    private static float yaw;
    private static int think;
    private static boolean following;
    // rozglądanie: głowa rusza się niezależnie od tułowia, jak u zwykłych mobów
    private static float headYaw, pitch, lookYaw, lookPitch;
    private static int lookTime;
    private static boolean watching;
    private static final double SCALE = 0.8; // 20% mniejsze od zwykłych

    private static void remove() {
        riding = false;
        ram = 0;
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
            if (scale != null) scale.setBaseValue(SCALE);
            pet.refreshDimensions();
            teleport(p.position(), p.getYRot());
            mc.level.addEntity(pet);
        }
        String name = (c.petName.isBlank() ? wanted.name() : c.petName) + " §7[" + mc.getUser().getName() + "]";
        if (kind.equals("goat")) name = "§6✦ §e" + name + " §6✦";
        if (!name.equals(shownName)) {
            shownName = name;
            pet.setCustomName(Component.literal(name));
            pet.setCustomNameVisible(true);
        }
        if (!mc.options.keyUse.isDown()) useLocked = false;
        if (riding && (!kind.equals("goat") || !canRide(p))) riding = false;
        pet.setCustomNameVisible(!riding);
        if (riding) ride(mc);
        else move(mc, wanted);
        if (kind.equals("goat")) magic(mc);
    }

    /** Magiczna koza: aureola, tęczowy ślad, iskry z rogów, błysk po skoku i taran. Tylko efekty. */
    private static void magic(Minecraft mc) {
        var level = mc.level;
        var p = mc.player;
        age++;
        double x = pet.getX(), y = pet.getY(), z = pet.getZ();
        double turn = Math.toRadians(riding ? rideNow : yaw), fx = -Math.sin(turn), fz = Math.cos(turn);
        double hx = x + fx * 0.65, hz = z + fz * 0.65; // nad głową

        // złota aureola kręci się nad rogami
        for (int i = 0; i < 2; i++) {
            double a = age * 0.25 + i * Math.PI;
            level.addParticle(new DustParticleOptions(0xFFD54A, 0.6f),
                    hx + Math.cos(a) * 0.28, y + 1.35, hz + Math.sin(a) * 0.28, 0, 0, 0);
        }
        // tęczowy ślad, gdy biegnie
        if (Math.hypot(x - pet.xo, z - pet.zo) > 0.03)
            for (int i = 0; i < 3; i++) {
                int color = Mth.hsvToRgb((age * 0.03f + i * 0.08f) % 1f, 0.8f, 1f);
                level.addParticle(new DustParticleOptions(color, 1.1f),
                        x - fx * 0.6 + (RANDOM.nextDouble() - 0.5) * 0.4, y + 0.2 + i * 0.22,
                        z - fz * 0.6 + (RANDOM.nextDouble() - 0.5) * 0.4, 0, 0, 0);
            }
        if (age % 8 == 0)
            level.addParticle(ParticleTypes.END_ROD, hx + (RANDOM.nextDouble() - 0.5) * 0.4, y + 1.1,
                    hz + (RANDOM.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
        // pierścień iskier po wylądowaniu
        boolean ground = riding ? p.onGround() : pet.onGround();
        if (ground && !grounded)
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                level.addParticle(ParticleTypes.END_ROD, x, y + 0.1, z, Math.cos(a) * 0.12, 0.01, Math.sin(a) * 0.12);
            }
        grounded = ground;
        // taran: gdy machniesz ręką na kozie, pochyla łeb (bez obrażeń)
        if (riding && p.swinging && ram == 0) {
            ram = 16;
            pet.handleEntityEvent((byte) 58);
        }
        if (ram > 0) {
            ram--;
            for (int i = 0; i < 3; i++)
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, hx + fx * 0.3, y + 0.6, hz + fz * 0.3,
                        fx * 0.5 + RANDOM.nextDouble() - 0.5, RANDOM.nextDouble() * 0.5, fz * 0.5 + RANDOM.nextDouble() - 0.5);
            if (ram == 0) pet.handleEntityEvent((byte) 59);
        }
    }

    /** Wołane przy każdym prawym kliku. true = klik zużyty na kozę (nie stawia bloku). */
    public static boolean click(Minecraft mc) {
        var p = mc.player;
        if (p == null || pet == null || !kind.equals("goat") || !mc.options.keyShift.isDown()) return false;
        if (!riding) {
            if (!canRide(p)) return false;
            // peta nie da się kliknąć zwykłym celownikiem, więc sami sprawdzamy, czy na niego patrzysz
            Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(4));
            if (pet.getBoundingBox().inflate(0.25).clip(eye, end).isEmpty()) return false;
        }
        if (useLocked) return true; // przycisk dalej trzymany
        useLocked = true;
        riding = !riding;
        if (riding) {
            ridePrev = rideNow = p.getYRot();
            p.displayClientMessage(Component.literal("Jedziesz na kozie! Shift + prawy klik, żeby zsiąść"), true);
        }
        return true;
    }

    private static boolean canRide(net.minecraft.world.entity.player.Player p) {
        return p.isAlive() && !p.isPassenger() && !p.isSwimming() && !p.isFallFlying() && !p.isSleeping();
    }

    private static void ride(Minecraft mc) {
        var p = mc.player;
        // bez sprintu: prędkość jak przy zwykłym chodzeniu
        mc.options.keySprint.setDown(false);
        p.setSprinting(false);
        double step = Math.hypot(p.getX() - pet.getX(), p.getZ() - pet.getZ());
        pet.setOldPosAndRot();
        pet.setPos(p.getX(), p.getY(), p.getZ());
        // koza płynnie skręca tam, gdzie patrzysz
        ridePrev = rideNow;
        rideNow = Mth.rotLerp(0.45f, rideNow, p.getYRot());
        yaw = rideNow;
        headYaw = yaw + Mth.clamp(Mth.wrapDegrees(p.getYRot() - yaw), -40f, 40f);
        pitch = 0;
        goal = null;
        fall = 0;
        following = false;
        pet.setYRot(yaw);
        pet.setXRot(pitch);
        pet.setYBodyRot(yaw);
        pet.setYHeadRot(headYaw);
        pet.walkAnimation.update((float) Math.min(1.0, step * 4), 0.4f, 1f);
    }

    private static void teleport(Vec3 player, float facing) {
        // pojawia się za graczem, z boku
        double angle = Math.toRadians(facing + 140);
        pet.setPos(player.x - Math.sin(angle) * 1.5, player.y + 0.1, player.z + Math.cos(angle) * 1.5);
        pet.setOldPosAndRot();
        goal = null;
        fall = 0;
        yaw = headYaw = facing;
        pitch = lookPitch = 0;
        lookYaw = facing;
        watching = false;
        lookTime = 0;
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
            if (distance > (following ? 2.0 + pet.getBbWidth() / 2 : 0.4)) {
                speed = following ? Math.min(p.isSprinting() ? 0.36 : 0.26, 0.08 + distance * 0.03) : 0.09;
                dx = gx / distance * speed;
                dz = gz / distance * speed;
                yaw = Mth.rotLerp(0.35f, yaw, (float) Math.toDegrees(Math.atan2(-gx, gz)));
            } else if (!following) goal = null;
        }
        if (wanted.flies()) fall = Mth.clamp((p.getY() + 1.2 - pet.getY()) * 0.12, -0.25, 0.25);
        else {
            fall = Math.max(-1.0, fall - 0.08);
            if (pet.isInWater()) fall = 0.08;
        }
        pet.setOldPosAndRot();
        pet.move(MoverType.SELF, new Vec3(dx, fall, dz));
        if (!wanted.flies() && pet.onGround()) fall = 0;
        if (!wanted.flies() && speed > 0 && pet.horizontalCollision && pet.onGround()) fall = 0.5; // ok. 1,3 bloku w górę

        look(p, speed > 0);
        pet.setYRot(yaw);
        pet.setXRot(pitch);
        pet.setYBodyRot(yaw);
        pet.setYHeadRot(headYaw);
        pet.walkAnimation.update((float) Math.min(1.0, speed * 6), 0.4f, 1f);
    }

    /** Co chwilę: patrzy na gracza, w bok albo przed siebie. Gdy stoi, czasem się obraca. */
    private static void look(Entity p, boolean walking) {
        if (--lookTime <= 0) {
            lookTime = 30 + RANDOM.nextInt(70);
            int choice = RANDOM.nextInt(4);
            watching = choice == 0;
            lookYaw = choice == 1 ? yaw + RANDOM.nextInt(141) - 70 : yaw;
            lookPitch = choice == 1 ? RANDOM.nextInt(41) - 20 : 0;
            if (choice == 2 && !walking) lookYaw = yaw + RANDOM.nextInt(361) - 180;
        }
        float targetYaw = walking ? yaw : lookYaw, targetPitch = lookPitch;
        if (watching) {
            double x = p.getX() - pet.getX(), z = p.getZ() - pet.getZ();
            targetYaw = (float) Math.toDegrees(Math.atan2(-x, z));
            targetPitch = (float) -Math.toDegrees(Math.atan2(p.getEyeY() - pet.getEyeY(), Math.hypot(x, z)));
        }
        // w marszu patrzy przed siebie, na gracza tylko zerka
        if (walking) targetYaw = yaw + Mth.clamp(Mth.wrapDegrees(targetYaw - yaw), -40f, 40f);
        headYaw = Mth.rotLerp(0.25f, headYaw, targetYaw);
        pitch = Mth.lerp(0.25f, pitch, Mth.clamp(targetPitch, -35f, 35f));
        // tułów dokręca się za głową
        float diff = Mth.wrapDegrees(headYaw - yaw);
        if (!walking && Math.abs(diff) > 45) yaw += (diff - Math.copySign(45, diff)) * 0.3f;
        headYaw = yaw + Mth.clamp(Mth.wrapDegrees(headYaw - yaw), -70f, 70f);
    }
}
