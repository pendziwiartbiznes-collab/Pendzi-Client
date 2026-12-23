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
        El() {}
        El(int x, int y) { this.x = x; this.y = y; }
    }

    public El armor = new El(5, 80), fps = new El(5, 5), ping = new El(5, 19), cps = new El(5, 33),
            xyz = new El(5, 47), totems = new El(5, 170), gapples = new El(5, 190);
    public boolean percent = false, vertical = true, background = true, colors = true, warning = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pendzi-client.json");

    static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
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
