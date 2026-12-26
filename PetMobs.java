package pl.pendzi.client;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Pety jako moby z gry, widoczne tylko u Ciebie, z Twoim nickiem nad głową. */
public class PetMobs {
    public record Pet(String name, EntityType<? extends Mob> type) {}

    public static final Map<String, Pet> TYPES = new LinkedHashMap<>();

    static {
        add("kurczak", "Kurczak", EntityType.CHICKEN);
        add("swinka", "Świnka", EntityType.PIG);
        add("krowa", "Krowa", EntityType.COW);
        add("owca", "Owca", EntityType.SHEEP);
        add("piesek", "Wilk", EntityType.WOLF);
        add("kotek", "Kot", EntityType.CAT);
        add("lis", "Lis", EntityType.FOX);
        add("krolik", "Królik", EntityType.RABBIT);
        add("panda", "Panda", EntityType.PANDA);
        add("aksolotl", "Aksolotl", EntityType.AXOLOTL);
        add("zabka", "Żaba", EntityType.FROG);
        add("pszczola", "Pszczoła", EntityType.BEE);
    }

    private static void add(String id, String name, EntityType<? extends Mob> type) {
        TYPES.put(id, new Pet(name, type));
    }

    private static Mob mob;
    private static String current;

    public static boolean isPet(Entity entity) {
        return entity == mob;
    }

    /** Wywoływane co tick. pos == null usuwa peta. */
    static void update(Minecraft mc, Vec3 pos, float yaw) {
        ClientLevel level = mc.level;
        String id = PendziClient.config.pet;
        Pet pet = TYPES.get(id);
        if (level == null || mc.player == null || pet == null || pos == null
                || mc.player.isSpectator() || mc.player.isInvisible()) {
            remove();
            return;
        }
        if (mob == null || mob.level() != level || mob.isRemoved() || !id.equals(current)) {
            remove();
            Mob created = pet.type().create(level, EntitySpawnReason.COMMAND);
            if (created == null) return;
            created.setId(-774411); // ujemne ID nie koliduje z bytami z serwera
            created.setSilent(true);
            created.setNoGravity(true);
            created.noPhysics = true;       // nie popycha gracza
            created.blocksBuilding = false; // nie blokuje stawiania bloków
            created.setCustomName(Component.literal(mc.player.getScoreboardName()));
            created.setCustomNameVisible(true);
            created.snapTo(pos.x, pos.y, pos.z, yaw, 0);
            mob = created;
            current = id;
            level.addEntity(created);
        }
        double dx = pos.x - mob.getX(), dz = pos.z - mob.getZ();
        mob.setOldPosAndRot();
        mob.setPos(pos.x, pos.y, pos.z);
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        // ruch nóg
        mob.walkAnimation.update((float) Math.min(1, Math.sqrt(dx * dx + dz * dz) * 4), 0.4f, 1f);
    }

    private static void remove() {
        if (mob != null && mob.level() instanceof ClientLevel level)
            level.removeEntity(mob.getId(), Entity.RemovalReason.DISCARDED);
        mob = null;
        current = null;
    }
}
