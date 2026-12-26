package pl.pendzi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    private record Flat(float x, float y, float w, float h, float depth, int color) {}

    private static void skin(GuiGraphics g, Identifier t, float x, float y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, t, Math.round(x), Math.round(y), u, v, w, h, 64, 64);
    }

    /** cx to środek postaci, top to czubek głowy, scale to piksele ekranu na piksel skina. */
    static void preview(GuiGraphics g, Identifier texture, boolean slim, int cx, int top, float scale, boolean back) {
        Config c = PendziClient.config;
        float flap = (float) Math.cos(Math.toRadians(c.wingFlap ? 24 + Math.sin(System.currentTimeMillis() / 420.0) * 16 : 18));
        List<Flat> behind = new ArrayList<>(), front = new ArrayList<>();
        for (Models.Item item : worn())
            for (Models.Cube q : item.cubes()) {
                float x = q.x(), w = q.w();
                if (q.anim() == Models.WING_L) { x = 1 + (x - 1) * flap; w *= flap; }
                if (q.anim() == Models.WING_R) { x = -1 + (x + 1) * flap; w *= flap; }
                float z = q.z() + q.d() / 2;
                Flat flat = new Flat(back ? -x - w : x, q.y(), w, q.h(), back ? z : -z, q.color());
                // to, co jest po drugiej stronie postaci, rysujemy przed skinem
                boolean hidden = back ? z < -1.9f : z > 1.9f;
                (hidden ? behind : front).add(flat);
            }
        behind.sort(Comparator.comparingDouble(Flat::depth));
        front.sort(Comparator.comparingDouble(Flat::depth));
        g.pose().pushMatrix();
        g.pose().translate(cx, top);
        g.pose().scale(scale / 4, scale / 4);
        fill(g, behind);
        g.pose().popMatrix();

        int arm = slim ? 3 : 4;
        g.pose().pushMatrix();
        g.pose().translate(cx, top);
        g.pose().scale(scale, scale);
        if (back) {
            skin(g, texture, -4, 0, 24, 8, 8, 8);
            skin(g, texture, -4, 0, 56, 8, 8, 8);
            skin(g, texture, -4, 8, 32, 20, 8, 12);
            skin(g, texture, -4 - arm, 8, slim ? 43 : 44, 52, arm, 12);
            skin(g, texture, 4, 8, slim ? 51 : 52, 20, arm, 12);
            skin(g, texture, -4, 20, 28, 52, 4, 12);
            skin(g, texture, 0, 20, 12, 20, 4, 12);
        } else {
            skin(g, texture, -4, 0, 8, 8, 8, 8);
            skin(g, texture, -4, 0, 40, 8, 8, 8);
            skin(g, texture, -4, 8, 20, 20, 8, 12);
            skin(g, texture, -4 - arm, 8, 44, 20, arm, 12);
            skin(g, texture, 4, 8, 36, 52, arm, 12);
            skin(g, texture, -4, 20, 4, 20, 4, 12);
            skin(g, texture, 0, 20, 20, 52, 4, 12);
        }
        Identifier cape = back ? Cosmetics.capeTexture(c.cape) : null;
        if (cape != null) g.blit(RenderPipelines.GUI_TEXTURED, cape, -5, 8, 1f, 1f, 10, 16, 64, 32);
        g.pose().popMatrix();

        g.pose().pushMatrix();
        g.pose().translate(cx, top);
        g.pose().scale(scale / 4, scale / 4);
        fill(g, front);
        g.pose().popMatrix();
    }

    private static void fill(GuiGraphics g, List<Flat> list) {
        for (Flat f : list)
            g.fill(Math.round(f.x() * 4), Math.round((f.y() + 8) * 4), Math.round((f.x() + f.w()) * 4),
                    Math.round((f.y() + 8 + f.h()) * 4), f.color());
    }

    /** Mały obrazek peta albo kosmetyku na kartę w szafie. */
    static void icon(GuiGraphics g, Models.Item item, int cx, int cy, int size) {
        boolean pet = item.slot().equals("pet");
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
        float direction = pet || item.slot().equals("head") ? 1 : item.slot().equals("back") || item.slot().equals("wings") ? 1 : -1;
        sorted.sort(Comparator.comparingDouble(q -> direction * (q.z() + q.d() / 2)));
        if (item.slot().equals("head")) java.util.Collections.reverse(sorted);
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
