package com.example.neonboat.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * High-detail procedural speedboat (~250 cubes). Model space: +X = bow, Y is DOWN, Z = sideways. 16 units = 1 block.
 * The hull is lofted from thin slices following a plan-form / sheer / keel curve, so it looks smooth and pointed.
 * Texture (256x256) is flat colour bands, one band per material, see V_* constants.
 */
public final class NeonBoatModel {
    // texture bands (v offset). Every band is 32 px tall, full width.
    static final int NAVY = 0, BLACK = 32, WHITE = 64, GREY = 96, CYAN = 128, TEAL = 160, GLASS = 192, CHROME = 224;

    private final PartDefinition root;
    private int n = 0;

    private NeonBoatModel(PartDefinition root) { this.root = root; }

    private void box(int v, double x, double y, double z, double sx, double sy, double sz) {
        boxP(v, PartPose.ZERO, x, y, z, sx, sy, sz);
    }

    private void boxP(int v, PartPose pose, double x, double y, double z, double sx, double sy, double sz) {
        root.addOrReplaceChild("p" + (n++), CubeListBuilder.create().texOffs(0, v)
            .addBox((float) x, (float) y, (float) z, (float) sx, (float) sy, (float) sz), pose);
    }

    private static PartPose at(double x, double y, double z, double rx, double ry, double rz) {
        return PartPose.offsetAndRotation((float) x, (float) y, (float) z, (float) rx, (float) ry, (float) rz);
    }

    // ---- hull profile ----
    static double halfWidth(double x) {
        if (x >= 0) { double t = x / 33.0; return 9.6 * Math.pow(Math.max(0, 1 - t * t), 0.55); }
        if (x < -14) return 9.6 - (-14 - x) * 0.12;
        return 9.6;
    }
    static double sheer(double x) {
        double s = Math.max(0, Math.min(1, (x + 10) / 40.0));
        return -8 - 2.5 * (s * s * (3 - 2 * s));
    }
    static double keel(double x) {
        return x < 4 ? 0 : -5.5 * Math.pow((x - 4) / 30.0, 1.8);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        NeonBoatModel m = new NeonBoatModel(mesh.getRoot());
        m.hull();
        m.cockpit();
        m.windshield();
        m.tower();
        return LayerDefinition.create(mesh, 256, 256);
    }

    private void hull() {
        // transom
        double wt = halfWidth(-22);
        box(NAVY, -23, sheer(-22), -wt, 1.2, -sheer(-22), wt * 2);
        box(CYAN, -23.3, sheer(-22) - 0.3, -wt, 0.4, 0.8, wt * 2);

        for (double x = -22; x < 34; x += 2) {
            double xc = x + 1, w = halfWidth(xc);
            if (w < 0.6) continue;
            double top = sheer(xc), bot = keel(xc), h = bot - top;
            boolean cockpit = xc < 4;

            if (cockpit) {
                // side walls + floor
                box(NAVY, x, top, w - 1.6, 2, h, 1.6);
                box(NAVY, x, top, -w, 2, h, 1.6);
                box(BLACK, x, bot - 3, -(w - 1.0) , 2, 3, (w - 1.0) * 2);
                box(BLACK, x, top + h * 0.55, w - 1.9, 2, h * 0.45, 0.8);
                box(BLACK, x, top + h * 0.55, -(w - 1.9) - 0.8, 2, h * 0.45, 0.8);
            } else {
                // solid bow: navy upper, black lower (V-shaped)
                box(NAVY, x, top, -w, 2, h * 0.6, w * 2);
                double lw = w * 0.62;
                box(BLACK, x, top + h * 0.6, -lw, 2, h * 0.4, lw * 2);
            }
            // neon sheer line on both sides
            box(CYAN, x, top - 0.35, w - 0.7, 2, 0.7, 0.7);
            box(CYAN, x, top - 0.35, -w, 2, 0.7, 0.7);

            // teal flank accent (diagonal band, only some slices)
            if (xc > -8 && xc < 14 && ((int) Math.floor(xc / 2)) % 2 == 0) {
                double yy = top + h * 0.30 + (xc + 8) * 0.06;
                box(TEAL, x, yy, w - 0.05, 2, 1.8, 0.35);
                box(TEAL, x, yy, -w - 0.3, 2, 1.8, 0.35);
            }
        }
        // bow tip cap
        box(NAVY, 32, sheer(33), -0.9, 2, 3.5, 1.8);
        box(CYAN, 32, sheer(33) - 0.35, -0.5, 2, 0.7, 1.0);
        // stern sun-pad & engine hatch
        box(WHITE, -21.5, -6.3, -7.9, 4.5, 1.6, 15.8);
        box(BLACK, -21.5, -4.7, -7.9, 4.5, 2.2, 15.8);
        box(GREY, -17.2, -6.2, -7.9, 0.5, 1.4, 15.8);
    }

    private void seat(double x0, double z0) {
        // cushion + bolsters + base
        box(WHITE, x0, -6.0, z0 - 3, 6, 2.2, 6);
        box(GREY, x0, -6.4, z0 - 3, 6, 0.5, 1.0);
        box(GREY, x0, -6.4, z0 + 2, 6, 0.5, 1.0);
        box(BLACK, x0 + 1.5, -3.8, z0 - 2, 3, 1.3, 4);
        // back rest (leans back toward the stern = -X) + headrest + side bolsters + neon stripe
        PartPose lean = at(x0, -5.8, z0, 0, 0, -0.14);
        boxP(WHITE, lean, -2.4, -9.5, -3, 2.4, 9.5, 6);
        boxP(WHITE, lean, -2.2, -13.2, -2.2, 2.0, 3.6, 4.4);
        boxP(GREY, lean, -2.8, -8.5, -3.9, 3.0, 8.0, 1.0);
        boxP(GREY, lean, -2.8, -8.5, 2.9, 3.0, 8.0, 1.0);
        boxP(CYAN, lean, 0.05, -8.0, -0.4, 0.35, 7.0, 0.8);
        boxP(BLACK, lean, -2.6, -9.9, -3.0, 0.4, 0.4, 6);
    }

    private void cockpit() {
        double[] zs = {-4.8, 4.8};
        for (double z : zs) { seat(-3, z); seat(-13, z); }
        // centre console with neon top
        box(GREY, -16, -5.2, -1.4, 19, 2.6, 2.8);
        box(CYAN, -16, -5.4, -0.3, 19, 0.3, 0.6);
        // dashboard
        box(BLACK, 1.5, -12.5, -8.0, 3.2, 9.6, 16);
        box(NAVY, 0.8, -13.0, -8.0, 2.4, 1.0, 16);
        box(CYAN, 0.6, -13.2, -7.5, 0.5, 0.4, 15);
        box(CHROME, 4.65, -11.0, -3.0, 0.3, 1.8, 2.6); // gauge
        box(CHROME, 4.65, -11.0, 1.0, 0.3, 1.8, 2.6);
        // steering wheel (driver on +Z) as a tilted square ring + column
        PartPose sw = at(0.2, -10.5, 4.8, 0, 0, -0.8);
        boxP(BLACK, sw, -0.3, -2.4, -2.4, 0.6, 0.6, 4.8);
        boxP(BLACK, sw, -0.3, 1.8, -2.4, 0.6, 0.6, 4.8);
        boxP(BLACK, sw, -0.3, -2.4, -2.4, 0.6, 4.8, 0.6);
        boxP(BLACK, sw, -0.3, -2.4, 1.8, 0.6, 4.8, 0.6);
        boxP(CHROME, sw, -0.3, -0.4, -0.4, 0.6, 0.8, 0.8);
        box(BLACK, 0.8, -10.8, 4.3, 1.2, 4.5, 1.0);
    }

    private void windshield() {
        double bx = 5.2, by = sheer(5.2) + 0.4;
        // centre pane, leaning back (top toward -X)
        PartPose c = at(bx, by, 0, 0, 0, -0.42);
        boxP(GLASS, c, -0.3, -10.5, -5.4, 0.6, 10.5, 10.8);
        boxP(NAVY, c, -0.6, -11.3, -5.8, 1.2, 0.9, 11.6);      // header
        boxP(CYAN, c, 0.4, -11.2, -5.8, 0.3, 0.5, 11.6);       // neon header line
        // swept wings
        for (int s = -1; s <= 1; s += 2) {
            PartPose wp = at(bx - 0.2, by, s * 5.4, 0, -s * 0.65, -0.42);
            double z0 = s > 0 ? 0 : -4.2;
            boxP(GLASS, wp, -0.3, -10.0, z0, 0.6, 10.0, 4.2);
            boxP(NAVY, wp, -0.6, -10.8, z0 - (s > 0 ? 0 : 0.2), 1.2, 0.9, 4.4);
            // A-pillar at outer end
            double pz = s > 0 ? 3.9 : -4.6;
            boxP(NAVY, wp, -0.9, -11.0, pz, 1.8, 11.2, 1.0);
            // centre divider posts
            boxP(NAVY, c, -0.6, -10.8, s * 5.4 - 0.5, 1.2, 10.8, 1.0);
        }
        // glossy base fairing
        box(NAVY, bx - 1.6, by - 0.6, -9.0, 3.2, 1.2, 18);
        box(CYAN, bx + 1.3, by - 0.9, -9.0, 0.4, 0.5, 18);
    }

    private void tower() {
        double th = 0.27;                // legs rake forward as they rise
        double[] zs = {-9.0, 9.0};
        for (double z : zs) {
            double bx = -18.5, by = -8.0;
            PartPose p1 = at(bx, by, z, 0, 0, th);
            boxP(NAVY, p1, -1.9, -16, -1.9, 3.8, 16, 3.8);
            boxP(CYAN, p1, 1.9, -15, -0.4, 0.4, 14, 0.8);       // neon strip on front face
            double ex = bx + 16 * Math.sin(th), ey = by - 16 * Math.cos(th);
            PartPose p2 = at(ex, ey, z, 0, 0, th);
            boxP(NAVY, p2, -1.5, -18.5, -1.5, 3.0, 18.5, 3.0);
            boxP(CYAN, p2, 1.5, -17.5, -0.4, 0.4, 16.5, 0.8);
            // base collar
            box(BLACK, bx - 2.4, by - 1.5, z - 2.4, 4.8, 3, 4.8);
        }
        double rx = -18.5 + 34.5 * Math.sin(th), ry = -8.0 - 34.5 * Math.cos(th);
        // roof slab (extends past the legs forward) with rounded corners faked by stepped slabs
        box(NAVY, rx - 17, ry - 1.2, -10.6, 28, 3.0, 21.2);
        box(BLACK, rx - 15, ry + 1.7, -9.6, 24, 0.8, 19.2);      // underside
        box(NAVY, rx - 19, ry - 0.2, -9.6, 2.2, 2.0, 19.2);       // rear lip
        box(NAVY, rx + 10.6, ry - 0.4, -9.6, 1.8, 2.0, 19.2);     // front lip
        box(CYAN, rx + 12.3, ry - 0.2, -10.0, 0.5, 0.7, 20);      // neon front edge
        box(CYAN, rx - 16.5, ry - 1.6, -10.6, 27, 0.4, 0.4);      // neon side edges (top)
        box(CYAN, rx - 16.5, ry - 1.6, 10.2, 27, 0.4, 0.4);
        box(GREY, rx - 9, ry - 1.8, -2.5, 14, 0.7, 5);            // roof rail detail
        // cross brace between legs
        box(BLACK, rx - 4.5, ry + 2.6, -9.0, 2.6, 1.6, 18);
    }
}
