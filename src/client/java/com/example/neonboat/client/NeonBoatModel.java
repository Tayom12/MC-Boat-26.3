package com.example.neonboat.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * Wide, high-detail speedboat. Model space: +X = bow, Y is DOWN, Z = sideways. 16 units = 1 block.
 * Hull is lofted from thin slices (plan-form / sheer / keel curves). Texture is 256x512 flat bands, 64 px each.
 */
public final class NeonBoatModel {
    static final int NAVY = 0, BLACK = 64, WHITE = 128, GREY = 192, CYAN = 256, TEAL = 320, GLASS = 384, CHROME = 448;

    static final double W = 19.2;      // half width of the hull  (boat is ~2.4 blocks wide)
    static final double BOW = 14;      // x where the pointed bow begins (cockpit is behind this)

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

    static double halfWidth(double x) {
        double u = x - BOW;
        if (u >= 0) return W * Math.pow(Math.max(0, 1 - u / 43.0), 0.75);
        if (x < -34) return W - (-34 - x) * 0.15;
        return W;
    }
    static double sheer(double x) {
        double s = Math.max(0, Math.min(1, x / 60.0));
        return -9 - 3 * (s * s * (3 - 2 * s));
    }
    static double keel(double x) {
        return x < BOW + 2 ? 0 : -7 * Math.pow((x - BOW - 2) / 41.0, 1.8);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        NeonBoatModel m = new NeonBoatModel(mesh.getRoot());
        m.hull();
        m.cockpit();
        m.windshield();
        m.tower();
        return LayerDefinition.create(mesh, 256, 512);
    }

    private void hull() {
        double wt = halfWidth(-44);
        box(NAVY, -45.2, sheer(-44), -wt, 1.2, -sheer(-44), wt * 2);
        box(CYAN, -45.5, sheer(-44) - 0.3, -wt, 0.4, 0.8, wt * 2);

        for (double x = -44; x < 58; x += 2) {
            double xc = x + 1, w = halfWidth(xc);
            if (w < 0.5) continue;
            double top = sheer(xc), bot = keel(xc), h = bot - top;

            if (xc < BOW) {
                // open cockpit: side walls, inner liner, floor
                box(NAVY, x, top, w - 1.6, 2, h, 1.6);
                box(NAVY, x, top, -w, 2, h, 1.6);
                box(BLACK, x, bot - 3, -(w - 1.0), 2, 3, (w - 1.0) * 2);
                box(BLACK, x, top + h * 0.5, w - 2.4, 2, h * 0.5, 0.8);
                box(BLACK, x, top + h * 0.5, -(w - 2.4) - 0.8, 2, h * 0.5, 0.8);
            } else {
                // solid bow: navy upper, narrower black lower (V hull)
                box(NAVY, x, top, -w, 2, h * 0.6, w * 2);
                double lw = w * 0.62;
                box(BLACK, x, top + h * 0.6, -lw, 2, h * 0.4, lw * 2);
            }
            // neon sheer line, both sides
            box(CYAN, x, top - 0.35, w - 0.7, 2, 0.7, 0.7);
            box(CYAN, x, top - 0.35, -w, 2, 0.7, 0.7);

            // teal diagonal flank accents
            if (xc > -12 && xc < 18 && ((int) Math.floor(xc / 2)) % 2 == 0) {
                double yy = top + h * 0.30 + (xc + 12) * 0.05;
                box(TEAL, x, yy, w - 0.05, 2, 2.0, 0.35);
                box(TEAL, x, yy, -w - 0.3, 2, 2.0, 0.35);
            }
        }
        // long stern deck behind the seats / under the tower braces (1 extra block at the back)
        box(WHITE, -43.5, -7.3, -16.5, 20.5, 1.6, 33);
        box(BLACK, -43.5, -5.7, -16.5, 20.5, 2.7, 33);
        box(CYAN, -43.5, -7.5, -16.5, 0.5, 0.5, 33);            // neon edge at the very back
        box(CYAN, -24.0, -7.5, -16.5, 0.5, 0.5, 33);            // neon line at the seat end
        box(GREY, -40, -7.6, -6, 10, 0.5, 12);                  // engine hatch panel
        box(BLACK, -39.5, -7.9, -5.5, 9, 0.4, 11);
        box(CHROME, -44.2, -6.8, -11, 0.5, 2.0, 2.0);           // rear cleats
        box(CHROME, -44.2, -6.8, 9, 0.5, 2.0, 2.0);
    }

    private void seat(double x0, double z0) {
        box(WHITE, x0, -6.0, z0 - 4, 6, 2.2, 8);                  // cushion
        box(GREY, x0, -6.4, z0 - 4, 6, 0.5, 1.0);                 // cushion bolsters
        box(GREY, x0, -6.4, z0 + 3, 6, 0.5, 1.0);
        box(BLACK, x0 + 1.5, -3.8, z0 - 3, 3, 1.3, 6);            // base
        PartPose lean = at(x0, -5.8, z0, 0, 0, -0.14);           // backrest leans toward stern
        boxP(WHITE, lean, -2.4, -9.5, -4, 2.4, 9.5, 8);
        boxP(WHITE, lean, -2.2, -13.2, -2.8, 2.0, 3.6, 5.6);      // headrest
        boxP(GREY, lean, -2.8, -8.5, -4.9, 3.0, 8.0, 1.0);        // side bolsters
        boxP(GREY, lean, -2.8, -8.5, 3.9, 3.0, 8.0, 1.0);
        boxP(CYAN, lean, 0.05, -8.0, -0.5, 0.35, 7.0, 1.0);       // neon stripe
        boxP(BLACK, lean, -2.6, -9.9, -4.0, 0.4, 0.4, 8);
    }

    private void cockpit() {
        // two rows, two seats each, lots of legroom: rear row ~10px, front row ~8.5px free in front of the seats
        double[] zs = {-9.0, 9.0};
        for (double z : zs) { seat(-21, z); seat(-2.5, z); }
        // centre console between the seats
        box(GREY, -20, -5.4, -2.2, 31, 2.8, 4.4);
        box(CYAN, -20, -5.6, -0.4, 31, 0.3, 0.8);
        // dashboard across the whole width
        box(BLACK, 11.5, -13.5, -17.2, 3.6, 10.5, 34.4);
        box(NAVY, 10.8, -14.0, -17.2, 2.6, 1.0, 34.4);
        box(CYAN, 10.6, -14.2, -16.5, 0.5, 0.4, 33);
        box(CHROME, 11.3, -11.5, -4.0, 0.3, 2.0, 3.0);            // gauges
        box(CHROME, 11.3, -11.5, 1.0, 0.3, 2.0, 3.0);
        // steering wheel in front of the right-hand front seat
        PartPose sw = at(7.0, -10.5, 9.0, 0, 0, -0.8);
        boxP(BLACK, sw, -0.3, -2.6, -2.6, 0.6, 0.6, 5.2);
        boxP(BLACK, sw, -0.3, 2.0, -2.6, 0.6, 0.6, 5.2);
        boxP(BLACK, sw, -0.3, -2.6, -2.6, 0.6, 5.2, 0.6);
        boxP(BLACK, sw, -0.3, -2.6, 2.0, 0.6, 5.2, 0.6);
        boxP(CHROME, sw, -0.3, -0.5, -0.5, 0.6, 1.0, 1.0);
        box(BLACK, 7.5, -11.0, 8.3, 4.2, 1.6, 1.4);               // column
    }

    private void windshield() {
        double bx = 15.5, by = sheer(15.5) + 0.4;
        PartPose c = at(bx, by, 0, 0, 0, -0.45);                  // raked back
        // big centre pane + divider + neon header
        boxP(GLASS, c, -0.3, -11.5, -9.0, 0.6, 11.5, 18.0);
        boxP(NAVY, c, -0.7, -12.4, -9.6, 1.4, 1.0, 19.2);
        boxP(CYAN, c, 0.45, -12.3, -9.6, 0.3, 0.5, 19.2);
        boxP(NAVY, c, -0.7, -11.8, -0.6, 1.4, 11.8, 1.2);
        for (int s = -1; s <= 1; s += 2) {
            // junction strut between centre pane and wing
            boxP(NAVY, c, -0.7, -11.8, s * 9.0 - 0.6, 1.4, 11.8, 1.2);
            // swept wing pane
            PartPose wp = at(bx - 0.3, by, s * 9.0, 0, -s * 0.6, -0.45);
            double z0 = s > 0 ? 0 : -7.4;
            boxP(GLASS, wp, -0.3, -11.0, z0, 0.6, 11.0, 7.4);
            boxP(NAVY, wp, -0.7, -11.9, z0 - 0.2, 1.4, 1.0, 7.8);
            boxP(CYAN, wp, 0.45, -11.8, z0 - 0.2, 0.3, 0.5, 7.8);
            // dark wedge fairing beside the wing, stepping down toward the stern
            for (int i = 0; i < 7; i++) {
                double hh = 12.5 - i * 1.7;
                double xx = bx - 0.8 - i * 1.7;
                double zz = s > 0 ? 15.4 : -19.0;
                double sy = sheer(xx);
                box(NAVY, xx - 1.7, sy - hh, zz, 1.7, hh, 3.6);
                box(CYAN, xx - 1.7, sy - hh - 0.35, zz, 1.7, 0.4, 3.6);
            }
        }
        box(NAVY, bx - 1.8, by - 0.6, -W + 0.5, 3.6, 1.2, 2 * W - 1);   // base fairing
        box(CYAN, bx + 1.4, by - 0.9, -W + 0.5, 0.4, 0.5, 2 * W - 1);
    }

    private void tower() {
        double th = 0.32;                                       // legs rake forward as they rise
        double bx = -26, by = -9.0, zl = 18.4;
        double L1 = 18, L2 = 20;
        for (int s = -1; s <= 1; s += 2) {
            double z = s * zl;
            PartPose p1 = at(bx, by, z, 0, 0, th);
            boxP(NAVY, p1, -2.2, -L1, -2.2, 4.4, L1, 4.4);
            boxP(CYAN, p1, 2.2, -L1 + 1, -0.5, 0.4, L1 - 3, 1.0);
            double ex = bx + L1 * Math.sin(th), ey = by - L1 * Math.cos(th);
            PartPose p2 = at(ex, ey, z, 0, 0, th);
            boxP(NAVY, p2, -1.7, -L2, -1.7, 3.4, L2, 3.4);
            boxP(CYAN, p2, 1.7, -L2 + 1, -0.5, 0.4, L2 - 2, 1.0);
            box(BLACK, bx - 2.8, by - 1.5, z - 2.8, 5.6, 3, 5.6);   // base collar
            // thick rear diagonal brace: starts at the stern corner and joins the leg about 2/3 of the way up
            PartPose br = at(-30.5, by, z, 0, 0, 0.48);
            boxP(NAVY, br, -2.3, -27, -2.2, 4.6, 27, 4.4);
            box(BLACK, -33.2, by - 1.5, z - 2.7, 5.8, 3, 5.4);          // stern corner block
        }
        double tx = bx + (L1 + L2) * Math.sin(th), ty = by - (L1 + L2) * Math.cos(th);
        // cross brace between the legs
        PartPose cb = at(bx + L1 * Math.sin(th), by - L1 * Math.cos(th), 0, 0, 0, th);
        boxP(BLACK, cb, -1.3, -8, -18, 2.6, 1.6, 36);
        // roof: long slab reaching far forward of the legs, front edge a little lower
        PartPose rp = at(tx, ty, 0, 0, 0, 0.05);
        boxP(NAVY, rp, -2.4, -2.4, -21, 30.4, 3.0, 42);            // roof starts at the legs, reaches forward only
        boxP(BLACK, rp, -1.0, 0.6, -19, 27.5, 0.8, 38);            // underside
        boxP(NAVY, rp, 27.5, -1.6, -19, 2.0, 2.2, 38);             // front lip
        boxP(CYAN, rp, 29.4, -1.2, -20, 0.5, 0.8, 40);             // neon front edge
        boxP(CYAN, rp, -2.0, -2.8, -21, 30, 0.4, 0.4);             // neon side edges
        boxP(CYAN, rp, -2.0, -2.8, 20.6, 30, 0.4, 0.4);
        boxP(GREY, rp, 4, -3.1, -4, 18, 0.7, 8);                 // roof rail
    }
}
