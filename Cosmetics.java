package pl.pendzi.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/** Peleryny widoczne tylko u Ciebie. */
public class Cosmetics {
    private static final Map<String, String> CAPES = Map.of(
            "arcane", "iVBORw0KGgoAAAANSUhEUgAAAEAAAAAgCAYAAACinX6EAAACPklEQVR42u2YT0gUURzHP6uyM+4uLkwQgsUG4UE61rEIT5qX7JSGi4fCgtAOUhQkSxAIiSBJULIeYsUIErfLup1syWPRqdOy2Gy6iODCxmq7HpxOM7zZP2l02Wfvc/q93/vO4fd9v/dm3ngAEhHTSpsF+i/eZTpmIDIezhNfe0FnKMi500MAtHf48Z4569Ltf8+wtbkLQOjWJw+S0JKImNZRxd9+LAAQXytw5/oDbj622CuXAfBpGvNP/bx8+4xEJGj1PQlJYYKnvNJrAWxt7jIdM2jztroEP/d/MR7O097hd+UH75fwaZrLgL1ymTdTOgDalaQcBoxdvup0QGXxogkiGzsFV9GV8akTQZ6n3kthQIsdTN6IO8lHi/11c8eNpjZvq7Py4dluAPLFEvliyZWzdfW6ROQomoYxwA5SuSyx0dUqQWx0lVQuy3HF2QLJj2MsFku8Gkm6BLfnejECet1VFfe+1AaI+13ENmTy3WBV4UZAl96MJnEQnu0mlctiBHSMgE4ql3XOgMOKBzACOj5Nk9cAn6YRXRp2xtGlYekK+qdD0DZBNEScE1faflvU6gKpzgD7IydtFhjpe82FzpM8nL8GwNy9FT6nt/lqbld9DFUWvbFTcIr/k7ZhOyCzPsHM8gDNXQfOZHPXATPLA2TWJ2o+LPPpX2VAvliqud99mlaz1cWcHdfSNfxdYOh8j1W5qrYRYlyvA+ppF758kOMyZEYvOQYcds//G2T6J6BQKBQKhUKhUCgUCsV/xm+iaNpe6Qzw1QAAAABJRU5ErkJggg==",
            "angel", "iVBORw0KGgoAAAANSUhEUgAAAEAAAAAgCAYAAACinX6EAAACRklEQVR42u2Xv28SYRjHPxAkxgsRaAOkB0xtAjEdjBDRv8Bupk5Ozg4sTC6d3F36LzRhqomTHTprCxhiGgJD44C8yBE8IOaSClocyl2PX7Y6cc37We6995673Pd5vu8vALq6NrLz+2h79PP9k4m+rq6NpuPm0dW1EQ7C/a8/3Ou2J+4HB1sMDrase38ghJOS4PEHQrNZCa/gmeqzx/W6bUSjDsDGuK9yUgJAjcaZ982ldcCiCrvDKzPVNhGNOm1NUKsUrb5apUhbE1ZiHOMAu0jRqLMhdiARA+DO8Qsq6mvUaHxGvN5pkjby4FcASBt5ijzHabjtwnyFHN5EjHPtO4PaV7yJGL5CbqKqdvERVaElDFrCIKIqpI08eqdJWxPOcYApzlfIEVEVPu99Qc9kwQPBvV2SKQUKOQRvACbEV0tDTtcvqr5e2ieZUkgLZznBZXxIjsDL7btuTt4G0TNZQmGVtiYIhVV+vXtFMnWLljCsly7FP5v42PrpPpvbOmf9M5THVZcjHDDsX8z3w/65Jd4c82o0TjmTpXq0C3itl7rfLsUHV9csZ+iZLD/qOzCzhixxAkYPD605IDQWbef+g0eUx1eA8qeP6J2m9dx0i8lh7+U4KU+dMQmaa/a0cDuhsGrtBcy2WfnpuODqmhXjCAfYNzqiUZ/YxCxq3yQ8/yPOaVW+lgOuGgYm9zZTC4eI2Z4X45it8Dxuqv3/moDriJ6uvBNxmUfXqwRPH4wWHXrMYRQIhl1IJBKJRCKRSCQSiUQiWUb+AHxKI+rfdd6KAAAAAElFTkSuQmCC");
    private static final Map<String, ClientAsset.ResourceTexture> loaded = new HashMap<>();

    private static ClientAsset.ResourceTexture load(String name) {
        var asset = new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("pendzi", "cape/" + name));
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(Base64.getDecoder().decode(CAPES.get(name))));
            paintElytra(image);
            var texture = new DynamicTexture(() -> "pendzi_cape_" + name, image);
            Minecraft.getInstance().getTextureManager().register(asset.texturePath(), texture);
            textures.put(name, texture);
            int[] copy = new int[64 * 32];
            for (int y = 0; y < 32; y++)
                for (int x = 0; x < 64; x++) copy[y * 64 + x] = image.getPixel(x, y);
            originals.put(name, copy);
            return asset;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static final Map<String, DynamicTexture> textures = new HashMap<>();
    private static final Map<String, int[]> originals = new HashMap<>();
    private static int lastFrame = -1;

    /** Skrzydła elytry z tego samego wzoru, inaczej elytra z peleryną byłaby niewidoczna. */
    private static void paintElytra(NativeImage image) {
        for (int y = 0; y < 22; y++)
            for (int x = 22; x < 46; x++) {
                int u = 1 + Math.floorMod(x - 24, 10);
                int v = 1 + Math.clamp((y - 2) * 16 / 20, 0, 15);
                image.setPixel(x, y, image.getPixel(u, v));
            }
    }

    /** Jasny pas przesuwający się po pelerynie. */
    static void tick() {
        Config c = PendziClient.config;
        DynamicTexture texture = textures.get(c.cape);
        if (texture == null) return;
        int frame = c.capeShine ? (int) (System.currentTimeMillis() / 60 % 90) : -1;
        if (frame == lastFrame && frame == -1) return;
        lastFrame = frame;
        int[] base = originals.get(c.cape);
        NativeImage image = texture.getPixels();
        for (int y = 0; y < 32; y++)
            for (int x = 0; x < 64; x++) {
                int color = base[y * 64 + x];
                int distance = Math.abs(x + y - frame);
                if (frame >= 0 && distance < 4 && color >>> 24 > 0) {
                    float t = (4 - distance) / 8f;
                    int r = color >> 16 & 255, gr = color >> 8 & 255, b = color & 255;
                    color = color & 0xFF000000 | (int) (r + (255 - r) * t) << 16
                            | (int) (gr + (255 - gr) * t) << 8 | (int) (b + (255 - b) * t);
                }
                image.setPixel(x, y, color);
            }
        texture.upload();
    }

    public static PlayerSkin apply(Object player, PlayerSkin skin) {
        Config c = PendziClient.config;
        if (c == null || player != Minecraft.getInstance().player || !CAPES.containsKey(c.cape)) return skin;
        var cape = loaded.computeIfAbsent(c.cape, Cosmetics::load);
        return cape == null ? skin : new PlayerSkin(skin.body(), cape, c.capeElytra ? cape : skin.elytra(), skin.model(), skin.secure());
    }
}
