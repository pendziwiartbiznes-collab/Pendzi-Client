package pl.pendzi.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Dodatkowe kosmetyki i pety Pendzi. Układ współrzędnych jak w Models. */
class MoreModels {
    private static final int VIOLET = 0xFF8B5CF6, DARK = 0xFF4C1D95, LILAC = 0xFFC4A7FF, PINK = 0xFFE879C8,
            WHITE = 0xFFF5F0FF, BLACK = 0xFF17121F, RED = 0xFFD7263D, DRED = 0xFF8E1327, GOLD = 0xFFFFC93C,
            DGOLD = 0xFFC98A12, ORANGE = 0xFFF5812A, BROWN = 0xFF7A4A26, DBROWN = 0xFF4A2B16, TAN = 0xFFE0B57E,
            GREEN = 0xFF4CAF50, DGREEN = 0xFF256B2E, BLUE = 0xFF3D7BE0, DBLUE = 0xFF1F3F85, CYAN = 0xFF6EE7F9,
            GREY = 0xFF9AA0AE, DGREY = 0xFF565B68;

    private static Models.Cube c(double x, double y, double z, double w, double h, double d, int color) {
        return part(Models.STILL, x, y, z, w, h, d, color);
    }

    private static Models.Cube part(int anim, double x, double y, double z, double w, double h, double d, int color) {
        return new Models.Cube((float) x, (float) y, (float) z, (float) w, (float) h, (float) d, color, anim);
    }

    private static void item(String id, String name, String slot, List<Models.Cube> cubes) {
        Models.ITEMS.put(id, new Models.Item(id, name, slot, cubes));
    }

    private static void item(String id, String name, String slot, Models.Cube... cubes) {
        item(id, name, slot, Arrays.asList(cubes));
    }

    /** Pierścień dookoła głowy albo pasa. */
    private static void ring(List<Models.Cube> list, double y, double half, double depth, double h, int color) {
        list.add(c(-half, y, -depth, half * 2, h, 0.8, color));
        list.add(c(-half, y, depth - 0.8, half * 2, h, 0.8, color));
        list.add(c(-half, y, -depth + 0.8, 0.8, h, depth * 2 - 1.6, color));
        list.add(c(half - 0.8, y, -depth + 0.8, 0.8, h, depth * 2 - 1.6, color));
    }

    static void add() {
        hats();
        face();
        body();
        wings();
        pets();
    }

    private static void hats() {
        List<Models.Cube> l = new ArrayList<>();
        ring(l, -8.8, 4.8, 4.8, 1.8, WHITE);
        l.addAll(List.of(c(-4.2, -10.4, -4.2, 8.4, 1.6, 8.4, RED), c(-3.2, -12, -3, 6.4, 1.6, 6.4, RED),
                c(-1.8, -13.4, -1.6, 5, 1.5, 4.8, DRED), c(1.4, -14, 0, 3.6, 1.4, 3.4, RED),
                c(4.2, -13.4, 0.6, 2, 2.4, 2, RED), c(4.1, -11.2, 0.3, 2.6, 2.6, 2.6, WHITE)));
        item("mikolaj", "Czapka Mikołaja", "head", l);

        l = new ArrayList<>();
        l.addAll(List.of(c(-6.5, -9, -6.5, 13, 0.8, 13, DBLUE), c(-4, -11, -4, 8, 2, 8, BLUE),
                c(-4.1, -10, -4.1, 8.2, 0.8, 8.2, GOLD), c(-3, -13, -3, 6, 2, 6, BLUE), c(-2, -15, -2, 4, 2, 4.5, BLUE),
                c(-1, -16.8, 0, 2.4, 1.8, 3, DBLUE), c(-0.5, -17.4, 2.4, 1.4, 1.4, 2.4, DBLUE),
                c(-2.4, -12.6, -3.2, 1, 1, 0.3, GOLD), c(1, -14.2, -2.2, 0.8, 0.8, 0.3, WHITE)));
        item("czarodziej", "Kapelusz czarodzieja", "head", l);

        item("cylinder", "Cylinder", "head", c(-6, -9, -6, 12, 0.8, 12, BLACK), c(-4, -15, -4, 8, 6, 8, BLACK),
                c(-4.15, -10.6, -4.15, 8.3, 1.4, 8.3, VIOLET), c(-4.2, -15.3, -4.2, 8.4, 0.4, 8.4, DGREY));

        l = new ArrayList<>();
        l.addAll(List.of(c(-4.4, -10.2, -4.4, 8.8, 2.2, 8.8, VIOLET), c(-3.6, -11.6, -3.6, 7.2, 1.4, 7.2, VIOLET),
                c(-2.4, -12.4, -2.4, 4.8, 0.8, 4.8, VIOLET), c(-1.5, -15, -1.5, 3, 2.6, 3, WHITE)));
        ring(l, -8.9, 4.7, 4.7, 1.6, LILAC);
        item("pompon", "Czapka z pomponem", "head", l);

        item("daszek", "Czapka z daszkiem", "head", c(-4.4, -9.6, -4.4, 8.8, 1.8, 8.8, BLACK),
                c(-3.6, -10.6, -3.6, 7.2, 1, 7.2, BLACK), c(-4, -8.6, -7.6, 8, 0.7, 3.2, VIOLET),
                c(-1.5, -10, -4.7, 3, 2, 0.3, VIOLET), c(-0.7, -11.1, -0.7, 1.4, 0.5, 1.4, VIOLET));

        item("sluchawki", "Słuchawki", "head", c(-5.4, -9.4, -1, 10.8, 1, 2, BLACK), c(-5.4, -8.4, -1, 1, 3, 2, BLACK),
                c(4.4, -8.4, -1, 1, 3, 2, BLACK), c(-6, -6, -2, 1.8, 4, 4, VIOLET), c(4.2, -6, -2, 1.8, 4, 4, VIOLET),
                c(-6.3, -5, -1, 0.3, 2, 2, LILAC), c(6, -5, -1, 0.3, 2, 2, LILAC));

        item("kocie", "Kocie uszy", "head", c(-4.6, -10, -2, 3, 2, 1.4, BLACK), c(-4.2, -11.4, -2, 2, 1.4, 1.4, BLACK),
                c(-3.8, -12.3, -2, 1, 0.9, 1.4, BLACK), c(-3.8, -10.6, -2.2, 1.3, 2, 0.3, PINK),
                c(1.6, -10, -2, 3, 2, 1.4, BLACK), c(2.2, -11.4, -2, 2, 1.4, 1.4, BLACK),
                c(2.8, -12.3, -2, 1, 0.9, 1.4, BLACK), c(2.5, -10.6, -2.2, 1.3, 2, 0.3, PINK));

        l = new ArrayList<>();
        ring(l, -8.6, 4.6, 4.6, 0.9, DGREEN);
        int[] petals = {PINK, WHITE, GOLD, LILAC};
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8, x = Math.cos(a) * 4.5, z = Math.sin(a) * 4.5;
            l.add(c(x - 0.8, -9.6, z - 0.8, 1.6, 1.4, 1.6, petals[i % 4]));
            l.add(c(x - 0.35, -10, z - 0.35, 0.7, 0.5, 0.7, i % 4 == 2 ? ORANGE : GOLD));
        }
        item("wianek", "Wianek", "head", l);

        l = new ArrayList<>();
        ring(l, -9, 4.6, 4.6, 0.8, GOLD);
        l.addAll(List.of(c(-1, -11.6, -4.7, 2, 2.6, 0.6, GOLD), c(-0.6, -11, -5, 1.2, 1.2, 0.3, CYAN),
                c(-2.8, -10.4, -4.6, 1, 1.4, 0.5, GOLD), c(1.8, -10.4, -4.6, 1, 1.4, 0.5, GOLD),
                c(-4, -9.8, -4.6, 0.8, 0.8, 0.5, PINK), c(3.2, -9.8, -4.6, 0.8, 0.8, 0.5, PINK)));
        item("tiara", "Tiara", "head", l);

        item("wiking", "Hełm wikinga", "head", c(-4.5, -9.8, -4.5, 9, 2.4, 9, GREY), c(-3.5, -11, -3.5, 7, 1.2, 7, GREY),
                c(-4.7, -8.2, -4.7, 9.4, 1, 9.4, BROWN), c(-0.6, -11.3, -4.8, 1.2, 4, 0.4, DGOLD),
                c(-6.6, -9.4, -1, 2.2, 1.8, 2, TAN), c(-7.6, -11.4, -0.8, 1.6, 2.6, 1.6, WHITE),
                c(-7.4, -12.8, -0.6, 1, 1.4, 1.2, WHITE), c(4.4, -9.4, -1, 2.2, 1.8, 2, TAN),
                c(6, -11.4, -0.8, 1.6, 2.6, 1.6, WHITE), c(6.4, -12.8, -0.6, 1, 1.4, 1.2, WHITE));

        item("slomkowy", "Słomkowy kapelusz", "head", c(-7, -9, -7, 14, 0.7, 14, TAN), c(-4.2, -12, -4.2, 8.4, 3, 8.4, TAN),
                c(-4.35, -10.2, -4.35, 8.7, 1.2, 8.7, RED));

        item("zaba", "Czapka żabka", "head", c(-4.6, -10.4, -4.6, 9.2, 2.6, 9.2, GREEN), c(-4, -12.6, -3.6, 3, 2.4, 3, GREEN),
                c(1, -12.6, -3.6, 3, 2.4, 3, GREEN), c(-3.4, -12, -4, 1.8, 1.6, 0.4, WHITE),
                c(1.6, -12, -4, 1.8, 1.6, 0.4, WHITE), c(-2.9, -11.6, -4.3, 0.8, 0.9, 0.3, BLACK),
                c(2.1, -11.6, -4.3, 0.8, 0.9, 0.3, BLACK), c(-1.8, -9, -4.9, 3.6, 0.5, 0.3, DGREEN));

        l = new ArrayList<>();
        for (int s : new int[]{-1, 1}) {
            double[][] bits = {{2, -11, 1.2, 3}, {3, -12.5, 2.5, 1}, {4.8, -15, 1, 2.5}, {3, -14, 1, 1.5},
                    {5.8, -13, 2, 1}, {7, -14.6, 1, 1.6}};
            for (double[] b : bits) l.add(c(s > 0 ? b[0] : -b[0] - b[2], b[1], -1, b[2], b[3], 1.2, BROWN));
        }
        item("renifer", "Rogi renifera", "head", l);
    }

    private static void face() {
        item("okulary", "Czarne okulary", "face", c(-3.8, -4.8, -4.7, 3.2, 1.8, 0.4, BLACK),
                c(0.6, -4.8, -4.7, 3.2, 1.8, 0.4, BLACK), c(-0.6, -4.5, -4.7, 1.2, 0.5, 0.4, BLACK),
                c(-4.5, -4.5, -4.7, 0.7, 0.5, 4, BLACK), c(3.8, -4.5, -4.7, 0.7, 0.5, 4, BLACK),
                c(-3.3, -4.5, -4.9, 0.8, 0.5, 0.2, GREY), c(1.1, -4.5, -4.9, 0.8, 0.5, 0.2, GREY));
        item("maska", "Maska ninja", "face", c(-4.3, -3, -4.5, 8.6, 3.2, 0.5, BLACK), c(-4.5, -3, -4, 0.5, 3, 7, BLACK),
                c(4, -3, -4, 0.5, 3, 7, BLACK), c(-4.3, -3.2, -4.6, 8.6, 0.4, 0.3, VIOLET));
        item("nos", "Nos renifera", "face", c(-1.1, -3.4, -5.6, 2.2, 1.8, 1.6, RED), c(-0.7, -3.1, -5.8, 0.6, 0.6, 0.2, WHITE));
    }

    private static void body() {
        item("plecak", "Plecak", "back", c(-3.5, 1.5, 2.1, 7, 8.5, 3, VIOLET), c(-2.8, 5.5, 5.1, 5.6, 3.8, 1, DARK),
                c(-3.6, 1.4, 2.1, 7.2, 2.4, 3.3, LILAC), c(-0.6, 3, 5.4, 1.2, 1.4, 0.4, GOLD),
                c(-3.4, -0.1, -2.3, 1.2, 8, 0.3, DARK), c(2.2, -0.1, -2.3, 1.2, 8, 0.3, DARK));

        List<Models.Cube> l = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            l.add(c(-4.6 + i, 9 - i, 2.3, 1.8, 1.8, 0.6, i % 2 == 0 ? CYAN : 0xFFB8F5FF));
        }
        l.addAll(List.of(c(3.2, -0.4, 2.2, 3.4, 1, 1, GOLD), c(4.2, -1.4, 2.2, 1, 3.4, 1, GOLD),
                c(5, -2.6, 2.3, 1.6, 1.6, 0.8, BROWN), c(6.2, -3.8, 2.3, 1.4, 1.4, 0.9, VIOLET)));
        item("miecz", "Miecz na plecach", "back", l);

        item("jetpack", "Jetpack", "back", c(-3.6, 1, 2.1, 3, 8, 3, GREY), c(0.6, 1, 2.1, 3, 8, 3, GREY),
                c(-3, 0, 2.6, 1.8, 1, 2, RED), c(1.2, 0, 2.6, 1.8, 1, 2, RED), c(-1, 3, 2.1, 2, 3, 1.4, DGREY),
                c(-3.2, 9, 2.5, 2.2, 1.2, 2.2, DGREY), c(1, 9, 2.5, 2.2, 1.2, 2.2, DGREY),
                c(-2.9, 10.2, 2.8, 1.6, 2, 1.6, ORANGE), c(1.3, 10.2, 2.8, 1.6, 2, 1.6, ORANGE),
                c(-2.5, 12.2, 3.2, 0.8, 1.6, 0.8, GOLD), c(1.7, 12.2, 3.2, 0.8, 1.6, 0.8, GOLD));

        item("szalik", "Szalik", "neck", c(-4.4, -0.6, -2.8, 8.8, 2.2, 0.9, RED), c(-4.4, -0.6, 1.9, 8.8, 2.2, 0.9, RED),
                c(-4.6, -0.6, -1.9, 0.7, 2.2, 3.8, RED), c(3.9, -0.6, -1.9, 0.7, 2.2, 3.8, RED),
                c(1, 1.4, -3.1, 2.2, 6, 0.6, RED), c(1, 3, -3.2, 2.2, 0.8, 0.2, WHITE),
                c(1, 5, -3.2, 2.2, 0.8, 0.2, WHITE), c(1, 7.4, -3.1, 2.2, 0.8, 0.6, WHITE));
        item("muszka", "Muszka", "neck", c(-2.4, 0.2, -2.8, 1.9, 2, 0.6, VIOLET), c(0.5, 0.2, -2.8, 1.9, 2, 0.6, VIOLET),
                c(-0.6, 0.6, -3, 1.2, 1.2, 0.8, DARK));
        item("medal", "Złoty łańcuch", "neck", c(-2.8, 0, -2.5, 0.8, 2.5, 0.4, GOLD), c(2, 0, -2.5, 0.8, 2.5, 0.4, GOLD),
                c(-2, 2.3, -2.5, 0.8, 1.2, 0.4, GOLD), c(1.2, 2.3, -2.5, 0.8, 1.2, 0.4, GOLD),
                c(-1.4, 3.3, -2.8, 2.8, 2.8, 0.6, GOLD), c(-0.6, 4.1, -3, 1.2, 1.2, 0.3, DGOLD));

        l = new ArrayList<>();
        ring(l, 10, 4.3, 2.4, 1.5, DBROWN);
        l.addAll(List.of(c(-1.3, 9.8, -2.8, 2.6, 1.9, 0.5, GOLD), c(-4.9, 10.8, -1, 0.9, 3, 2.4, BROWN),
                c(4, 10.8, -1, 0.9, 3, 2.4, BROWN)));
        item("pas", "Pas z sakwami", "belt", l);
    }

    /** Skrzydło opisane funkcją: u od 0 (przy plecach) do 1 (koniec), v w dół. Zwraca znak koloru. */
    private interface Shape {
        char at(double u, double v);
    }

    private static void wing(String id, String name, int cols, int rows, Shape shape) {
        String[] map = new String[rows];
        for (int r = 0; r < rows; r++) {
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < cols; i++) line.append(shape.at((i + 0.5) / cols, (r + 0.5) / rows));
            map[r] = line.toString();
        }
        item(id, name, "wings", Models.wings(map));
    }

    /** Pióra: górna krawędź idzie łukiem w górę, dolna ma ząbki. Kolory od nasady do końcówek. */
    private static Shape feathers(String colors, int teeth, double jag) {
        return (u, v) -> {
            double top = 0.32 - 0.32 * Math.sin(u * Math.PI * 0.62);
            double tooth = (u * teeth) % 1;
            double bottom = 0.55 + 0.42 * Math.sin(u * Math.PI * 0.85) - jag * Math.abs(tooth - 0.5) * 2 - 0.45 * u * u;
            if (v < top || v > bottom) return '.';
            double depth = (v - top) / (bottom - top);
            if (depth < 0.1 || tooth < 0.14 && depth > 0.45) return colors.charAt(0);
            int band = 1 + (int) (depth * (colors.length() - 1));
            return colors.charAt(Math.min(colors.length() - 1, band));
        };
    }

    private static void wings() {
        wing("feniks", "Feniks", 38, 30, feathers("RYFFRR", 8, 0.2));
        wing("czarne", "Upadłego anioła", 36, 30, feathers("vNNKKN", 7, 0.14));
        wing("biale", "Białe anielskie", 36, 30, feathers("LWWWLl", 7, 0.14));
        wing("lodowe", "Lodowe", 36, 28, feathers("WCCBBW", 5, 0.3));
        wing("zlote", "Złote", 38, 30, feathers("WYYGGg", 9, 0.16));
        wing("teczowe", "Tęczowe", 36, 28, feathers("WRFYEB", 6, 0.14));
        wing("lisc", "Leśne", 32, 26, feathers("geEEeg", 4, 0.26));
        wing("nietoperz", "Nietoperz", 34, 24, (u, v) -> {
            double top = 0.3 - 0.3 * Math.sin(u * Math.PI * 0.55);
            double arch = Math.abs(Math.sin(u * Math.PI * 3.5));
            double bottom = 0.92 - 0.45 * u - 0.3 * arch;
            if (v < top || v > bottom) return '.';
            return v < top + 0.09 || (u * 3.5) % 1 < 0.1 ? 'v' : 'K';
        });
        wing("wrozka", "Wróżki", 28, 32, (u, v) -> {
            double up = Math.pow((u - 0.52) / 0.48, 2) + Math.pow((v - 0.27 + 0.18 * (u - 0.5)) / 0.25, 2);
            double down = Math.pow((u - 0.34) / 0.32, 2) + Math.pow((v - 0.72) / 0.24, 2);
            double d = Math.min(up, down);
            if (d > 1) return u < 0.12 && v > 0.3 && v < 0.62 ? 'P' : '.';
            return d > 0.75 ? 'P' : d > 0.3 ? 'C' : 'W';
        });
    }

    private static void pet(String id, String name, List<Models.Cube> cubes) {
        Models.PETS.put(id, new Models.Item(id, name, "pet", cubes));
    }

    private static final int BODY = Models.STILL, HEAD = Models.PET_HEAD, EYE = Models.EYE, EAR = Models.EAR,
            TAIL = Models.TAIL, LA = Models.LEG_A, LB = Models.LEG_B;

    /** Klocek ze ściętymi krawędziami, dzięki temu zwierzaki nie są kanciaste. */
    private static void soft(List<Models.Cube> l, int anim, double x, double y, double z, double w, double h, double d,
                             int color) {
        double r = Math.min(0.8, Math.min(w, Math.min(h, d)) * 0.22), s = r + 0.03, t = r + 0.06;
        l.add(part(anim, x + r, y, z + s, w - 2 * r, h, d - 2 * s, color));
        l.add(part(anim, x, y + r, z + t, w, h - 2 * r, d - 2 * t, color));
        l.add(part(anim, x + t, y + s, z, w - 2 * t, h - 2 * s, d, color));
    }

    /** Para czegoś odbita na lewo i prawo. x to odległość od środka. */
    private static void pair(List<Models.Cube> l, int anim, double x, double y, double z, double w, double h, double d,
                             int color) {
        l.add(part(anim, -x - w, y, z, w, h, d, color));
        l.add(part(anim, x, y, z, w, h, d, color));
    }

    private static void eyes(List<Models.Cube> l, double x, double y, double z, int color) {
        pair(l, EYE, x, y, z, 1.15, 1.6, 0.2, color);
        l.add(part(EYE, -x - 0.55, y + 0.9, z + 0.2, 0.45, 0.5, 0.08, 0xFFFFFFFF));
        l.add(part(EYE, x + 0.6, y + 0.9, z + 0.2, 0.45, 0.5, 0.08, 0xFFFFFFFF));
    }

    /** Głowa, tułów i cztery łapki. Przód głowy jest na z = 7. */
    private static List<Models.Cube> animal(int fur, int belly, int paw, int eye) {
        List<Models.Cube> l = new ArrayList<>();
        soft(l, BODY, -2.6, 2, -4, 5.2, 4.4, 7, fur);
        l.add(c(-1.8, 1.9, -3, 3.6, 0.3, 5, belly));
        l.add(c(-1.6, 3, 3.05, 3.2, 2.4, 0.2, belly));
        soft(l, HEAD, -3.6, 5, 1.4, 7.2, 6, 5.6, fur);
        eyes(l, 1.2, 7.4, 7, eye);
        pair(l, HEAD, 1.95, 6.4, 7, 0.75, 0.6, 0.12, 0xFFF28FB0);
        int[] gait = {LA, LB, LB, LA};
        for (int i = 0; i < 4; i++) {
            double x = i % 2 == 0 ? -2.5 : 0.8, z = i < 2 ? 1 : -3.7;
            l.add(part(gait[i], x + 0.1, 0.8, z + 0.1, 1.5, 1.8, 1.5, fur));
            l.add(part(gait[i], x, 0, z, 1.7, 0.9, 2, paw));
        }
        return l;
    }

    private static void muzzle(List<Models.Cube> l, int color, int nose) {
        soft(l, HEAD, -1.7, 5.4, 6.4, 3.4, 2, 1.8, color);
        l.add(part(HEAD, -0.6, 6.7, 8.2, 1.2, 0.8, 0.3, nose));
        l.add(part(HEAD, -0.15, 5.9, 8.2, 0.3, 0.8, 0.1, 0xFF3A2430));
    }

    private static void pointed(List<Models.Cube> l, int outer, int inner, int tip) {
        for (int i = 0; i < 4; i++)
            pair(l, EAR, 1.1 + i * 0.3, 10.7 + i * 0.7, 2.8, 2.4 - i * 0.6, 0.75, 1.3, i == 3 ? tip : outer);
        pair(l, EAR, 1.6, 11, 4.1, 1.2, 1.4, 0.15, inner);
    }

    private static void roundEars(List<Models.Cube> l, int outer, int inner) {
        pair(l, EAR, 1.7, 10.4, 3, 2.2, 2.2, 1.2, outer);
        pair(l, EAR, 2.2, 10.9, 4.2, 1.2, 1.2, 0.15, inner);
    }

    /** Ogon z coraz wyższych i mniejszych kawałków. */
    private static void tail(List<Models.Cube> l, int color, int tip, double size, double rise) {
        for (int i = 0; i < 4; i++) {
            double w = size * (i == 0 ? 0.7 : i == 3 ? 0.65 : 1);
            soft(l, TAIL, -w / 2, 4 + i * rise, -5.2 - i * 1.3, w, w, 2, i == 3 ? tip : color);
        }
    }

    /** Okrągły ptaszek na dwóch nóżkach. Przód na z = 3.2. */
    private static List<Models.Cube> bird(int fur, int belly, int feet, int beak) {
        List<Models.Cube> l = new ArrayList<>();
        soft(l, BODY, -3, 1.4, -3, 6, 6, 5.6, fur);
        l.add(c(-2, 2, 2.6, 4, 4, 0.2, belly));
        soft(l, HEAD, -3.2, 6.8, -2.6, 6.4, 5.6, 5.8, fur);
        eyes(l, 1, 9.2, 3.2, BLACK);
        soft(l, HEAD, -1.2, 7.9, 2.8, 2.4, 1.2, 2, beak);
        pair(l, HEAD, 2.1, 8.2, 3.2, 0.8, 0.6, 0.12, 0xFFF28FB0);
        for (int i = 0; i < 2; i++) {
            double x = i == 0 ? -2.3 : 0.7;
            l.add(part(i == 0 ? LA : LB, x + 0.4, 0.4, -0.4, 0.8, 1.4, 0.8, feet));
            l.add(part(i == 0 ? LA : LB, x, 0, -0.6, 1.6, 0.5, 2.4, feet));
        }
        return l;
    }

    /** Skrzydło z trzech coraz węższych kawałków. */
    private static void flaps(List<Models.Cube> l, double y, int color, int edge) {
        double[][] bits = {{2, -2.2, 2, 3.8}, {4, -2.4, 1.8, 3}, {5.8, -2.6, 1.6, 2}};
        for (int i = 0; i < 3; i++) {
            double[] b = bits[i];
            l.add(part(Models.WING_L, b[0], y, b[1], b[2], 0.6, b[3], i == 2 ? edge : color));
            l.add(part(Models.WING_R, -b[0] - b[2], y, b[1], b[2], 0.6, b[3], i == 2 ? edge : color));
        }
    }

    private static void pets() {
        List<Models.Cube> a = animal(VIOLET, LILAC, LILAC, BLACK);
        muzzle(a, LILAC, BLACK);
        pair(a, EAR, 3.3, 7.4, 2.8, 1.3, 3.4, 2.2, DARK);
        pair(a, EAR, 2.8, 10.2, 2.8, 1.2, 1, 2.2, DARK);
        a.add(c(-2.7, 4.6, 2.4, 5.4, 0.8, 1, GOLD));
        a.add(c(-0.5, 3.7, 3.3, 1, 1, 0.4, GOLD));
        tail(a, VIOLET, LILAC, 1.6, 0.8);
        pet("piesek", "Piesek", a);

        a = animal(0xFF2B2140, 0xFF57467A, 0xFFE8DEFF, 0xFF8CF29A);
        muzzle(a, 0xFFE8DEFF, PINK);
        pointed(a, 0xFF2B2140, PINK, 0xFF2B2140);
        for (int i = 0; i < 2; i++)
            pair(a, HEAD, 2, 5.8 + i * 0.6, 7.3, 2.6, 0.12, 0.1, 0xFFD9D4E8);
        tail(a, 0xFF2B2140, 0xFFE8DEFF, 1.3, 1.5);
        pet("kotek", "Kotek", a);

        a = animal(ORANGE, 0xFFFFF4E6, DBROWN, BLACK);
        muzzle(a, 0xFFFFF4E6, BLACK);
        pair(a, HEAD, 3.4, 5.6, 4, 0.9, 2, 2.6, 0xFFFFF4E6);
        pointed(a, ORANGE, 0xFFFFD9C0, DBROWN);
        tail(a, ORANGE, 0xFFFFF4E6, 3, 0.7);
        pet("lis", "Lisek", a);

        a = animal(0xFFF7F3FF, 0xFFFFFFFF, 0xFFE9DFF5, 0xFF9B2347);
        muzzle(a, 0xFFFFFFFF, PINK);
        pair(a, EAR, 1, 10.8, 3, 1.7, 4.6, 1.2, 0xFFF7F3FF);
        pair(a, EAR, 1.2, 15.4, 3.1, 1.3, 0.7, 1, 0xFFF7F3FF);
        pair(a, EAR, 1.45, 11.3, 4.2, 0.8, 3.8, 0.15, 0xFFF7A8C4);
        soft(a, TAIL, -1.4, 3.6, -5.8, 2.8, 2.8, 2.2, 0xFFFFFFFF);
        pet("krolik", "Króliczek", a);

        a = animal(0xFFF7F3FF, 0xFFFFFFFF, BLACK, BLACK);
        pair(a, HEAD, 0.8, 6.8, 6.9, 2.1, 2.7, 0.14, BLACK);
        a.add(part(EYE, -1.9, 8.3, 7.21, 0.5, 0.5, 0.05, 0xFFFFFFFF));
        a.add(part(EYE, 1.4, 8.3, 7.21, 0.5, 0.5, 0.05, 0xFFFFFFFF));
        muzzle(a, 0xFFFFFFFF, BLACK);
        roundEars(a, BLACK, DGREY);
        soft(a, BODY, -2.75, 1.9, 0.2, 5.5, 4.65, 2.2, BLACK);
        soft(a, TAIL, -1, 4, -5.2, 2, 2, 1.8, BLACK);
        pet("panda", "Panda", a);

        a = animal(0xFFF2A0B5, 0xFFF8C4D2, 0xFFC9617F, BLACK);
        soft(a, HEAD, -1.8, 5.6, 6.6, 3.6, 2.2, 1.4, 0xFFE58AA2);
        pair(a, HEAD, 0.5, 6.3, 8, 0.6, 0.9, 0.15, 0xFF8E3650);
        pointed(a, 0xFFF2A0B5, 0xFFE58AA2, 0xFFC9617F);
        a.add(part(TAIL, -0.35, 4.6, -5, 0.7, 0.7, 1.2, 0xFFC9617F));
        a.add(part(TAIL, -0.35, 5.2, -5.3, 0.7, 1, 0.6, 0xFFC9617F));
        pet("swinka", "Świnka", a);

        a = animal(0xFFA9713F, 0xFFC99561, DBROWN, BLACK);
        soft(a, HEAD, -2.4, 5.1, 5.8, 4.8, 3, 2.6, 0xFF8F5C30);
        pair(a, HEAD, 0.7, 6.9, 8.4, 0.7, 0.6, 0.15, DBROWN);
        roundEars(a, 0xFF8F5C30, DBROWN);
        soft(a, HEAD, -1.4, 11, 2.8, 2.8, 2.4, 2.8, ORANGE);
        a.add(part(HEAD, -0.3, 13.4, 4, 0.6, 0.8, 0.6, DGREEN));
        a.add(part(HEAD, 0.1, 14, 3.6, 1.4, 0.3, 1.2, GREEN));
        pet("kapibara", "Kapibara", a);

        a = animal(0xFFF7F3FF, 0xFFFFFFFF, LILAC, DBLUE);
        muzzle(a, 0xFFFFE3EF, 0xFFC9617F);
        pointed(a, 0xFFF7F3FF, PINK, 0xFFF7F3FF);
        for (int i = 0; i < 4; i++)
            a.add(part(HEAD, -0.6 + i * 0.12, 11 + i, 5, 1.2 - i * 0.24, 1, 1.2 - i * 0.24, i % 2 == 0 ? GOLD : 0xFFFFE38A));
        int[] mane = {PINK, LILAC, CYAN, VIOLET};
        for (int i = 0; i < 4; i++)
            soft(a, HEAD, -0.9, 10.4 - i * 1.7, 2.2 - i * 0.9, 1.8, 1.8, 2, mane[i]);
        tail(a, PINK, CYAN, 2.2, -0.6);
        pet("jednorozec", "Jednorożec", a);

        a = animal(0xFFF0D2A8, 0xFFFFE9C9, BROWN, BLACK);
        muzzle(a, 0xFFFFE9C9, BLACK);
        roundEars(a, BROWN, TAN);
        for (int i = 0; i < 5; i++)
            for (int j = 0; j < 5; j++) {
                a.add(c(-2.8 + j * 1.2, 6 + (i + j) % 2 * 0.4, -4.4 + i * 1.3, 0.8, 1.5, 0.8, (i + j) % 2 == 0 ? BROWN : DBROWN));
                if (i < 4)
                    a.add(part(HEAD, -3 + j * 1.3, 10.8 + (i + j) % 2 * 0.3, 1.2 + i * 1.1, 0.8, 1.2, 0.8, (i + j) % 2 == 0 ? DBROWN : BROWN));
            }
        pet("jez", "Jeżyk", a);

        a = animal(0xFF6FCF6A, 0xFFE3EFA6, 0xFF3F9A45, BLACK);
        soft(a, BODY, -3.6, 3.6, -4.8, 7.2, 3.8, 7, BROWN);
        soft(a, BODY, -2.6, 6.6, -3.8, 5.2, 1.8, 5, 0xFF9A6436);
        a.add(c(-1.2, 8.4, -2.4, 2.4, 0.2, 2.2, DGREEN));
        a.add(part(TAIL, -0.5, 2.6, -5.8, 1, 1, 1.8, 0xFF6FCF6A));
        pet("zolw", "Żółwik", a);

        a = animal(0xFFF7A8C4, 0xFFFFD3E1, 0xFFE884A8, BLACK);
        for (int i = 0; i < 3; i++) {
            pair(a, EAR, 3.4, 6.4 + i * 1.7, 3.6 - i * 0.3, 1.8, 0.7, 0.8, PINK);
            pair(a, EAR, 5.2, 6.7 + i * 1.9, 3.6 - i * 0.3, 0.9, 0.9, 0.8, 0xFFD9457A);
        }
        a.add(part(HEAD, -1, 5.9, 7, 2, 0.25, 0.12, 0xFF8E3650));
        tail(a, 0xFFF7A8C4, PINK, 1.6, 0.2);
        pet("aksolotl", "Aksolotl", a);

        a = bird(0xFF242038, WHITE, ORANGE, ORANGE);
        a.add(part(HEAD, -2.4, 7.6, 3.05, 4.8, 3.6, 0.12, WHITE));
        pair(a, BODY, 2.9, 2.6, -1.4, 0.8, 4, 2.4, 0xFF242038);
        soft(a, BODY, -3.3, 6.4, -2.9, 6.6, 1.1, 6, RED);
        a.add(c(0.6, 3.8, 3, 1.4, 2.8, 0.4, RED));
        pet("pingwin", "Pingwinek", a);

        a = bird(0xFFFFD43B, 0xFFFFEA8A, ORANGE, ORANGE);
        pair(a, BODY, 2.9, 3, -2, 0.8, 3, 3.6, DGOLD);
        a.add(part(EAR, -0.4, 12.4, -0.4, 0.8, 1.6, 0.8, 0xFFFFD43B));
        a.add(part(EAR, 0.4, 13.4, -0.4, 0.8, 0.8, 0.8, 0xFFFFD43B));
        soft(a, TAIL, -1.4, 3.4, -4.4, 2.8, 2.2, 2, 0xFFFFD43B);
        pet("kaczka", "Kaczuszka", a);

        a = new ArrayList<>();
        soft(a, BODY, -4, 0.8, -3.2, 8, 5, 6.4, 0xFF6FCF6A);
        a.add(c(-2.8, 1.2, 3.2, 5.6, 2.4, 0.2, 0xFFE3EFA6));
        for (int s : new int[]{-1, 1}) soft(a, HEAD, s < 0 ? -3.8 : 0.8, 5, 0, 3, 3, 3, 0xFF6FCF6A);
        eyes(a, 1.7, 6, 3, BLACK);
        a.add(c(-2, 4, 3.2, 4, 0.3, 0.2, DGREEN));
        pair(a, BODY, 2.5, 3.8, 3.2, 1, 0.7, 0.15, 0xFFF28FB0);
        pair(a, LA, 3.4, 0, -3.6, 2, 2, 4, 0xFF3F9A45);
        pair(a, LA, 1.4, 0, 2, 1.6, 0.8, 2.2, 0xFF3F9A45);
        pet("zabka", "Żabka", a);

        a = new ArrayList<>();
        soft(a, BODY, -2.4, 1.6, -2.4, 4.8, 5.4, 4.8, 0xFFF6E7CE);
        eyes(a, 0.7, 3.8, 2.4, BLACK);
        pair(a, BODY, 1.6, 3.2, 2.4, 0.7, 0.5, 0.12, 0xFFF28FB0);
        soft(a, HEAD, -5.2, 6.6, -5.2, 10.4, 2.6, 10.4, RED);
        soft(a, HEAD, -3.8, 9, -3.8, 7.6, 2.2, 7.6, RED);
        double[][] dots = {{-3, 11.2, -1, 2, 0.2, 2}, {1, 11.2, 0.6, 1.6, 0.2, 1.6}, {-3.6, 7.2, 5.2, 1.8, 1.4, 0.15},
                {1.8, 7.6, 5.2, 1.4, 1.2, 0.15}, {5.2, 7.2, -1, 0.15, 1.4, 1.8}, {-5.35, 7.2, 0, 0.15, 1.4, 1.8}};
        for (double[] d : dots) a.add(part(HEAD, d[0], d[1], d[2], d[3], d[4], d[5], WHITE));
        pair(a, LA, 0.4, 0, -1, 1.5, 1.8, 2.2, BROWN);
        pet("grzybek", "Grzybek", a);

        a = new ArrayList<>();
        soft(a, BODY, -3, 3, -2.2, 6, 5, 4.4, 0xFFC9CFDC);
        a.add(c(-1.5, 4.3, 2.2, 3, 2.4, 0.2, DGREY));
        a.add(part(EYE, -0.5, 5, 2.4, 1, 1, 0.2, PINK));
        a.add(c(-1, 8, -1, 2, 0.6, 2, DGREY));
        soft(a, HEAD, -3.8, 8.5, -2.8, 7.6, 5.2, 5.6, 0xFFC9CFDC);
        a.add(part(HEAD, -3, 9.4, 2.8, 6, 3.2, 0.2, BLACK));
        pair(a, EYE, 0.9, 10.2, 3, 1.3, 1.5, 0.15, CYAN);
        a.add(part(EAR, -0.3, 13.7, -0.3, 0.6, 1.8, 0.6, DGREY));
        soft(a, EAR, -0.9, 15.4, -0.9, 1.8, 1.6, 1.8, RED);
        pair(a, HEAD, 3.8, 9.8, -1, 0.8, 2.4, 2, VIOLET);
        pair(a, BODY, 3.2, 3.6, -0.8, 1.2, 3.4, 1.6, DGREY);
        pair(a, LA, 0.6, 0, -1, 1.8, 1, 2.6, DGREY);
        pair(a, BODY, 0.9, 1, -0.6, 1.2, 2, 1.2, GREY);
        pet("robot", "Robocik", a);

        a = new ArrayList<>();
        soft(a, BODY, -3, 2.6, -3, 6, 5.4, 5.4, BROWN);
        a.add(c(-2, 3, 2.4, 4, 3.4, 0.2, TAN));
        soft(a, HEAD, -3.6, 6.6, -2.8, 7.2, 5.4, 5.8, BROWN);
        pair(a, HEAD, 0.2, 7.8, 3, 2.8, 2.8, 0.15, 0xFFFFF4E6);
        eyes(a, 1, 8.4, 3.15, BLACK);
        soft(a, HEAD, -0.6, 7.2, 2.8, 1.2, 1.4, 1.2, ORANGE);
        pair(a, EAR, 2.2, 11.6, -0.6, 1.4, 1.8, 1.2, DBROWN);
        pair(a, BODY, 0.6, 1.8, -0.4, 1.2, 0.9, 1.6, ORANGE);
        flaps(a, 5.4, BROWN, DBROWN);
        pet("sowa", "Sówka", a);

        a = new ArrayList<>();
        soft(a, BODY, -2.6, 3.6, -4.6, 5.2, 5, 3, GOLD);
        soft(a, BODY, -2.8, 3.4, -2, 5.6, 5.4, 1.6, BLACK);
        soft(a, BODY, -2.7, 3.5, -0.6, 5.4, 5.2, 1.6, GOLD);
        soft(a, HEAD, -3, 3.4, 0.8, 6, 5.8, 4.4, 0xFFFFD43B);
        eyes(a, 0.9, 6, 5.2, BLACK);
        pair(a, HEAD, 1.9, 5.2, 5.2, 0.8, 0.5, 0.12, 0xFFF28FB0);
        pair(a, EAR, 1, 9.2, 3.2, 0.4, 1.8, 0.4, BLACK);
        pair(a, EAR, 0.8, 10.8, 3, 0.9, 0.9, 0.9, BLACK);
        a.add(c(-0.4, 5.4, -5.6, 0.8, 0.8, 1.2, BLACK));
        flaps(a, 8, 0xFFDDF4FF, 0xFFF5FCFF);
        pet("pszczolka", "Pszczółka", a);

        a = new ArrayList<>();
        soft(a, HEAD, -3, 3.6, -2.6, 6, 5.8, 5.2, 0xFF2B2140);
        eyes(a, 0.8, 6.2, 2.6, RED);
        pair(a, HEAD, 0.5, 4.8, 2.6, 0.5, 0.9, 0.2, WHITE);
        for (int i = 0; i < 3; i++)
            pair(a, EAR, 1.2 + i * 0.3, 9 + i * 0.8, -0.4, 1.8 - i * 0.6, 0.85, 1, 0xFF2B2140);
        flaps(a, 6, DARK, VIOLET);
        pet("nietoperek", "Nietoperek", a);

        a = bird(0xFFF5812A, 0xFFFFD43B, GOLD, GOLD);
        for (int i = 0; i < 3; i++)
            a.add(part(EAR, -0.5, 12.2 + i * 0.9, -0.2 - i * 0.7, 1, 1.1, 1, i == 2 ? GOLD : RED));
        for (int x = -1; x <= 1; x++)
            for (int i = 0; i < 3; i++)
                a.add(part(TAIL, x * (1.2 + i * 0.4) - 0.5, 3.4 - i * 0.5, -4.6 - i * 1.6, 1, 0.8, 2, i == 2 ? GOLD : RED));
        flaps(a, 5, RED, GOLD);
        pet("feniksik", "Feniksik", a);

        a = new ArrayList<>();
        soft(a, BODY, -6, 4, -6, 12, 1.8, 12, 0xFFC9CFDC);
        soft(a, BODY, -4.4, 2.8, -4.4, 8.8, 1.4, 8.8, DGREY);
        a.add(c(-3, 5.7, -3, 6, 0.6, 6, DGREY));
        soft(a, HEAD, -2.6, 6, -2.4, 5.2, 4.4, 4.8, 0xFF8CF29A);
        eyes(a, 0.6, 7.6, 2.4, BLACK);
        pair(a, EAR, 1.2, 10.2, -0.3, 0.4, 1.6, 0.4, 0xFF8CF29A);
        pair(a, EAR, 1, 11.6, -0.5, 0.8, 0.8, 0.8, PINK);
        for (int i = 0; i < 8; i++) {
            double r = i * Math.PI / 4;
            a.add(c(Math.cos(r) * 5.8 - 0.6, 4.3, Math.sin(r) * 5.8 - 0.6, 1.2, 1.2, 1.2, i % 2 == 0 ? CYAN : PINK));
        }
        pet("ufo", "UFO", a);

        a = bird(VIOLET, LILAC, DARK, DARK);
        a.removeIf(q -> q.anim() == LA || q.anim() == LB);
        pair(a, LA, 0.8, 0, -1, 1.8, 1.6, 2.4, DARK);
        for (int i = 0; i < 3; i++)
            pair(a, EAR, 1.6 + i * 0.3, 12 + i * 0.7, -0.6, 1.3 - i * 0.35, 0.8, 1.2, PINK);
        tail(a, VIOLET, PINK, 2, -0.4);
        flaps(a, 5.6, DARK, PINK);
        pet("smok", "Smoczek", a);

        a = new ArrayList<>();
        soft(a, HEAD, -3.6, 4, -3.2, 7.2, 7, 6.4, 0xFFF7F3FF);
        eyes(a, 1.1, 7, 3.2, BLACK);
        pair(a, HEAD, 2.2, 6.2, 3.2, 0.9, 0.6, 0.12, 0xFFF28FB0);
        a.add(part(HEAD, -0.6, 5.6, 3.2, 1.2, 0.9, 0.15, 0xFF6B4A8A));
        soft(a, TAIL, -2.6, 2.6, -3.6, 5.2, 2, 4.6, LILAC);
        soft(a, TAIL, -1.6, 1.4, -4.8, 3.2, 1.6, 3.2, LILAC);
        pair(a, BODY, 3.4, 5.4, -0.8, 1.4, 1.6, 2, 0xFFF7F3FF);
        pet("duszek", "Duszek", a);
    }
}
