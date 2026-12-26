package pl.pendzi.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Wczytuje assets/pendzi/bbmodels/<id>.bbmodel. Obroty elementów i UV są pomijane. */
class Bb {
    /** Rogi: lewy górny, lewy dolny, prawy dolny, prawy górny, w układzie modelu gracza (y w dół). */
    record Quad(int part, int anim, float[][] corners, float u0, float v0, float u1, float v1) {}

    private static final Map<String, Bb> CACHE = new HashMap<>();
    final List<Quad> quads = new ArrayList<>();
    Identifier texture;
    int width, height;

    /** null, gdy nie ma modelu albo jest zepsuty: wtedy rysujemy stare klocki. */
    static Bb get(String id) {
        if (!CACHE.containsKey(id)) CACHE.put(id, load(id));
        return CACHE.get(id);
    }

    private static Bb load(String id) {
        try (var in = Bb.class.getResourceAsStream("/assets/pendzi/bbmodels/" + id + ".bbmodel")) {
            if (in == null) return null;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Bb bb = new Bb();
            JsonObject tex = root.getAsJsonArray("textures").get(0).getAsJsonObject();
            String source = tex.get("source").getAsString();
            NativeImage image = NativeImage.read(new ByteArrayInputStream(
                    Base64.getDecoder().decode(source.substring(source.indexOf(',') + 1))));
            bb.width = image.getWidth();
            bb.height = image.getHeight();
            JsonObject size = tex.has("uv_width") ? tex : root.getAsJsonObject("resolution");
            float sx = bb.width / size.get(tex.has("uv_width") ? "uv_width" : "width").getAsFloat();
            float sy = bb.height / size.get(tex.has("uv_width") ? "uv_height" : "height").getAsFloat();

            // Blockbench 5 trzyma nazwy grup osobno w "groups"
            Map<String, String> names = new HashMap<>(), groupOf = new HashMap<>();
            if (root.has("groups"))
                for (JsonElement g : root.getAsJsonArray("groups"))
                    names.put(g.getAsJsonObject().get("uuid").getAsString(), g.getAsJsonObject().get("name").getAsString());
            for (JsonElement node : root.getAsJsonArray("outliner")) walk(node, "tulow", names, groupOf);

            for (JsonElement e : root.getAsJsonArray("elements")) {
                JsonObject cube = e.getAsJsonObject();
                if (cube.has("from")) bb.add(cube, groupOf.getOrDefault(cube.get("uuid").getAsString(), "tulow"), sx, sy);
            }
            bb.texture = Identifier.fromNamespaceAndPath("pendzi", "bb/" + id);
            Minecraft.getInstance().getTextureManager()
                    .register(bb.texture, new DynamicTexture(() -> "pendzi_bb_" + id, image));
            return bb;
        } catch (Exception e) {
            System.err.println("[Pendzi] Zły model " + id + ": " + e);
            return null;
        }
    }

    private static void walk(JsonElement node, String group, Map<String, String> names, Map<String, String> groupOf) {
        if (!node.isJsonObject()) {
            groupOf.put(node.getAsString(), group);
            return;
        }
        JsonObject o = node.getAsJsonObject();
        String name = o.has("name") ? o.get("name").getAsString() : names.getOrDefault(o.get("uuid").getAsString(), group);
        for (JsonElement child : o.getAsJsonArray("children")) walk(child, name, names, groupOf);
    }

    private void add(JsonObject cube, String group, float sx, float sy) {
        int part = switch (group) {
            case "glowa" -> Models.HEAD;
            case "reka_p" -> Models.ARM_R;
            case "reka_l" -> Models.ARM_L;
            case "noga_p" -> Models.LEG_R;
            case "noga_l" -> Models.LEG_L;
            default -> Models.BODY;
        };
        int anim = group.equals("skrzydlo_l") ? Models.WING_L : group.equals("skrzydlo_p") ? Models.WING_R : Models.STILL;
        var from = cube.getAsJsonArray("from");
        var to = cube.getAsJsonArray("to");
        float grow = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0;
        float x = from.get(0).getAsFloat() - grow, y = from.get(1).getAsFloat() - grow, z = from.get(2).getAsFloat() - grow;
        float X = to.get(0).getAsFloat() + grow, Y = to.get(1).getAsFloat() + grow, Z = to.get(2).getAsFloat() + grow;
        String[] sides = {"north", "south", "east", "west", "up", "down"};
        float[][][] faces = {
                {{X, Y, z}, {X, y, z}, {x, y, z}, {x, Y, z}},
                {{x, Y, Z}, {x, y, Z}, {X, y, Z}, {X, Y, Z}},
                {{X, Y, Z}, {X, y, Z}, {X, y, z}, {X, Y, z}},
                {{x, Y, z}, {x, y, z}, {x, y, Z}, {x, Y, Z}},
                {{x, Y, z}, {x, Y, Z}, {X, Y, Z}, {X, Y, z}},
                {{x, y, Z}, {x, y, z}, {X, y, z}, {X, y, Z}}};
        for (int i = 0; i < 6; i++) {
            JsonObject face = cube.getAsJsonObject("faces").getAsJsonObject(sides[i]);
            if (face == null || !face.has("texture") || face.get("texture").isJsonNull()) continue;
            // Blockbench (y w górę) -> model gracza (y w dół)
            for (float[] c : faces[i]) {
                c[0] = -c[0];
                c[1] = 24 - c[1];
            }
            var uv = face.getAsJsonArray("uv");
            quads.add(new Quad(part, anim, faces[i], uv.get(0).getAsFloat() * sx, uv.get(1).getAsFloat() * sy,
                    uv.get(2).getAsFloat() * sx, uv.get(3).getAsFloat() * sy));
        }
    }
}
