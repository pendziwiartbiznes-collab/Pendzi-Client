package pl.pendzi.client;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class El {
        public boolean on = true;
        public int x, y;
        public float scale = 1f;
        public int color = -1;
        public int labelColor = -1, back = 0;
        public boolean bg = true, shadow = true, label = true, frame = false;
        El() {}
        El(int x, int y) { this.x = x; this.y = y; }
    }

    public El armor = new El(5, 80), fps = new El(5, 5), ping = new El(5, 19), cps = new El(5, 33),
            xyz = new El(5, 47), totems = new El(5, 170), gapples = new El(5, 190);
    public El effects = new El(5, 215);
    public El keys = new El(200, 5), speed = new El(5, 230), clock = new El(100, 5), death = new El(100, 25);
    public El arrows = off(5, 250), memory = off(100, 45), playtime = off(100, 65), compass = off(200, 90),
            server = off(100, 85), food = off(200, 110), reach = off(200, 130), item = off(200, 150);
    public boolean sneak = false, noRain = false, zoom = true;

    private static El off(int x, int y) {
        El e = new El(x, y);
        e.on = false;
        return e;
    }

    public int zoomPower = 4, brightness = 16, alarmAt = 10, snow = 70;
    public float alarmPitch = 0.6f;
    public El logo = new El(250, 5);
    public boolean snap = true;
    public java.util.List<String> favorites = new java.util.ArrayList<>();
    public int grad1 = 0, grad2 = 1, columns = 4;
    public boolean animations = true;
    public boolean targetPlayer = true, targetMob = false, outline = true, centerDot = false;
    public int playerColor = 2, mobColor = 4, thickness = 1;
    public boolean labels = true, seconds = false, mouseKeys = true, spaceKey = true, showDirection = true, deathDistance = true;
    public boolean customMenu = true;
    public static class Waypoint {
        public String world, name;
        public int x, y, z;
    }

    public El waypoints = new El(5, 130), combo = new El(250, 60);
    public java.util.List<Waypoint> points = new java.util.ArrayList<>();
    public java.util.Map<String, float[][]> profiles = new java.util.HashMap<>();
    public int profile = 0;
    public int time = 6000;
    public boolean freelook = true, customTime = false, noFire = false, noHurtCam = false, violetOutline = false,
            hideScoreboard = false, hideBossBar = false;
    public boolean hpWarning = true, shulkerPreview = true, tntTimer = true, chatCopy = true, chatFilter = true;
    public int hpHearts = 4;
    public String cape = "";
    public boolean smoothZoom = true, menuSounds = true, menuDim = true, capeShine = true, capeElytra = true, shulkerAtCursor = true;
    public int hudOpacity = 60;
    public String skin = "";
    public boolean skinSlim = false, halo = false, wings = false, aura = false;
    public int particleColor = 0;
    public int version = 0;
    public boolean shotPreview = true;
    public java.util.Map<String, String> worn = new java.util.HashMap<>();
    public String pet = "";
    public boolean popups = true;
    public boolean wingFlap = false;
    public String petName = "";
    public boolean sprintForward = true, sneakGround = false, noThunder = true, hat = true;
    public String paint = "0".repeat(225);
    public boolean sprint = false;
    public int accent = 0, deathX, deathY, deathZ;
    public boolean died = false;
    public boolean fullbright = false, crosshair = false, christmas = true;
    public int crossStyle = 0, crossColor = 0, crossSize = 5, crossGap = 2;
    public double oldGamma = 0.5;
    public boolean percent = false, vertical = true, background = true, colors = true, warning = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pendzi-client.json");

    static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
            if (c == null) return new Config();
            if (c.version < 43) {
                c.version = 43;
                c.customMenu = true;
            }
            return c;
        } catch (Exception e) {
            return new Config();
        }
    }

    String export() {
        return new GsonBuilder().create().toJson(this);
    }

    /** Ustawienia od kolegi. Skin, peleryna, waypointy i ulubione zostają Twoje. */
    static Config parse(String text, Config mine) {
        try {
            if (text == null || !text.contains("\"armor\"")) return null;
            Config c = new GsonBuilder().create().fromJson(text, Config.class);
            Config old = PendziClient.config;
            PendziClient.config = c;
            boolean complete = Hud.parts().stream().allMatch(p -> p.el() != null);
            PendziClient.config = old;
            if (!complete || c.paint == null || c.paint.length() != 225) return null;
            c.skin = mine.skin;
            c.cape = mine.cape;
            c.worn = mine.worn;
            c.pet = mine.pet;
            c.points = mine.points;
            c.favorites = mine.favorites;
            c.profiles = mine.profiles;
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
