package pl.pendzi.client;

import org.joml.Matrix3x2f;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Założone kosmetyki i płaski podgląd postaci z przodu lub z tyłu. */
class Cosmetics3D {
    static List<Models.Item> worn() {
        List<Models.Item> list = new ArrayList<>();
        for (String id : PendziClient.config.worn.values()) {
            Models.Item item = Models.ITEMS.get(id);
            if (item != null) list.add(item);
        }
        return list;
    }

    /** Jedna ściana na ekranie: lewy górny róg i dwa boki. tw == 0 oznacza jednolity kolor. */
    private record Face(float x, float y, float ax, float ay, float bx, float by, float depth,
                        Identifier texture, int u, int v, int w, int h, int tw, int th, int color) {}

    /** Obrót postaci i rzut na ekran. */
    private static class View {
        final List<Face> faces = new ArrayList<>();
        final float cos, sin;
        static final float PITCH_COS = (float) Math.cos(0.18), PITCH_SIN = (float) Math.sin(0.18);

        View(float yaw) {
            cos = (float) Math.cos(Math.toRadians(yaw));
            sin = (float) Math.sin(Math.toRadians(yaw));
        }

        float[] project(float[] p) {
            float x = p[0] * cos - p[2] * sin, z = p[0] * sin + p[2] * cos, y = p[1] - 12;
            return new float[]{x, 12 + y * PITCH_COS - z * PITCH_SIN, y * PITCH_SIN + z * PITCH_COS};
        }

        /** Rogi: lewy górny, prawy górny, lewy dolny (patrząc z zewnątrz). Tylne ściany pomijamy. */
        void face(float[] tl, float[] tr, float[] bl, Identifier texture, int u, int v, int w, int h,
                  int tw, int th, int color) {
            float[] a = project(tl), b = project(tr), c = project(bl);
            float ax = b[0] - a[0], ay = b[1] - a[1], bx = c[0] - a[0], by = c[1] - a[1];
            if (ax * by - ay * bx <= 0.0001f) return;
            float depth = (b[2] + c[2]) / 2;
            faces.add(new Face(a[0], a[1], ax, ay, bx, by, depth, texture, u, v, w, h, tw, th, color));
        }

        /** Klocek skina: w, h, d to rozmiar na teksturze, grow powiększa warstwę wierzchnią. */
        void skinBox(Identifier t, float x, float y, float z, int w, int h, int d, int u, int v, float grow) {
            float x0 = x - grow, y0 = y - grow, z0 = z - grow, x1 = x + w + grow, y1 = y + h + grow, z1 = z + d + grow;
            face(p(x0, y0, z0), p(x1, y0, z0), p(x0, y1, z0), t, u + d, v + d, w, h, 64, 64, -1);
            face(p(x1, y0, z1), p(x0, y0, z1), p(x1, y1, z1), t, u + 2 * d + w, v + d, w, h, 64, 64, -1);
            face(p(x0, y0, z1), p(x0, y0, z0), p(x0, y1, z1), t, u, v + d, d, h, 64, 64, -1);
            face(p(x1, y0, z0), p(x1, y0, z1), p(x1, y1, z0), t, u + d + w, v + d, d, h, 64, 64, -1);
            face(p(x0, y0, z1), p(x1, y0, z1), p(x0, y0, z0), t, u + d, v, w, d, 64, 64, -1);
            face(p(x0, y1, z0), p(x1, y1, z0), p(x0, y1, z1), t, u + d + w, v, w, d, 64, 64, -1);
        }

        /** Model z Blockbencha. */
        void model(Bb bb, float angle) {
            for (Bb.Quad q : bb.quads) {
                float side = q.anim() == Models.WING_L ? 1 : q.anim() == Models.WING_R ? -1 : 0;
                float[][] c = new float[4][];
                for (int i = 0; i < 4; i++) {
                    float x = q.corners()[i][0], y = q.corners()[i][1], z = q.corners()[i][2];
                    if (side != 0) {
                        float turn = (float) Math.toRadians(side * angle);
                        float dx = x - side, dz = z - 2.6f;
                        x = side + dx * (float) Math.cos(turn) - dz * (float) Math.sin(turn);
                        z = 2.6f + dx * (float) Math.sin(turn) + dz * (float) Math.cos(turn);
                    }
                    c[i] = p(x, y, z);
                }
                face(c[0], c[3], c[1], bb.texture, Math.round(Math.min(q.u0(), q.u1())), Math.round(Math.min(q.v0(), q.v1())),
                        Math.max(1, Math.round(Math.abs(q.u1() - q.u0()))), Math.max(1, Math.round(Math.abs(q.v1() - q.v0()))),
                        bb.width, bb.height, -1);
            }
        }

        /** Klocek kosmetyku. angle to wychylenie skrzydła wokół osi przy plecach. */
        void cube(Models.Cube q, float angle) {
            // płaskie detale (oczy, rumieńce) przysuwamy, żeby większa ściana ich nie zakryła
            float thin = Math.min(q.w(), Math.min(q.h(), q.d()));
            int start = faces.size();
            float x0 = q.x(), y0 = q.y(), z0 = q.z(), x1 = x0 + q.w(), y1 = y0 + q.h(), z1 = z0 + q.d();
            float side = q.anim() == Models.WING_L ? 1 : q.anim() == Models.WING_R ? -1 : 0;
            float[][] c = new float[8][];
            for (int i = 0; i < 8; i++) {
                float x = (i & 1) == 0 ? x0 : x1, y = (i & 2) == 0 ? y0 : y1, z = (i & 4) == 0 ? z0 : z1;
                if (side != 0) {
                    float turn = (float) Math.toRadians(side * angle);
                    float dx = x - side, dz = z - 2.6f;
                    x = side + dx * (float) Math.cos(turn) - dz * (float) Math.sin(turn);
                    z = 2.6f + dx * (float) Math.sin(turn) + dz * (float) Math.cos(turn);
                }
                c[i] = p(x, y, z);
            }
            solid(c[0], c[1], c[2], q.color(), 0.92f);
            solid(c[5], c[4], c[7], q.color(), 0.85f);
            solid(c[4], c[0], c[6], q.color(), 0.75f);
            solid(c[1], c[5], c[3], q.color(), 0.75f);
            solid(c[4], c[5], c[0], q.color(), 1.05f);
            solid(c[2], c[3], c[6], q.color(), 0.6f);
            float bias = thin <= 0.1f ? 3.4f : thin <= 0.3f ? 2.6f : 0;
            if (bias > 0)
                for (int i = start; i < faces.size(); i++) {
                    Face f = faces.get(i);
                    faces.set(i, new Face(f.x(), f.y(), f.ax(), f.ay(), f.bx(), f.by(), f.depth() - bias,
                            f.texture(), f.u(), f.v(), f.w(), f.h(), f.tw(), f.th(), f.color()));
                }
        }

        private void solid(float[] tl, float[] tr, float[] bl, int color, float light) {
            int r = Math.min(255, (int) ((color >> 16 & 255) * light));
            int gr = Math.min(255, (int) ((color >> 8 & 255) * light));
            int b = Math.min(255, (int) ((color & 255) * light));
            face(tl, tr, bl, null, 0, 0, 16, 16, 0, 0, color & 0xFF000000 | r << 16 | gr << 8 | b);
        }

        private static float[] p(float x, float y, float z) {
            return new float[]{x, y, z};
        }

        void draw(GuiGraphics g) {
            // najpierw najdalsze ściany
            faces.sort(Comparator.comparingDouble((Face f) -> f.depth()).reversed());
            for (Face f : faces) {
                g.pose().pushMatrix();
                g.pose().mul(new Matrix3x2f(f.ax() / f.w(), f.ay() / f.w(), f.bx() / f.h(), f.by() / f.h(), f.x(), f.y()));
                if (f.texture() == null) g.fill(0, 0, f.w(), f.h(), f.color());
                else g.blit(RenderPipelines.GUI_TEXTURED, f.texture(), 0, 0, f.u(), f.v(), f.w(), f.h(), f.tw(), f.th());
                g.pose().popMatrix();
            }
        }
    }

    /** Stare wywołanie z menu głównego: widok z przodu albo z tyłu, lekko z boku. */
    static void preview(GuiGraphics g, Identifier texture, boolean slim, int cx, int top, float scale, boolean back) {
        preview(g, texture, slim, cx, top, scale, back ? 205f : 25f);
    }

    /** cx to środek postaci, top to czubek głowy, yaw to obrót w stopniach (0 = przodem). */
    static void preview(GuiGraphics g, Identifier texture, boolean slim, int cx, int top, float scale, float yaw) {
        Config c = PendziClient.config;
        View view = new View(yaw);
        int arm = slim ? 3 : 4;

        view.skinBox(texture, -4, -8, -4, 8, 8, 8, 0, 0, 0);
        view.skinBox(texture, -4, 0, -2, 8, 12, 4, 16, 16, 0);
        view.skinBox(texture, -4 - arm, 0, -2, arm, 12, 4, 40, 16, 0);
        view.skinBox(texture, 4, 0, -2, arm, 12, 4, 32, 48, 0);
        view.skinBox(texture, -4, 12, -2, 4, 12, 4, 0, 16, 0);
        view.skinBox(texture, 0, 12, -2, 4, 12, 4, 16, 48, 0);
        // druga warstwa skina (czapka, bluza, rękawy, nogawki)
        view.skinBox(texture, -4, -8, -4, 8, 8, 8, 32, 0, 0.5f);
        view.skinBox(texture, -4, 0, -2, 8, 12, 4, 16, 32, 0.25f);
        view.skinBox(texture, -4 - arm, 0, -2, arm, 12, 4, 40, 32, 0.25f);
        view.skinBox(texture, 4, 0, -2, arm, 12, 4, 48, 48, 0.25f);
        view.skinBox(texture, -4, 12, -2, 4, 12, 4, 0, 32, 0.25f);
        view.skinBox(texture, 0, 12, -2, 4, 12, 4, 0, 48, 0.25f);

        Identifier cape = Cosmetics.capeTexture(c.cape);
        if (cape != null) {
            view.face(View.p(5, 0, 3), View.p(-5, 0, 3), View.p(5, 16, 3), cape, 1, 1, 10, 16, 64, 32, -1);
            view.face(View.p(-5, 0, 2.4f), View.p(5, 0, 2.4f), View.p(-5, 16, 2.4f), cape, 12, 1, 10, 16, 64, 32, -1);
        }

        float angle = c.wingFlap ? 24 + (float) Math.sin(System.currentTimeMillis() / 420.0) * 16 : 18;
        for (Models.Item item : worn()) {
            Bb bb = Bb.get(item.id());
            if (bb != null) view.model(bb, angle);
            else for (Models.Cube q : item.cubes()) view.cube(q, angle);
        }

        g.pose().pushMatrix();
        g.pose().translate(cx, top + 8 * scale);
        g.pose().scale(scale, scale);
        view.draw(g);
        g.pose().popMatrix();
    }

    /** Pet widziany z ukosa, powoli się obraca. */
    private static void petIcon(GuiGraphics g, Models.Item item, int cx, int cy, int size) {
        View view = new View(28 + (float) Math.sin(System.currentTimeMillis() / 900.0) * 18);
        for (Models.Cube q : item.cubes())
            view.cube(new Models.Cube(q.x(), -q.y() - q.h(), -q.z() - q.d(), q.w(), q.h(), q.d(), q.color(),
                    Models.STILL), 0);
        fit(g, view, cx, cy, size);
    }

    /** Skaluje i wyśrodkowuje widok na karcie. */
    private static void fit(GuiGraphics g, View view, int cx, int cy, int size) {
        float minX = 999, maxX = -999, minY = 999, maxY = -999;
        for (Face f : view.faces)
            for (int i = 0; i < 4; i++) {
                float x = f.x() + (i % 2) * f.ax() + (i / 2) * f.bx(), y = f.y() + (i % 2) * f.ay() + (i / 2) * f.by();
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
        float scale = Math.min(size / (maxX - minX), size / (maxY - minY));
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.pose().translate(-(minX + maxX) / 2, -(minY + maxY) / 2);
        view.draw(g);
        g.pose().popMatrix();
    }

    /** Mały obrazek peta albo kosmetyku na kartę w szafie. */
    static void icon(GuiGraphics g, Models.Item item, int cx, int cy, int size) {
        Bb bb = Bb.get(item.id());
        if (bb != null) {
            View view = new View(item.slot().equals("wings") || item.slot().equals("back") ? 180 : 20);
            view.model(bb, 0);
            fit(g, view, cx, cy, size);
            return;
        }
        boolean pet = item.slot().equals("pet");
        if (pet && item.texture() == null) {
            petIcon(g, item, cx, cy, size);
            return;
        }
        float minX = 99, maxX = -99, minY = 99, maxY = -99;
        for (Models.Cube q : item.cubes()) {
            float y = pet ? -q.y() - q.h() : q.y();
            minX = Math.min(minX, q.x());
            maxX = Math.max(maxX, q.x() + q.w());
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y + q.h());
        }
        float scale = Math.min(size / (maxX - minX), size / (maxY - minY));
        List<Models.Cube> sorted = new ArrayList<>(item.cubes());
        float direction = pet || item.slot().equals("head") || item.slot().equals("face") ? 1 : item.slot().equals("back") || item.slot().equals("wings") ? 1 : -1;
        sorted.sort(Comparator.comparingDouble(q -> direction * (q.z() + q.d() / 2)));
        if (item.slot().equals("head") || item.slot().equals("face")) java.util.Collections.reverse(sorted);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale / 4, scale / 4);
        g.pose().translate(-(minX + maxX) * 2, -(minY + maxY) * 2);
        if (item.texture() != null) {
            Identifier texture = Identifier.withDefaultNamespace(item.texture());
            g.pose().scale(4, 4);
            sorted.sort(Comparator.comparingDouble(q -> q.z() + q.d() / 2));
            for (Models.Cube q : sorted)
                g.blit(RenderPipelines.GUI_TEXTURED, texture, Math.round(q.x()), Math.round(-q.y() - q.h()),
                        q.u() + q.d(), q.v() + q.d(), Math.round(q.w()), Math.round(q.h()), item.tw(), item.th());
            g.pose().popMatrix();
            return;
        }
        for (Models.Cube q : sorted) {
            float y = pet ? -q.y() - q.h() : q.y();
            g.fill(Math.round(q.x() * 4), Math.round(y * 4), Math.round((q.x() + q.w()) * 4), Math.round((y + q.h()) * 4), q.color());
        }
        g.pose().popMatrix();
    }
}
