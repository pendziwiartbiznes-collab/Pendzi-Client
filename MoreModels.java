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

    /** Czworonóg: tułów, głowa z oczami i cztery łapy. */
    private static List<Models.Cube> animal(int body, int belly, int legs, int eye) {
        return new ArrayList<>(List.of(
                c(-2.5, 3, -4, 5, 4.2, 7, body), c(-2, 2.8, -3.5, 4, 0.5, 6, belly),
                c(-3, 5, 2.5, 6, 5, 4.5, body), c(-1.8, 5, 6.8, 3.6, 2, 0.6, belly),
                c(-2.1, 7.6, 7, 1.1, 1.3, 0.3, eye), c(0.999, 7.6, 7, 1.1, 1.3, 0.3, eye),
                part(Models.LEG_A, -2.5, 0, 1.2, 1.6, 3, 1.6, legs), part(Models.LEG_B, 0.9, 0, 1.2, 1.6, 3, 1.6, legs),
                part(Models.LEG_B, -2.5, 0, -3.6, 1.6, 3, 1.6, legs), part(Models.LEG_A, 0.9, 0, -3.6, 1.6, 3, 1.6, legs)));
    }

    /** Mały dwunożny zwierzak. */
    private static List<Models.Cube> biped(int body, int belly, int feet, int beak) {
        return new ArrayList<>(List.of(
                c(-3, 2, -2.5, 6, 6, 5, body), c(-2, 2.4, 2.4, 4, 4.6, 0.4, belly), c(-3, 8, -2.5, 6, 5, 5, body),
                c(-2, 10.4, 2.5, 1, 1.3, 0.3, BLACK), c(1, 10.4, 2.5, 1, 1.3, 0.3, BLACK),
                c(-1.2, 8.8, 2.5, 2.4, 1.1, 1.6, beak),
                part(Models.LEG_A, -2.4, 0, -0.5, 1.8, 2, 2.6, feet), part(Models.LEG_B, 0.6, 0, -0.5, 1.8, 2, 2.6, feet)));
    }

    private static void flaps(List<Models.Cube> list, double y, double h, int color) {
        list.add(part(Models.WING_L, 2, y, -2, 4.5, h, 3.5, color));
        list.add(part(Models.WING_R, -6.5, y, -2, 4.5, h, 3.5, color));
    }

    private static void pets() {
        List<Models.Cube> a = animal(ORANGE, WHITE, DBROWN, BLACK);
        a.addAll(List.of(c(-3, 10, 3.5, 2, 2.6, 1.4, ORANGE), c(1, 10, 3.5, 2, 2.6, 1.4, ORANGE),
                part(Models.TAIL, -1.4, 4.5, -8.5, 2.8, 2.8, 4.8, ORANGE), part(Models.TAIL, -1.1, 4.8, -10.4, 2.2, 2.2, 2, WHITE),
                c(-0.6, 6.4, 7.3, 1.2, 0.9, 0.3, BLACK)));
        pet("lis", "Lisek", a);

        a = animal(WHITE, 0xFFFFFFFF, WHITE, DRED);
        a.addAll(List.of(c(-2.4, 10, 3.5, 1.6, 5, 1.2, WHITE), c(0.8, 10, 3.5, 1.6, 5, 1.2, WHITE),
                c(-2, 10.5, 4.7, 0.8, 4, 0.2, PINK), c(1.2, 10.5, 4.7, 0.8, 4, 0.2, PINK),
                c(-1.4, 5, -6, 2.8, 2.8, 2.2, WHITE), c(-0.5, 6.4, 7.4, 1, 0.8, 0.3, PINK)));
        pet("krolik", "Króliczek", a);

        a = animal(WHITE, 0xFFFFFFFF, BLACK, BLACK);
        a.addAll(List.of(c(-3.6, 9.4, 3, 2.4, 2.4, 1.6, BLACK), c(1.2, 9.4, 3, 2.4, 2.4, 1.6, BLACK),
                c(-2.7, 7, 6.95, 2.2, 2.4, 0.2, BLACK), c(0.5, 7, 6.95, 2.2, 2.4, 0.2, BLACK),
                c(-1.7, 7.9, 7.2, 0.5, 0.5, 0.2, WHITE), c(1.2, 7.9, 7.2, 0.5, 0.5, 0.2, WHITE),
                c(-2.6, 3, 1, 5.2, 4.4, 2.2, BLACK), c(-0.6, 6.2, 7.3, 1.2, 0.9, 0.3, BLACK)));
        pet("panda", "Panda", a);

        a = animal(0xFFF2A0B5, 0xFFF8C4D2, 0xFFD97A93, BLACK);
        a.addAll(List.of(c(-1.5, 5.4, 7, 3, 2, 1, 0xFFE58AA2), c(-0.9, 6, 8, 0.6, 0.8, 0.2, DRED),
                c(0.3, 6, 8, 0.6, 0.8, 0.2, DRED), c(-3, 10, 4, 2, 1.4, 1, 0xFFD97A93),
                c(1, 10, 4, 2, 1.4, 1, 0xFFD97A93), part(Models.TAIL, -0.5, 6, -5, 1, 2, 1, 0xFFD97A93)));
        pet("swinka", "Świnka", a);

        a = animal(0xFFA9713F, TAN, DBROWN, BLACK);
        a.addAll(List.of(c(-2.4, 4.6, 6.8, 4.8, 3, 1.6, 0xFF8F5C30), c(-0.8, 6.6, 8.4, 1.6, 0.8, 0.2, BLACK),
                c(-2.8, 10, 3.4, 1.4, 1, 1, DBROWN), c(1.4, 10, 3.4, 1.4, 1, 1, DBROWN),
                c(-1.2, 10, 4, 2.4, 2.2, 2.4, ORANGE), c(-0.3, 12.2, 5, 0.6, 0.8, 0.6, DGREEN)));
        pet("kapibara", "Kapibara", a);

        a = animal(WHITE, 0xFFFFFFFF, WHITE, DBLUE);
        a.addAll(List.of(c(-0.5, 10, 5.5, 1, 2, 1, GOLD), c(-0.3, 12, 5.6, 0.6, 1.6, 0.6, GOLD),
                c(-2.6, 10, 3.4, 1.4, 1.8, 1, WHITE), c(1.2, 10, 3.4, 1.4, 1.8, 1, WHITE),
                c(-1, 9.6, 1.6, 2, 1.4, 2, PINK), c(-1, 7, 1.2, 2, 2.6, 1.4, LILAC), c(-1, 7, -0.2, 2, 1, 1.4, CYAN),
                part(Models.TAIL, -1, 3, -6.5, 2, 4, 2.4, PINK), part(Models.TAIL, -0.8, 1.6, -7.8, 1.6, 3, 1.6, LILAC)));
        pet("jednorozec", "Jednorożec", a);

        a = animal(TAN, 0xFFF0D2A8, DBROWN, BLACK);
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 5; j++)
                a.add(c(-2.9 + j * 1.25, 7 + (i + j) % 2 * 0.5, -4.2 + i * 1.7, 0.9, 1.4, 1, (i + j) % 2 == 0 ? BROWN : DBROWN));
        a.add(c(-0.6, 6.4, 7.3, 1.2, 0.9, 0.5, BLACK));
        pet("jez", "Jeżyk", a);

        a = animal(GREEN, 0xFFCBE08A, DGREEN, BLACK);
        a.addAll(List.of(c(-3.6, 5, -4.4, 7.2, 3, 6.6, DBROWN), c(-2.6, 8, -3.6, 5.2, 1.4, 5, BROWN),
                c(-1.2, 9.4, -2.2, 2.4, 0.4, 2.2, DGREEN), part(Models.TAIL, -0.5, 4, -5.5, 1, 1, 1.6, GREEN)));
        pet("zolw", "Żółwik", a);

        a = animal(0xFFF7A8C4, 0xFFFFD3E1, 0xFFF7A8C4, BLACK);
        for (int s : new int[]{-1, 1})
            for (int i = 0; i < 3; i++)
                a.add(c(s < 0 ? -5 : 3, 6 + i * 1.6, 3.5, 2, 0.9, 0.9, PINK));
        a.add(part(Models.TAIL, -0.6, 4, -8, 1.2, 3, 4.2, PINK));
        pet("aksolotl", "Aksolotl", a);

        a = biped(BLACK, WHITE, ORANGE, ORANGE);
        a.addAll(List.of(c(-3.8, 3, -1.2, 0.9, 4.4, 2.6, BLACK), c(2.9, 3, -1.2, 0.9, 4.4, 2.6, BLACK),
                c(-3.2, 7.4, -2.7, 6.4, 1.2, 5.4, RED), c(0.8, 5, 2.7, 1.4, 2.6, 0.4, RED)));
        pet("pingwin", "Pingwinek", a);

        a = biped(GOLD, 0xFFFFE28A, ORANGE, ORANGE);
        a.addAll(List.of(c(-3.6, 3.5, -2, 0.7, 3.2, 3.6, DGOLD), c(2.9, 3.5, -2, 0.7, 3.2, 3.6, DGOLD),
                c(-0.5, 13, -0.5, 1, 1.4, 1, GOLD), c(-1.4, 3, -4, 2.8, 2.4, 1.6, GOLD)));
        pet("kaczka", "Kaczuszka", a);

        pet("zabka", "Żabka", List.of(c(-3.5, 1.5, -3, 7, 5, 6, GREEN), c(-2.5, 1.6, 3, 5, 2.5, 0.3, 0xFFCBE08A),
                c(-3.4, 6.5, 0.5, 2.6, 2.4, 2.4, GREEN), c(0.8, 6.5, 0.5, 2.6, 2.4, 2.4, GREEN),
                c(-2.7, 7, 2.9, 1.2, 1.4, 0.3, BLACK), c(1.5, 7, 2.9, 1.2, 1.4, 0.3, BLACK),
                c(-2, 4.6, 3, 4, 0.5, 0.3, DGREEN), part(Models.LEG_A, -4.5, 0, -2, 2, 2.5, 4, DGREEN),
                part(Models.LEG_B, 2.5, 0, -2, 2, 2.5, 4, DGREEN)));

        pet("grzybek", "Grzybek", List.of(c(-2, 2, -2, 4, 5, 4, 0xFFF2E3C9), c(-5, 7, -5, 10, 2.4, 10, RED),
                c(-3.5, 9.4, -3.5, 7, 1.8, 7, RED), c(-3, 11.2, -1, 2, 0.3, 2, WHITE), c(1, 11.2, 0.5, 1.6, 0.3, 1.6, WHITE),
                c(-4, 7.6, 5, 1.8, 1.4, 0.3, WHITE), c(1.8, 7.8, 5, 1.6, 1.2, 0.3, WHITE),
                c(-1.4, 4.4, 2, 0.9, 1.2, 0.3, BLACK), c(0.5, 4.4, 2, 0.9, 1.2, 0.3, BLACK),
                part(Models.LEG_A, -1.8, 0, -1, 1.4, 2, 2, BROWN), part(Models.LEG_B, 0.4, 0, -1, 1.4, 2, 2, BROWN)));

        pet("robot", "Robocik", List.of(c(-3, 3, -2, 6, 5, 4, GREY), c(-1.5, 4.5, 2, 3, 2, 0.3, VIOLET),
                c(-3.5, 8.5, -2.5, 7, 4.5, 5, GREY), c(-2.8, 9.3, 2.5, 5.6, 2.8, 0.3, BLACK),
                c(-2, 10, 2.8, 1.2, 1.4, 0.2, CYAN), c(0.8, 10, 2.8, 1.2, 1.4, 0.2, CYAN), c(-1, 8, -1, 2, 0.5, 2, DGREY),
                c(-0.3, 13, -0.3, 0.6, 2, 0.6, DGREY), c(-0.8, 15, -0.8, 1.6, 1.4, 1.6, RED),
                c(-4.5, 3.5, -0.8, 1.2, 4, 1.6, DGREY), c(3.3, 3.5, -0.8, 1.2, 4, 1.6, DGREY),
                part(Models.LEG_A, -2.4, 0, -1, 1.8, 3, 2, DGREY), part(Models.LEG_B, 0.6, 0, -1, 1.8, 3, 2, DGREY)));

        a = new ArrayList<>(List.of(c(-3, 3, -3, 6, 6.5, 5.5, BROWN), c(-2, 3.2, 2.5, 4, 3, 0.3, TAN),
                c(-2.6, 6.6, 2.5, 2.4, 2.4, 0.3, WHITE), c(0.2, 6.6, 2.5, 2.4, 2.4, 0.3, WHITE),
                c(-1.9, 7.2, 2.8, 1, 1.2, 0.2, BLACK), c(0.9, 7.2, 2.8, 1, 1.2, 0.2, BLACK),
                c(-0.5, 5.8, 2.6, 1, 1.2, 0.8, ORANGE), c(-3, 9.5, -1, 1.4, 1.6, 1.4, DBROWN),
                c(1.6, 9.5, -1, 1.4, 1.6, 1.4, DBROWN)));
        flaps(a, 5.5, 1, DBROWN);
        pet("sowa", "Sówka", a);

        a = new ArrayList<>(List.of(c(-2.5, 4, -4, 5, 4.6, 2, GOLD), c(-2.6, 3.9, -2, 5.2, 4.8, 1.4, BLACK),
                c(-2.5, 4, -0.6, 5, 4.6, 1.4, GOLD), c(-2.6, 3.9, 0.8, 5.2, 4.8, 1.2, BLACK), c(-2.5, 4, 2, 5, 4.6, 2.4, GOLD),
                c(-1.8, 5.8, 4.4, 1.1, 1.6, 0.3, BLACK), c(0.7, 5.8, 4.4, 1.1, 1.6, 0.3, BLACK),
                c(-1.6, 8.6, 3, 0.4, 2, 0.4, BLACK), c(1.2, 8.6, 3, 0.4, 2, 0.4, BLACK), c(-0.4, 5, -5.2, 0.8, 0.8, 1.2, BLACK)));
        flaps(a, 8.4, 0.5, 0xFFDDF4FF);
        pet("pszczolka", "Pszczółka", a);

        a = new ArrayList<>(List.of(c(-2, 4, -2, 4, 4.5, 4, BLACK), c(-2.4, 8.5, -0.5, 1.4, 2.4, 1, BLACK),
                c(1, 8.5, -0.5, 1.4, 2.4, 1, BLACK), c(-1.4, 6.4, 2, 0.9, 0.9, 0.3, RED), c(0.5, 6.4, 2, 0.9, 0.9, 0.3, RED),
                c(-1, 4.8, 2, 0.4, 0.9, 0.3, WHITE), c(0.6, 4.8, 2, 0.4, 0.9, 0.3, WHITE)));
        flaps(a, 6, 0.5, DARK);
        pet("nietoperek", "Nietoperek", a);

        a = new ArrayList<>(List.of(c(-2, 3, -2.5, 4, 4, 5, ORANGE), c(-2, 6.5, 1, 4, 4, 3.5, RED),
                c(-1.4, 8.3, 4.5, 0.9, 1, 0.3, BLACK), c(0.5, 8.3, 4.5, 0.9, 1, 0.3, BLACK), c(-0.7, 7, 4.5, 1.4, 1, 1.8, GOLD),
                c(-0.5, 10.5, 1.5, 1, 2.6, 1, GOLD), c(-1.6, 10.5, 0.8, 0.8, 1.6, 0.8, ORANGE),
                c(0.8, 10.5, 0.8, 0.8, 1.6, 0.8, ORANGE), part(Models.TAIL, -1.5, 4, -6.5, 3, 1.4, 4, RED),
                part(Models.TAIL, -0.8, 4.2, -9.5, 1.6, 1, 3, GOLD)));
        flaps(a, 5.5, 1, ORANGE);
        pet("feniksik", "Feniksik", a);

        a = new ArrayList<>(List.of(c(-6, 4, -6, 12, 1.6, 12, GREY), c(-4.5, 2.8, -4.5, 9, 1.2, 9, DGREY),
                c(-3, 5.6, -3, 6, 1, 6, DGREY), c(-2, 6.6, -2, 4, 3.4, 4, 0xFF7CFF8A),
                c(-1.3, 8, 2, 0.9, 1.3, 0.3, BLACK), c(0.4, 8, 2, 0.9, 1.3, 0.3, BLACK)));
        for (int i = 0; i < 8; i++) {
            double r = i * Math.PI / 4;
            a.add(c(Math.cos(r) * 6 - 0.7, 4.2, Math.sin(r) * 6 - 0.7, 1.4, 1.2, 1.4, i % 2 == 0 ? CYAN : PINK));
        }
        pet("ufo", "UFO", a);
    }
}
