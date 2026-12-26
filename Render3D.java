package pl.pendzi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Rysuje kosmetyki na graczu i peta chodzącego za nim. */
class Render3D {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("pendzi", "white");
    private static boolean whiteReady;
    private static Vec3 pet, petBefore;
    private static float petYaw, walk;
    private static boolean moving;

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof AvatarRenderer) helper.register(new Layer((AvatarRenderer) entityRenderer));
        });
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(Render3D::drawPet);
    }

    private static class Layer extends RenderLayer<AvatarRenderState, PlayerModel> {
        Layer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                           float yRot, float xRot) {
            var player = Minecraft.getInstance().player;
            if (player == null || state.isInvisible || !state.skin.equals(player.getSkin())) return;
            PlayerModel model = getParentModel();
            ModelPart[] parts = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
            float time = state.ageInTicks;
            for (Models.Item item : Cosmetics3D.worn()) {
                for (int i = 0; i < parts.length; i++) {
                    int index = i;
                    var cubes = item.cubes().stream().filter(c -> Models.part(c, item.slot()) == index).toList();
                    if (cubes.isEmpty()) continue;
                    float[] pivot = Models.PIVOTS[i];
                    pose.pushPose();
                    parts[i].translateAndRotate(pose);
                    pose.translate(-pivot[0] / 16, -pivot[1] / 16, -pivot[2] / 16);
                    for (int anim = 0; anim <= Models.WING_R; anim++) {
                        int group = anim;
                        var some = cubes.stream().filter(c -> c.anim() == group).toList();
                        if (some.isEmpty()) continue;
                        pose.pushPose();
                        if (anim != Models.STILL) {
                            float side = anim == Models.WING_L ? 1 : -1;
                            float angle = PendziClient.config.wingFlap ? 24 + Mth.sin(time * 0.12f) * 16 : 18;
                            pose.translate(side / 16f, 0, 2.6f / 16);
                            pose.mulPose(Axis.YP.rotationDegrees(-side * angle));
                            pose.translate(-side / 16f, 0, -2.6f / 16);
                        }
                        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(white()), (entry, buffer) -> {
                            for (Models.Cube c : some) box(buffer, entry, c, light, -1, null);
                        });
                        pose.popPose();
                    }
                    pose.popPose();
                }
            }
        }
    }

    /** Biała tekstura, którą barwimy kolorem wierzchołków. */
    private static Identifier white() {
        if (!whiteReady) {
            NativeImage image = new NativeImage(4, 4, false);
            for (int x = 0; x < 4; x++)
                for (int y = 0; y < 4; y++) image.setPixel(x, y, 0xFFFFFFFF);
            Minecraft.getInstance().getTextureManager()
                    .register(WHITE, new DynamicTexture(() -> "pendzi_white", image));
            whiteReady = true;
        }
        return WHITE;
    }

    private static int shade(int color, float factor) {
        int r = Math.min(255, (int) ((color >> 16 & 255) * factor));
        int g = Math.min(255, (int) ((color >> 8 & 255) * factor));
        int b = Math.min(255, (int) ((color & 255) * factor));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Rogi ściany w kolejności: lewy górny, lewy dolny, prawy dolny, prawy górny. */
    private static void quad(VertexConsumer b, PoseStack.Pose entry, int argb, int light, float ny,
                             float[] p, float u0, float v0, float u1, float v1) {
        float[] u = {u0, u0, u1, u1}, v = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            b.addVertex(entry.pose(), p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).setColor(argb).setUv(u[i], v[i])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0, ny, 0);
    }

    /** Ściana z kafelkami o lekko różnych odcieniach, żeby pet wyglądał jak pikselowa tekstura. */
    private static void tiles(VertexConsumer b, PoseStack.Pose entry, int color, int light, float[] p, int seed) {
        int across = Math.max(1, Math.round(16 * Math.abs(p[9] - p[0]) + 16 * Math.abs(p[11] - p[2])));
        int down = Math.max(1, Math.round(16 * Math.abs(p[4] - p[1]) + 16 * Math.abs(p[5] - p[2])));
        for (int i = 0; i < across; i++)
            for (int j = 0; j < down; j++) {
                float a0 = (float) i / across, a1 = (float) (i + 1) / across;
                float d0 = (float) j / down, d1 = (float) (j + 1) / down;
                float[] q = new float[12];
                for (int k = 0; k < 3; k++) {
                    float top = p[9 + k] - p[k], side = p[3 + k] - p[k];
                    q[k] = p[k] + top * a0 + side * d0;
                    q[3 + k] = p[k] + top * a0 + side * d1;
                    q[6 + k] = p[k] + top * a1 + side * d1;
                    q[9 + k] = p[k] + top * a1 + side * d0;
                }
                int noise = Math.floorMod(seed * 31 + i * 17 + j * 53, 7);
                float factor = (1.08f - 0.2f * d0) * (0.94f + noise * 0.02f);
                quad(b, entry, shade(color, factor), light, 1, q, 0, 0, 1, 1);
            }
    }

    /** model == null: kosmetyk na graczu (y w dół). Inaczej pet (y w górę). */
    private static void box(VertexConsumer b, PoseStack.Pose entry, Models.Cube c, int light, int seed, Models.Item model) {
        float x = c.x() / 16, y = c.y() / 16, z = c.z() / 16;
        float X = x + c.w() / 16, Y = y + c.h() / 16, Z = z + c.d() / 16;
        boolean onPet = model != null;
        // w układzie gracza góra to mniejsze y
        float up = onPet ? Y : y, down = onPet ? y : Y;
        float[][] faces = {
                {x, up, Z, x, down, Z, X, down, Z, X, up, Z},
                {X, up, z, X, down, z, x, down, z, x, up, z},
                {x, up, z, x, down, z, x, down, Z, x, up, Z},
                {X, up, Z, X, down, Z, X, down, z, X, up, z},
                {x, up, z, x, up, Z, X, up, Z, X, up, z},
                {x, down, Z, x, down, z, X, down, z, X, down, Z}};
        float[] light3d = {0.92f, 0.82f, 0.72f, 0.72f, 1.05f, 0.55f};
        if (onPet && model.texture() != null) {
            float u = c.u(), v = c.v(), w = c.w(), h = c.h(), d = c.d(), tw = model.tw(), th = model.th();
            float[][] uv = {
                    {u + d, v + d, w, h}, {u + d + w + d, v + d, w, h}, {u, v + d, d, h},
                    {u + d + w, v + d, d, h}, {u + d, v, w, d}, {u + d + w, v, w, d}};
            for (int i = 0; i < 6; i++) {
                if (d == 0 && i > 1) break;
                float[] r = uv[i];
                quad(b, entry, shade(0xFFFFFFFF, Math.min(1f, light3d[i] + 0.08f)), light, 1, faces[i],
                        r[0] / tw, r[1] / th, (r[0] + r[2]) / tw, (r[1] + r[3]) / th);
            }
        } else
            for (int i = 0; i < 6; i++) {
                int color = shade(c.color(), light3d[i]);
                if (onPet) tiles(b, entry, color, light, faces[i], seed + i);
                else quad(b, entry, color, light, -1, faces[i], 0, 0, 1, 1);
            }
    }

    /** Pet idzie za graczem jak pies: rusza, gdy się oddalisz, i staje obok. */
    static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || !Models.PETS.containsKey(PendziClient.config.pet)) {
            pet = null;
            return;
        }
        if (pet == null || pet.distanceTo(p.position()) > 14) {
            pet = p.position();
            petBefore = pet;
            return;
        }
        petBefore = pet;
        double dx = p.getX() - pet.x, dz = p.getZ() - pet.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        moving = distance > 1.8;
        double speed = moving ? Math.min(0.45, (distance - 1.8) * 0.22) : 0;
        double y = p.onGround() || Math.abs(p.getY() - pet.y) > 2 ? Mth.lerp(0.35, pet.y, p.getY()) : pet.y;
        if (distance > 0.01) {
            pet = new Vec3(pet.x + dx / distance * speed, y, pet.z + dz / distance * speed);
            petYaw = Mth.rotLerp(0.4f, petYaw, (float) Math.toDegrees(Math.atan2(-dx, dz)));
        }
        if (moving) walk += (float) speed * 5;
    }

    private static void drawPet(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        Models.Item model = Models.PETS.get(PendziClient.config.pet);
        if (model == null || pet == null || mc.player == null || mc.player.isInvisible() || mc.player.isSpectator()) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float time = mc.player.tickCount + partial;
        Vec3 pos = petBefore.lerp(pet, partial);
        Vec3 camera = context.worldState().cameraRenderState.pos;
        boolean flying = model.id().equals("smok") || model.id().equals("duszek");
        double hover = flying ? 0.55 + Math.sin(time * 0.12) * 0.1 : 0;
        PoseStack pose = context.matrices();
        Identifier texture = model.texture() == null ? white() : Identifier.withDefaultNamespace(model.texture());
        VertexConsumer buffer = context.consumers().getBuffer(RenderTypes.entityCutoutNoCull(texture));
        pose.pushPose();
        pose.translate(pos.x - camera.x, pos.y - camera.y + hover, pos.z - camera.z);
        pose.mulPose(Axis.YP.rotationDegrees(-petYaw));
        pose.scale(model.scale(), model.scale(), model.scale());
        int seed = 0;
        for (Models.Cube c : model.cubes()) {
            pose.pushPose();
            float swing = moving ? Mth.sin(walk * 1.4f) * 32 : 0;
            switch (c.anim()) {
                case Models.LEG_A, Models.LEG_B -> {
                    float z = (c.z() + c.d() / 2) / 16;
                    float top = (c.y() + c.h()) / 16;
                    pose.translate(0, top, z);
                    pose.mulPose(Axis.XP.rotationDegrees(c.anim() == Models.LEG_A ? swing : -swing));
                    pose.translate(0, -top, -z);
                }
                case Models.TAIL -> {
                    pose.translate(0, 6 / 16f, -4.6f / 16);
                    pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time * (moving ? 0.6f : 0.25f)) * 25));
                    pose.translate(0, -6 / 16f, 4.6f / 16);
                }
                case Models.WING_L, Models.WING_R -> {
                    float side = c.anim() == Models.WING_L ? 1 : -1;
                    pose.translate(side * 2 / 16f, 6 / 16f, 0);
                    pose.mulPose(Axis.ZP.rotationDegrees(side * Mth.sin(time * 0.45f) * 30));
                    pose.translate(-side * 2 / 16f, -6 / 16f, 0);
                }
                default -> {}
            }
            box(buffer, pose.last(), c, 0xF000F0, seed += 7, model);
            pose.popPose();
        }
        pose.popPose();
    }
}
