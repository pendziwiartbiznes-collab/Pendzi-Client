package pl.pendzi.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/** Peleryny widoczne tylko u Ciebie. */
public class Cosmetics {
    private static final Map<String, String> CAPES = Map.of(
            "pendzi", "iVBORw0KGgoAAAANSUhEUgAAAEAAAAAgCAYAAACinX6EAAABHklEQVR4nO3WIW/CQBgG4PfotxoGMzMzaFD8C/wQGDK1MAiCmQkEIMDMzoIEDAbPH4HfQKqWLMGQzpWUtuRuG+sR3ke16XuXE9/X+1QxX/FxBpvPlTrHvn9NHNykfYZUiSg37TOkSoQVcKiAyXga+th4eUpcaJK1mThHLfDWrgfPk/EcreZz4mKTrK1iW2C3zwXPt84u9P6brI1CLVDwPCyGH8F7tdWBZIC4H6VJ1maRW6A2eD18zADwHyAJN7pJ1laxc4DjF7Q3MMnaKHYOMCnjSyv5Y+rxfhQahb+wRhYlrcWnskuvfxHNEKmAO5S1F5tkbRWZA64NR2FRLt71Wh7dNbSzs+3PD/WfRJSL3kYzrKCdJSIiIiIiIiJrfQMkZz3YuEEw4QAAAABJRU5ErkJggg==",
            "noc", "iVBORw0KGgoAAAANSUhEUgAAAEAAAAAgCAYAAACinX6EAAABnUlEQVR4nO2WzUoCURTH/+deFxLjR1lQbgsEoWgVEQV9ke2C6AFaJ1Qv0AfYC1jZI7QKCaKFgQVai1ZFrYTatMgIDbVR3NlqZJSZmBHNLtwf/JnL4ZzDnZlzzr3kdPbX0AGq1Rx1Im+7cRB4t/fQVRgRh16Vgzs0236zm0kUGIGjHEmBwEHgUHbm6mu9NHs5kqr76+OaJQqMEYd7dxGMONTIDRhxQ6mVN2i+AKCPM5IokLtn2HAIXp28YGljpOXEpcqrIEPQ4G8V1Ay8SsBWLydiGYTCgXbu7U9gBI6Cmmno314laNrbiVjG0L4cDjb4iAL1KaM1AMh/P8HnGrOdwCzuS30WogXIp4x35CKUVx+F+AAN94DL4wdbZ32zcvtnwt0DaMA10fYKuDi6x+Q6iVEB2rn9uXdqeqbb1crmVLffyzI06J62VAHZYhpDnhnLiT9Kt2JUgNaz54dp097OFtPwe2ctzQEtjyiQ3zPfthkQjyaxurUAAHgvXotRAYwcaEXxaLLhyciBte1QfS2RSCQSiUQikUgkEonk3/IDxHVmFKK8A7oAAAAASUVORK5CYII=",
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

    private static final Map<String, ClientAsset.ResourceTexture> skins = new HashMap<>();
    private static int skinNumber, ticks;

    private static final java.util.Set<String> broken = new java.util.HashSet<>();

    static void forgetSkin(String name) {
        skins.remove(name);
        broken.remove(name);
    }

    private static ClientAsset.ResourceTexture loadSkin(String name) {
        if (broken.contains(name)) return null;
        var asset = new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("pendzi", "skin/local_" + skinNumber++));
        try (var in = java.nio.file.Files.newInputStream(SkinScreen.DIR.resolve(name))) {
            NativeImage image = NativeImage.read(in);
            Minecraft.getInstance().getTextureManager()
                    .register(asset.texturePath(), new DynamicTexture(() -> "pendzi_skin", image));
            return asset;
        } catch (Exception e) {
            broken.add(name);
            return null;
        }
    }

    static Identifier skinTexture(String name) {
        var asset = skins.computeIfAbsent(name, Cosmetics::loadSkin);
        return asset == null ? null : asset.texturePath();
    }

    /** Aureola, skrzydła i aura z cząsteczek. Widać je z widoku trzeciej osoby. */
    static void particles(Minecraft mc) {
        Config c = PendziClient.config;
        ticks++;
        if (mc.level == null || mc.player == null || mc.isPaused() || mc.options.getCameraType().isFirstPerson()
                || mc.player.isInvisible()) return;
        var p = mc.player;
        int color = PARTICLE_COLORS[c.particleColor % PARTICLE_COLORS.length];
        var dust = new net.minecraft.core.particles.DustParticleOptions(color, 0.45f);
        if (c.halo && ticks % 3 == 0)
            for (int i = 0; i < 14; i++) {
                double a = i * Math.PI / 7 + ticks * 0.05;
                mc.level.addParticle(dust, p.getX() + Math.cos(a) * 0.35, p.getY() + p.getBbHeight() + 0.3,
                        p.getZ() + Math.sin(a) * 0.35, 0, 0, 0);
            }
        if (c.wings && ticks % 4 == 0) {
            double yaw = Math.toRadians(p.yBodyRot);
            double backX = Math.sin(yaw) * 0.28, backZ = -Math.cos(yaw) * 0.28;
            double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
            double flap = Math.sin(ticks * 0.15) * 0.18;
            for (int side = -1; side <= 1; side += 2)
                for (int i = 1; i <= 9; i++) {
                    double out = i * 0.11, lift = Math.sin(i / 9.0 * Math.PI * 0.8) * 0.55;
                    for (int k = 0; k < 3; k++)
                        mc.level.addParticle(dust, p.getX() + backX * (1 + flap * i / 3) + sideX * out * side,
                                p.getY() + 1.1 + lift - k * 0.16 * i / 6, p.getZ() + backZ * (1 + flap * i / 3)
                                        + sideZ * out * side, 0, 0, 0);
                }
        }
        if (c.aura) {
            double a = ticks * 0.35;
            mc.level.addParticle(dust, p.getX() + Math.cos(a) * 0.7, p.getY() + (ticks % 40) / 20.0,
                    p.getZ() + Math.sin(a) * 0.7, 0, 0, 0);
        }
    }

    static final String[] PARTICLE_NAMES = {"fioletowy", "różowy", "biały", "złoty", "błękitny"};
    private static final int[] PARTICLE_COLORS = {0x8B5CF6, 0xFF6FC0, 0xFFFFFF, 0xFFC533, 0x4CC9FF};

    public static PlayerSkin apply(Object player, PlayerSkin skin) {
        Config c = PendziClient.config;
        if (c == null || player != Minecraft.getInstance().player) return skin;
        ClientAsset.Texture body = skin.body(), cape = skin.cape(), elytra = skin.elytra();
        var model = skin.model();
        if (!c.skin.isEmpty()) {
            var own = skins.computeIfAbsent(c.skin, Cosmetics::loadSkin);
            if (own != null) {
                body = own;
                model = c.skinSlim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
            }
        }
        if (CAPES.containsKey(c.cape)) {
            var mine = loaded.computeIfAbsent(c.cape, Cosmetics::load);
            if (mine != null) {
                cape = mine;
                if (c.capeElytra) elytra = mine;
            }
        }
        return new PlayerSkin(body, cape, elytra, model, skin.secure());
    }
}
