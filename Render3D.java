package pl.pendzi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import org.joml.Matrix4f;

/** Rysuje kosmetyki na graczu i peta chodzącego za nim. */
class Render3D {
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
                    if (item.slot().equals("head") && item.id().equals("aureola"))
                        pose.translate(0, Mth.sin(time * 0.08f) * 0.03f, 0);
                    for (int anim = 0; anim <= Models.WING_R; anim++) {
                        int group = anim;
                        var some = cubes.stream().filter(c -> c.anim() == group).toList();
                        if (some.isEmpty()) continue;
                        pose.pushPose();
                        if (anim != Models.STILL) {
                            float side = anim == Models.WING_L ? 1 : -1;
                            float angle = 24 + Mth.sin(time * 0.12f) * 16;
                            pose.translate(side / 16f, 0, 2.6f / 16);
                            pose.mulPose(Axis.YP.rotationDegrees(-side * angle));
                            pose.translate(-side / 16f, 0, -2.6f / 16);
                        }
                        collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (entry, buffer) -> {
                            for (Models.Cube c : some) box(buffer, entry.pose(), c);
                        });
                        pose.popPose();
                    }
                    pose.popPose();
                }
            }
        }
    }

    private static void face(VertexConsumer b, Matrix4f m, int color, float shade, float... v) {
        int r = (int) ((color >> 16 & 255) * shade), g = (int) ((color >> 8 & 255) * shade), bl = (int) ((color & 255) * shade);
        int argb = 0xFF000000 | r << 16 | g << 8 | bl;
        for (int i = 0; i < 4; i++) b.addVertex(m, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(argb);
        // druga strona, żeby ściana nie znikała
        for (int i = 3; i >= 0; i--) b.addVertex(m, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(argb);
    }

    private static void box(VertexConsumer b, Matrix4f m, Models.Cube c) {
        float x = c.x() / 16, y = c.y() / 16, z = c.z() / 16;
        float X = x + c.w() / 16, Y = y + c.h() / 16, Z = z + c.d() / 16;
        int color = c.color();
        face(b, m, color, 1f, x, y, z, X, y, z, X, y, Z, x, y, Z);
        face(b, m, color, 0.62f, x, Y, z, x, Y, Z, X, Y, Z, X, Y, z);
        face(b, m, color, 0.86f, x, y, z, x, Y, z, X, Y, z, X, y, z);
        face(b, m, color, 0.82f, x, y, Z, X, y, Z, X, Y, Z, x, Y, Z);
        face(b, m, color, 0.72f, x, y, z, x, y, Z, x, Y, Z, x, Y, z);
        face(b, m, color, 0.72f, X, y, z, X, Y, z, X, Y, Z, X, y, Z);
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
        VertexConsumer buffer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
        pose.pushPose();
        pose.translate(pos.x - camera.x, pos.y - camera.y + hover, pos.z - camera.z);
        pose.mulPose(Axis.YP.rotationDegrees(-petYaw));
        for (Models.Cube c : model.cubes()) {
            pose.pushPose();
            float swing = moving ? Mth.sin(walk * 1.4f) * 32 : 0;
            switch (c.anim()) {
                case Models.LEG_A, Models.LEG_B -> {
                    float z = (c.z() + c.d() / 2) / 16;
                    pose.translate(0, 3 / 16f, z);
                    pose.mulPose(Axis.XP.rotationDegrees(c.anim() == Models.LEG_A ? swing : -swing));
                    pose.translate(0, -3 / 16f, -z);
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
            box(buffer, pose.last().pose(), c);
            pose.popPose();
        }
        pose.popPose();
    }
}
