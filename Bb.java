package pl.pendzi.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Kosmetyk z modelu Blockbencha (dane w BbData). */
class Bb {
    /** p: lewy górny, lewy dolny, prawy dolny, prawy górny (w pikselach, układ modelu gracza). */
    record Quad(int part, int side, float[] p, float[] uv, float shade) {}

    private static final Map<String, Bb> CACHE = new HashMap<>();
    private static final String[] FACES = {"north", "south", "east", "west", "up", "down"};
    private static final float[] SHADES = {0.95f, 0.95f, 0.85f, 0.85f, 1f, 0.65f};

    final List<Quad> quads = new ArrayList<>();
    Identifier texture;
    int tw, th;

    /** null, gdy nie ma modelu: wtedy rysujemy stare klocki. */
    static Bb get(String id) {
        if (!CACHE.containsKey(id)) CACHE.put(id, load(id));
        return CACHE.get(id);
    }

    private static Bb load(String id) {
        try {
            JsonObject json = BbData.get(id);
            if (json == null) return null;
            Bb m = new Bb();
            m.tw = json.getAsJsonObject("resolution").get("width").getAsInt();
            m.th = json.getAsJsonObject("resolution").get("height").getAsInt();

            Map<String, String> names = new HashMap<>(), groupOf = new HashMap<>();
            if (json.has("groups"))
                for (JsonElement g : json.getAsJsonArray("groups"))
                    names.put(g.getAsJsonObject().get("uuid").getAsString(), g.getAsJsonObject().get("name").getAsString());
            for (JsonElement o : json.getAsJsonArray("outliner")) {
                if (!o.isJsonObject()) continue;
                JsonObject g = o.getAsJsonObject();
                String name = g.has("name") ? g.get("name").getAsString() : names.get(g.get("uuid").getAsString());
                for (JsonElement child : g.getAsJsonArray("children"))
                    if (child.isJsonPrimitive()) groupOf.put(child.getAsString(), name);
            }

            for (JsonElement el : json.getAsJsonArray("elements")) {
                JsonObject e = el.getAsJsonObject();
                String group = groupOf.getOrDefault(e.get("uuid").getAsString(), "tulow");
                int part = switch (group) {
                    case "glowa" -> Models.HEAD;
                    case "reka_p" -> Models.ARM_R;
                    case "reka_l" -> Models.ARM_L;
                    case "noga_p" -> Models.LEG_R;
                    case "noga_l" -> Models.LEG_L;
                    default -> Models.BODY;
                };
                int side = group.equals("skrzydlo_l") ? 1 : group.equals("skrzydlo_p") ? -1 : 0;
                float[] a = new float[3], b = new float[3];
                for (int k = 0; k < 3; k++) {
                    a[k] = e.getAsJsonArray("from").get(k).getAsFloat();
                    b[k] = e.getAsJsonArray("to").get(k).getAsFloat();
                }
                float x = a[0], y = a[1], z = a[2], X = b[0], Y = b[1], Z = b[2];
                float[][] corners = {
                        {X, Y, z, X, y, z, x, y, z, x, Y, z},
                        {x, Y, Z, x, y, Z, X, y, Z, X, Y, Z},
                        {X, Y, Z, X, y, Z, X, y, z, X, Y, z},
                        {x, Y, z, x, y, z, x, y, Z, x, Y, Z},
                        {x, Y, z, x, Y, Z, X, Y, Z, X, Y, z},
                        {x, y, Z, x, y, z, X, y, z, X, y, Z}};
                // element ustawiony po skosie (rotation + origin z Blockbencha)
                if (e.has("rotation")) {
                    var turn = e.getAsJsonArray("rotation");
                    var origin = e.getAsJsonArray("origin");
                    for (float[] p : corners)
                        for (int k = 0; k < 12; k += 3)
                            for (int axis = 0; axis < 3; axis++) {
                                int u = (axis + 1) % 3, v = (axis + 2) % 3;
                                double angle = Math.toRadians(turn.get(axis).getAsDouble());
                                double du = p[k + u] - origin.get(u).getAsDouble(), dv = p[k + v] - origin.get(v).getAsDouble();
                                p[k + u] = (float) (origin.get(u).getAsDouble() + du * Math.cos(angle) - dv * Math.sin(angle));
                                p[k + v] = (float) (origin.get(v).getAsDouble() + du * Math.sin(angle) + dv * Math.cos(angle));
                            }
                }
                JsonObject faces = e.getAsJsonObject("faces");
                for (int i = 0; i < 6; i++) {
                    JsonObject f = faces.getAsJsonObject(FACES[i]);
                    if (f == null || !f.has("texture") || f.get("texture").isJsonNull()) continue;
                    float[] p = corners[i];
                    for (int k = 0; k < 12; k += 3) {
                        p[k] = -p[k];
                        p[k + 1] = 24 - p[k + 1];
                    }
                    float[] uv = new float[4];
                    for (int k = 0; k < 4; k++) uv[k] = f.getAsJsonArray("uv").get(k).getAsFloat();
                    m.quads.add(new Quad(part, side, p, uv, SHADES[i]));
                }
            }

            String source = json.getAsJsonArray("textures").get(0).getAsJsonObject().get("source").getAsString();
            byte[] png = Base64.getDecoder().decode(source.substring(source.indexOf(',') + 1));
            NativeImage image = NativeImage.read(new ByteArrayInputStream(png));
            m.texture = Identifier.fromNamespaceAndPath("pendzi", "bb/" + id);
            Minecraft.getInstance().getTextureManager()
                    .register(m.texture, new DynamicTexture(() -> "pendzi_bb_" + id, image));
            return m;
        } catch (Exception e) {
            System.err.println("[Pendzi] Zły model " + id + ": " + e);
            return null;
        }
    }

    /** Punkt ściany po machnięciu skrzydłem (dla zwykłych klocków side == 0). */
    static float[] corner(Quad q, int i, float angle) {
        float x = q.p()[i * 3], y = q.p()[i * 3 + 1], z = q.p()[i * 3 + 2];
        if (q.side() != 0) {
            double turn = Math.toRadians(q.side() * angle);
            float dx = x - q.side(), dz = z - 2.6f;
            x = q.side() + dx * (float) Math.cos(turn) - dz * (float) Math.sin(turn);
            z = 2.6f + dx * (float) Math.sin(turn) + dz * (float) Math.cos(turn);
        }
        return new float[]{x, y, z};
    }

    void render(PoseStack pose, SubmitNodeCollector collector, int light, ModelPart[] parts, float angle) {
        for (int i = 0; i < parts.length; i++) {
            int part = i;
            List<Quad> some = quads.stream().filter(q -> q.part() == part).toList();
            if (some.isEmpty()) continue;
            float[] pivot = Models.PIVOTS[i];
            pose.pushPose();
            parts[i].translateAndRotate(pose);
            pose.translate(-pivot[0] / 16, -pivot[1] / 16, -pivot[2] / 16);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(texture), (entry, buffer) -> {
                for (Quad q : some) {
                    int s = (int) (255 * q.shade());
                    int color = 0xFF000000 | s << 16 | s << 8 | s;
                    float[] uv = q.uv();
                    for (int k = 0; k < 4; k++) {
                        float[] c = corner(q, k, angle);
                        buffer.addVertex(entry.pose(), c[0] / 16, c[1] / 16, c[2] / 16).setColor(color)
                                .setUv(uv[k < 2 ? 0 : 2] / tw, uv[k == 1 || k == 2 ? 3 : 1] / th)
                                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0, -1, 0);
                    }
                }
            });
            pose.popPose();
        }
    }
}
