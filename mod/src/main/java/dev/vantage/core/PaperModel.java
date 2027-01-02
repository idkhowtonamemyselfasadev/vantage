package dev.vantage.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The small 3D paper models of the paper look: closed shapes made of flat facets, turned, lit from the top left and sorted back to
 * front. Pure geometry without a Minecraft class, so it can be tested and previewed on its own; {@link Ui#model} puts the facets on
 * the screen. A model lives in a cube from -1 to 1 with y up.
 */
public final class PaperModel {
    /** What a facet is made of: the white sheet, the sheet in the theme's accent, or ink. */
    public static final int SHEET = 0, ACCENT = 1, INK = 2;

    /** One flat facet: its corners (x, y, z), counter-clockwise seen from outside, and its material. */
    private record Face(float[][] p, int mat) {}

    /** A facet ready to draw: corners as x, y pairs (-1 to 1, y down) and how much light it gets, 0 to 1. */
    public record Shade(float[] xy, int mat, float light) {}

    private final List<Face> faces = new ArrayList<>();

    private static final Map<String, PaperModel> ALL = new HashMap<>();

    /** The model for a menu icon name; a folded sheet when the name has none of its own. */
    public static PaperModel of(String name) {
        return ALL.computeIfAbsent(name, PaperModel::build);
    }

    /** The facets that face the viewer, farthest first. yaw and pitch in radians. */
    public List<Shade> view(float yaw, float pitch) {
        float cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw), cp = (float) Math.cos(pitch), sp = (float) Math.sin(pitch);
        record Item(Shade s, float z) {}
        List<Item> out = new ArrayList<>();
        for (Face f : faces) {
            int n = f.p.length;
            float[][] r = new float[n][];
            float z = 0;
            for (int i = 0; i < n; i++) {
                float x = f.p[i][0] * cy + f.p[i][2] * sy, zz = -f.p[i][0] * sy + f.p[i][2] * cy, y = f.p[i][1];
                r[i] = new float[] {x, y * cp - zz * sp, y * sp + zz * cp};
                z += r[i][2] / n;
            }
            float[] nm = normal(r);
            if (nm[2] <= 0.001f) continue; // turned away
            float lit = Math.max(0, -0.42f * nm[0] + 0.72f * nm[1] + 0.55f * nm[2]);
            float[] xy = new float[2 * n];
            for (int i = 0; i < n; i++) { xy[2 * i] = r[i][0]; xy[2 * i + 1] = -r[i][1]; }
            out.add(new Item(new Shade(xy, f.mat, Math.min(1f, lit)), z));
        }
        out.sort((a, b) -> Float.compare(a.z, b.z));
        return out.stream().map(Item::s).toList();
    }

    /** Newell's method, so a facet with two corners in one place still has its direction. */
    private static float[] normal(float[][] p) {
        float x = 0, y = 0, z = 0;
        for (int i = 0; i < p.length; i++) {
            float[] a = p[i], b = p[(i + 1) % p.length];
            x += (a[1] - b[1]) * (a[2] + b[2]);
            y += (a[2] - b[2]) * (a[0] + b[0]);
            z += (a[0] - b[0]) * (a[1] + b[1]);
        }
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return l < 1e-7f ? new float[] {0, 0, 0} : new float[] {x / l, y / l, z / l};
    }

    // ---- building blocks ------------------------------------------------------------------------------------------------------------

    private void face(int mat, float[]... p) { faces.add(new Face(p, mat)); }

    private static float[] v(double x, double y, double z) { return new float[] {(float) x, (float) y, (float) z}; }

    private PaperModel box(double x0, double y0, double z0, double x1, double y1, double z1, int mat) {
        return frustum(x0, z0, x1, z1, y0, x0, z0, x1, z1, y1, mat);
    }

    /** A box whose top may be smaller than its bottom. */
    private PaperModel frustum(double ax0, double az0, double ax1, double az1, double y0, double bx0, double bz0, double bx1, double bz1, double y1, int mat) {
        float[][] b = {v(ax0, y0, az1), v(ax1, y0, az1), v(ax1, y0, az0), v(ax0, y0, az0)}, t = {v(bx0, y1, bz1), v(bx1, y1, bz1), v(bx1, y1, bz0), v(bx0, y1, bz0)};
        loft(b, t, mat);
        face(mat, t[0], t[1], t[2], t[3]);
        face(mat, b[3], b[2], b[1], b[0]);
        return this;
    }

    /** The sides between two rings of the same number of corners. */
    private void loft(float[][] low, float[][] high, int mat) {
        for (int i = 0; i < low.length; i++) {
            int j = (i + 1) % low.length;
            face(mat, low[i], low[j], high[j], high[i]);
        }
    }

    /** A ring of n corners around the y axis. */
    private static float[][] ring(double cx, double y, double cz, double r, int n) {
        float[][] p = new float[n][];
        for (int i = 0; i < n; i++) {
            double a = -2 * Math.PI * (i + 0.5) / n;
            p[i] = v(cx + r * Math.cos(a), y, cz + r * Math.sin(a));
        }
        return p;
    }

    /** A body turned around the y axis: pairs of height and radius from bottom to top. */
    private PaperModel lathe(double cx, double cz, int n, int mat, double... yr) {
        float[][] last = ring(cx, yr[0], cz, yr[1], n), first = last;
        for (int i = 2; i < yr.length; i += 2) {
            float[][] next = ring(cx, yr[i], cz, yr[i + 1], n);
            loft(last, next, mat);
            last = next;
        }
        face(mat, last);
        float[][] down = new float[n][];
        for (int i = 0; i < n; i++) down[i] = first[n - 1 - i];
        face(mat, down);
        return this;
    }

    /** A ring lying in the x-y plane around (cx, cy), R to the middle of its band, r the band's half width. */
    private PaperModel torus(double cx, double cy, double R, double r, int n, int k, int... mats) {
        for (int i = 0; i < n; i++) for (int j = 0; j < k; j++) {
            float[][] q = new float[4][];
            for (int c = 0; c < 4; c++) {
                double a = 2 * Math.PI * (i + (c == 1 || c == 2 ? 1 : 0)) / n, b = 2 * Math.PI * (j + (c > 1 ? 1 : 0) + 0.5) / k;
                q[c] = v(cx + (R + r * Math.cos(b)) * Math.cos(a), cy + (R + r * Math.cos(b)) * Math.sin(a), r * Math.sin(b));
            }
            face(mats[i % mats.length], q);
        }
        return this;
    }

    /** A flat outline (counter-clockwise, convex) given thickness in z. */
    private PaperModel slab(double z0, double z1, int mat, double... xy) {
        int n = xy.length / 2;
        float[][] back = new float[n][], front = new float[n][], flip = new float[n][];
        for (int i = 0; i < n; i++) { back[i] = v(xy[2 * i], xy[2 * i + 1], z0); front[i] = v(xy[2 * i], xy[2 * i + 1], z1); }
        for (int i = 0; i < n; i++) flip[i] = back[n - 1 - i];
        loft(back, front, mat);
        face(mat, front);
        face(mat, flip);
        return this;
    }

    /** Turns everything built so far around the z axis. */
    private PaperModel roll(double deg) {
        double a = Math.toRadians(deg), c = Math.cos(a), s = Math.sin(a);
        for (Face f : faces) for (float[] p : f.p) {
            if (Float.isNaN(p[0])) continue;
            float x = p[0], y = p[1];
            p[0] = (float) (x * c - y * s);
            p[1] = (float) (x * s + y * c);
        }
        return this;
    }

    /** Corners are shared between facets; roll must turn each only once. */
    private PaperModel own() {
        List<Face> copy = new ArrayList<>();
        for (Face f : faces) {
            float[][] p = new float[f.p.length][];
            for (int i = 0; i < p.length; i++) p[i] = f.p[i].clone();
            copy.add(new Face(p, f.mat));
        }
        faces.clear();
        faces.addAll(copy);
        return this;
    }

    // ---- the models -----------------------------------------------------------------------------------------------------------------

    private static PaperModel build(String name) {
        PaperModel m = new PaperModel();
        switch (name) {
            // the mark: two folded chevrons, the lower one in the accent
            case "mark" -> {
                chevron(m, 0.12, SHEET);
                chevron(m, -0.62, ACCENT);
            }
            case "finder" -> m.torus(0, 0.28, 0.5, 0.13, 12, 4, SHEET).slab(-0.13, 0.13, ACCENT, -0.13, -0.98, 0.13, -0.98, 0.13, -0.3, -0.13, -0.3).own().roll(40);
            case "render" -> m.lathe(0, 0, 6, SHEET, -0.9, 0.02, 0.15, 0.78).lathe(0, 0, 6, ACCENT, 0.15, 0.78, 0.6, 0.42);
            case "cosmetic" -> {
                // a five-pointed star, raised to a ridge in the middle on both sides
                float[][] o = new float[10][];
                for (int i = 0; i < 10; i++) { double a = Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? 0.98 : 0.42; o[i] = v(r * Math.cos(a), r * Math.sin(a), 0); }
                for (int i = 0; i < 10; i++) {
                    int mat = i % 2 == 0 ? SHEET : ACCENT;
                    m.face(mat, o[i], o[(i + 1) % 10], v(0, 0, 0.34));
                    m.face(mat, o[(i + 1) % 10], o[i], v(0, 0, -0.34));
                }
            }
            case "donut" -> m.torus(0, 0, 0.6, 0.34, 12, 6, SHEET, SHEET, ACCENT);
            case "combat" -> {
                // a sword: the blade has a ridge, so its halves catch the light differently
                float[] tip = v(0, 1.1, 0), l = v(-0.15, 0.82, 0), r = v(0.15, 0.82, 0), l0 = v(-0.15, -0.38, 0), r0 = v(0.15, -0.38, 0);
                for (int s = 1; s >= -1; s -= 2) {
                    float[] a = v(0, 0.82, 0.1 * s), b = v(0, -0.38, 0.1 * s);
                    if (s > 0) { m.face(SHEET, l0, b, a, l); m.face(SHEET, b, r0, r, a); m.face(SHEET, l, a, tip); m.face(SHEET, a, r, tip); }
                    else { m.face(SHEET, l, a, b, l0); m.face(SHEET, a, r, r0, b); m.face(SHEET, tip, a, l); m.face(SHEET, tip, r, a); }
                }
                m.box(-0.42, -0.52, -0.14, 0.42, -0.38, 0.14, ACCENT).box(-0.09, -0.94, -0.09, 0.09, -0.52, 0.09, INK).box(-0.15, -1.12, -0.15, 0.15, -0.94, 0.15, ACCENT);
                m.own().roll(-40);
            }
            // a window: the frame, a title strip, two lines
            case "client" -> m.slab(-0.14, 0.1, SHEET, -0.92, -0.7, 0.92, -0.7, 0.92, 0.7, -0.92, 0.7).slab(0.1, 0.2, ACCENT, -0.92, 0.36, 0.92, 0.36, 0.92, 0.7, -0.92, 0.7)
                    .slab(0.1, 0.16, INK, -0.66, 0.02, 0.5, 0.02, 0.5, 0.12, -0.66, 0.12).slab(0.1, 0.16, INK, -0.66, -0.34, 0.1, -0.34, 0.1, -0.24, -0.66, -0.24);
            // what is on: a cube with a lit core
            case "active" -> m.lathe(0, 0, 4, SHEET, -0.9, 0.86, -0.3, 0.86).lathe(0, 0, 4, ACCENT, -0.1, 0.02, 0.38, 0.5, 0.86, 0.02);
            case "settings" -> {
                for (int i = 0; i < 3; i++) {
                    double y = 0.62 - 0.62 * i, k = i == 1 ? 0.35 : -0.35;
                    m.slab(-0.08, 0.08, SHEET, -0.9, y - 0.07, 0.9, y - 0.07, 0.9, y + 0.07, -0.9, y + 0.07).slab(-0.2, 0.2, ACCENT, k - 0.19, y - 0.22, k + 0.19, y - 0.22, k + 0.19, y + 0.22, k - 0.19, y + 0.22);
                }
            }
            case "keybinds" -> m.frustum(-0.86, -0.86, 0.86, 0.86, -0.5, -0.58, -0.58, 0.58, 0.58, 0.36, SHEET).box(-0.3, 0.36, -0.3, 0.3, 0.42, 0.3, ACCENT);
            case "friends" -> {
                figure(m, 0.4, -0.3, 0.8, SHEET);
                figure(m, -0.26, 0.24, 1, ACCENT);
            }
            case "configs" -> {
                for (int i = 0; i < 3; i++) m.box(-0.74 + 0.07 * i, -0.56 + 0.42 * i, -0.62 - 0.05 * i, 0.66 + 0.07 * i, -0.36 + 0.42 * i, 0.7 - 0.05 * i, i == 2 ? ACCENT : SHEET);
            }
            case "waypoints" -> m.lathe(0, 0, 8, ACCENT, -1, 0.02, 0.12, 0.5, 0.5, 0.58, 0.82, 0.4).lathe(0, 0, 8, SHEET, 0.82, 0.26, 0.96, 0.18);
            case "hudlayout" -> m.slab(-0.1, 0.1, SHEET, -0.9, -0.66, 0.9, -0.66, 0.9, 0.66, -0.9, 0.66).slab(0.1, 0.26, ACCENT, -0.7, 0.06, -0.06, 0.06, -0.06, 0.48, -0.7, 0.48)
                    .slab(0.1, 0.2, INK, 0.2, -0.48, 0.7, -0.48, 0.7, -0.14, 0.2, -0.14);
            default -> m.box(-0.7, -0.7, -0.7, 0.7, 0.7, 0.7, SHEET);
        }
        return m;
    }

    /** One chevron pointing up, folded along the middle so its halves lean back. */
    private static void chevron(PaperModel m, double y, int mat) {
        double t = 0.34, up = 0.62, z = 0.2, d = 0.12;
        for (int s = -1; s <= 1; s += 2) {
            float[] a = v(0, y + up, z), b = v(0, y + up - t, z), c = v(s * 0.86, y - t, -z), e = v(s * 0.86, y, -z);
            float[] a2 = v(0, y + up, z - d), b2 = v(0, y + up - t, z - d), c2 = v(s * 0.86, y - t, -z - d), e2 = v(s * 0.86, y, -z - d);
            float[][][] q = {{a, b, c, e}, {e2, c2, b2, a2}, {a2, a, e, e2}, {b, b2, c2, c}, {c, c2, e2, e}};
            for (float[][] f : q) m.face(mat, s < 0 ? new float[][] {f[0], f[3], f[2], f[1]} : f);
        }
        // the right half above is written clockwise, the left one is turned round: bring both to counter-clockwise
        int n = m.faces.size();
        for (int i = n - 10; i < n; i++) {
            float[][] p = m.faces.get(i).p;
            m.faces.set(i, new Face(new float[][] {p[3], p[2], p[1], p[0]}, mat));
        }
    }

    /** A game piece of a person. */
    private static void figure(PaperModel m, double x, double z, double k, int mat) {
        m.lathe(x, z, 8, mat, -0.9, 0.46 * k, -0.74, 0.46 * k, -0.9 + 1.02 * k, 0.16 * k).lathe(x, z, 8, mat, -0.9 + 1.0 * k, 0.16 * k, -0.9 + 1.2 * k, 0.32 * k, -0.9 + 1.46 * k, 0.32 * k, -0.9 + 1.68 * k, 0.14 * k);
    }

    /** For the tests. */
    public int size() { return faces.size(); }
}
