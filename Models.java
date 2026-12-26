package pl.pendzi.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Własne modele Pendzi zbudowane z kolorowych klocków. Jednostką jest piksel skina.
 * Kosmetyki: układ modelu gracza (y w dół, 0 to szyja, plecy to +z). Pety: y w górę, przód to +z.
 */
class Models {
    record Cube(float x, float y, float z, float w, float h, float d, int color, int anim) {}
    record Item(String id, String name, String slot, List<Cube> cubes) {}

    static final int STILL = 0, WING_L = 1, WING_R = 2, LEG_A = 3, LEG_B = 4, TAIL = 5;
    static final int HEAD = 0, BODY = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5;
    static final float[][] PIVOTS = {{0, 0, 0}, {0, 0, 0}, {-5, 2, 0}, {5, 2, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}};

    private static final int VIOLET = 0xFF8B5CF6, DARK = 0xFF4C1D95, LILAC = 0xFFC4A7FF, PINK = 0xFFE879C8,
            WHITE = 0xFFF5F0FF, NIGHT = 0xFF1E1233, BLACK = 0xFF0F0A18;

    static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    static final Map<String, Item> PETS = new LinkedHashMap<>();

    static int part(Cube c, String slot) {
        return switch (slot) {
            case "head" -> HEAD;
            case "boots" -> c.x + c.w / 2 < 0 ? LEG_R : LEG_L;
            case "gloves" -> c.x + c.w / 2 < 0 ? ARM_R : ARM_L;
            default -> BODY;
        };
    }

    private static Cube c(float x, float y, float z, float w, float h, float d, int color) {
        return new Cube(x, y, z, w, h, d, color, STILL);
    }

    private static void item(String id, String name, String slot, List<Cube> cubes) {
        ITEMS.put(id, new Item(id, name, slot, cubes));
    }

    /** Skrzydło z mapy pikseli, odbite na obie strony. L = jasny, V = fiolet, D = ciemny, P = róż. */
    private static List<Cube> wings(String... rows) {
        List<Cube> list = new ArrayList<>();
        for (int r = 0; r < rows.length; r++)
            for (int i = 0; i < rows[r].length(); i++) {
                int color = switch (rows[r].charAt(i)) {
                    case 'L' -> LILAC;
                    case 'V' -> VIOLET;
                    case 'D' -> DARK;
                    case 'P' -> PINK;
                    case 'N' -> NIGHT;
                    case 'W' -> WHITE;
                    default -> 0;
                };
                if (color == 0) continue;
                list.add(new Cube(1 + i, r - 5, 2.6f, 1, 1, 0.8f, color, WING_L));
                list.add(new Cube(-2 - i, r - 5, 2.6f, 1, 1, 0.8f, color, WING_R));
            }
        return list;
    }

    static {
        item("aniol", "Fioletowe anielskie", "wings", wings(
                "..........WWW...",
                "........WWLLLW..",
                "......WWLLLLLLW.",
                "....WWLLLVVLLLW.",
                "..WWLLLVVVVVLLLW",
                "WWLLLVVVVVDVVLLW",
                "LLLVVVVDVVDVVVLL",
                "VVVVDVVDVDD.VVVL",
                ".VDDVVDD.VD..VVV",
                ".DD.VDD..D....VV",
                "....DD.........D",
                "....D..........."));
        item("smocze", "Smocze Pendzi", "wings", wings(
                "............DD..",
                ".........DDDVD..",
                "......DDDVVVVD..",
                "...DDDVVVDNVND..",
                "DDDVVVDNNDNNVND.",
                "VVDNNNDNNNDNNND.",
                "DNNNNNNDNNDNNNND",
                "DNNNNNNDNNNDN.ND",
                "DNN.NNN.DN..D..D",
                "D....N...D......"));
        item("motyl", "Motyle", "wings", wings(
                "......PPPP..",
                "....PPVVVVP.",
                "..PPVVLLVVVP",
                ".PVVLWWLVVVP",
                "PVVVLLLVVVP.",
                ".PVVVVVVPP..",
                "..PPVVVP....",
                ".PVVLVVVP...",
                ".PVLWLVP....",
                "..PVVVP.....",
                "...PPP......"));

        List<Cube> halo = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            halo.add(c((float) Math.cos(a) * 4 - 0.75f, -11.5f, (float) Math.sin(a) * 4 - 0.75f, 1.5f, 1, 1.5f,
                    i % 4 == 0 ? WHITE : i % 2 == 0 ? LILAC : VIOLET));
        }
        item("aureola", "Aureola", "head", halo);
        item("uszy", "Uszy królika", "head", List.of(
                c(-4, -15, -1, 2.5f, 7, 1.5f, WHITE), c(-3.4f, -14, -1.2f, 1.3f, 5.5f, 0.3f, PINK),
                c(1.5f, -15, -1, 2.5f, 7, 1.5f, WHITE), c(2.1f, -14, -1.2f, 1.3f, 5.5f, 0.3f, PINK)));
        item("korona", "Korona Pendzi", "head", List.of(
                c(-4.5f, -10, -4.5f, 9, 2, 1, VIOLET), c(-4.5f, -10, 3.5f, 9, 2, 1, VIOLET),
                c(-4.5f, -10, -3.5f, 1, 2, 7, VIOLET), c(3.5f, -10, -3.5f, 1, 2, 7, VIOLET),
                c(-4.5f, -12, -4.5f, 1.5f, 2, 1, LILAC), c(-0.75f, -13, -4.5f, 1.5f, 3, 1, LILAC),
                c(3, -12, -4.5f, 1.5f, 2, 1, LILAC), c(-0.5f, -9.5f, -5, 1, 1, 0.6f, PINK),
                c(-4.5f, -12, 3.5f, 1.5f, 2, 1, LILAC), c(3, -12, 3.5f, 1.5f, 2, 1, LILAC)));
        item("rogi", "Rogi", "head", List.of(
                c(-5, -9, -2, 2, 2, 2, DARK), c(-6, -11, -2, 1.5f, 2.5f, 1.5f, VIOLET), c(-6, -12.5f, -2, 1, 1.5f, 1, PINK),
                c(3, -9, -2, 2, 2, 2, DARK), c(4.5f, -11, -2, 1.5f, 2.5f, 1.5f, VIOLET), c(5, -12.5f, -2, 1, 1.5f, 1, PINK)));

        List<Cube> boots = new ArrayList<>();
        for (float x : new float[]{-4.3f, -0.1f}) {
            boots.add(c(x, 8, -2.4f, 4.4f, 4.4f, 4.8f, VIOLET));
            boots.add(c(x - 0.1f, 8, -2.5f, 4.6f, 1, 5, LILAC));
            boots.add(c(x, 11.4f, -3.2f, 4.4f, 1.1f, 1, DARK));
            float side = x < -1 ? x - 0.8f : x + 4.4f;
            boots.add(c(side, 8.5f, 0, 0.8f, 1, 3.5f, WHITE));
            boots.add(c(side, 9.5f, 1, 0.8f, 1, 2, LILAC));
        }
        item("buty", "Skrzydlate buty", "boots", boots);
        List<Cube> gloves = new ArrayList<>();
        for (float x : new float[]{-8.3f, 3.9f}) {
            gloves.add(c(x, 7, -2.4f, 4.4f, 5.3f, 4.8f, DARK));
            gloves.add(c(x - 0.1f, 7, -2.5f, 4.6f, 1.2f, 5, LILAC));
            gloves.add(c(x + 1.4f, 9, -2.7f, 1.6f, 1.6f, 0.4f, PINK));
        }
        item("rekawice", "Rękawice", "gloves", gloves);
        item("tarcza", "Tarcza na plecach", "back", List.of(
                c(-5, 1, 2.3f, 10, 8, 1, VIOLET), c(-4, 9, 2.3f, 8, 2, 1, VIOLET), c(-2.5f, 11, 2.3f, 5, 1.5f, 1, VIOLET),
                c(-5, 1, 3.3f, 10, 1, 0.4f, LILAC), c(-5, 2, 3.3f, 1, 7, 0.4f, LILAC), c(4, 2, 3.3f, 1, 7, 0.4f, LILAC),
                c(-1.8f, 3, 3.3f, 1.2f, 6, 0.5f, WHITE), c(-0.6f, 3, 3.3f, 2.4f, 1.2f, 0.5f, WHITE),
                c(1, 4.2f, 3.3f, 1.2f, 1.8f, 0.5f, WHITE), c(-0.6f, 6, 3.3f, 2.4f, 1.2f, 0.5f, WHITE)));

        PETS.put("piesek", new Item("piesek", "Piesek", "pet", dog(VIOLET, LILAC, false)));
        PETS.put("kotek", new Item("kotek", "Kotek", "pet", dog(NIGHT, PINK, true)));
        PETS.put("smok", new Item("smok", "Smoczek", "pet", dragon()));
        PETS.put("duszek", new Item("duszek", "Duszek", "pet", List.of(
                c(-3, 4, -3, 6, 6, 6, WHITE), c(-2, 10, -2, 4, 1, 4, LILAC), c(-3, 2, -3, 2, 2, 6, LILAC),
                c(1, 2, -3, 2, 2, 6, LILAC), c(-2, 7, 2.9f, 1, 2, 0.3f, BLACK), c(1, 7, 2.9f, 1, 2, 0.3f, BLACK),
                c(-0.5f, 5.5f, 2.9f, 1, 1, 0.3f, PINK))));
    }

    private static List<Cube> dog(int body, int accent, boolean cat) {
        List<Cube> list = new ArrayList<>(List.of(
                c(-2.5f, 3, -4, 5, 4, 8, body), c(-2.7f, 5.5f, 2.6f, 5.4f, 1.6f, 1.2f, accent),
                c(-3, 5, 3, 6, 5, 4, body), c(-3, 10, 4, 2, cat ? 2.5f : 2, 1.5f, accent),
                c(1, 10, 4, 2, cat ? 2.5f : 2, 1.5f, accent), c(-2, 7.5f, 7, 1, 1.2f, 0.3f, cat ? 0xFF7CFF8A : BLACK),
                c(1, 7.5f, 7, 1, 1.2f, 0.3f, cat ? 0xFF7CFF8A : BLACK),
                c(-1.2f, 5, 7, 2.4f, 2, cat ? 0.6f : 1.8f, LILAC), c(-0.5f, 6.3f, cat ? 7.6f : 8.8f, 1, 0.8f, 0.3f, BLACK)));
        list.add(new Cube(-2.5f, 0, 2, 1.6f, 3, 1.6f, accent, LEG_A));
        list.add(new Cube(0.9f, 0, 2, 1.6f, 3, 1.6f, accent, LEG_B));
        list.add(new Cube(-2.5f, 0, -3.6f, 1.6f, 3, 1.6f, accent, LEG_B));
        list.add(new Cube(0.9f, 0, -3.6f, 1.6f, 3, 1.6f, accent, LEG_A));
        list.add(new Cube(-0.6f, 6, -5.2f, 1.2f, cat ? 5 : 3.5f, 1.2f, accent, TAIL));
        return list;
    }

    private static List<Cube> dragon() {
        List<Cube> list = new ArrayList<>(List.of(
                c(-2, 3, -3, 4, 4, 6, VIOLET), c(-1.6f, 3, -2.5f, 3.2f, 0.6f, 5.4f, LILAC),
                c(-2.5f, 6, 2, 5, 4, 4, VIOLET), c(-1.5f, 6, 6, 3, 2, 2, DARK),
                c(-2.2f, 10, 2.5f, 1, 2, 1, PINK), c(1.2f, 10, 2.5f, 1, 2, 1, PINK),
                c(-1.8f, 8.3f, 6, 1, 1, 0.3f, 0xFFFFE066), c(0.8f, 8.3f, 6, 1, 1, 0.3f, 0xFFFFE066),
                c(-1, 3.5f, -6, 2, 2, 3, DARK), c(-0.6f, 4, -8.5f, 1.2f, 1.2f, 2.5f, PINK)));
        for (int i = 0; i < 7; i++) {
            float height = 1 + (i < 4 ? i : 7 - i) * 0.8f;
            list.add(new Cube(2 + i, 6, -1, 1, height, 0.6f, i % 2 == 0 ? DARK : PINK, WING_L));
            list.add(new Cube(-3 - i, 6, -1, 1, height, 0.6f, i % 2 == 0 ? DARK : PINK, WING_R));
        }
        return list;
    }
}
