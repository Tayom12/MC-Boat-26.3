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

    // ------------------------------------------------------------------ interior (high detail)

    private void seat(double x0, double z0) {
        // pedestal + base
        box(CHROME, x0 + 1.0, -3.15, z0 - 2.5, 4, 0.15, 5);          // foot plate
        box(BLACK, x0 + 2.0, -4.0, z0 - 1.2, 2, 0.9, 2.4);           // post
        box(BLACK, x0 + 0.2, -4.2, z0 - 3.2, 5.6, 0.6, 6.4);         // skirt
        // cushion built from layers
        box(WHITE, x0, -6.0, z0 - 3.6, 6, 1.8, 7.2);                 // core
        box(WHITE, x0 + 0.3, -6.6, z0 - 3.0, 5.0, 0.7, 6.0);         // top pad
        box(GREY, x0, -7.0, z0 - 4.0, 6, 1.2, 1.0);                  // side bolsters
        box(GREY, x0, -7.0, z0 + 3.0, 6, 1.2, 1.0);
        box(WHITE, x0 + 5.0, -6.9, z0 - 3.0, 1.2, 0.9, 6.0);         // thigh roll
        box(GREY, x0 + 5.8, -6.0, z0 - 3.4, 0.5, 1.6, 6.8);          // front lip
        box(BLACK, x0 + 0.3, -6.7, z0 - 3.05, 5.0, 0.12, 0.12);      // piping
        box(BLACK, x0 + 0.3, -6.7, z0 + 2.93, 5.0, 0.12, 0.12);
        box(BLACK, x0 + 0.3, -6.7, z0 - 3.0, 0.12, 0.12, 6.0);
        box(BLACK, x0 + 4.9, -6.7, z0 - 3.0, 0.12, 0.12, 6.0);
        box(CYAN, x0 + 0.6, -6.75, z0 - 0.15, 4.4, 0.1, 0.3);        // centre seam
        // armrests
        for (int s = -1; s <= 1; s += 2) {
            double az = z0 + s * 4.6;
            box(GREY, x0 + 0.5, -8.2, az - 0.5, 3.6, 1.0, 1.0);
            box(BLACK, x0 + 1.4, -7.2, az - 0.3, 1.2, 0.9, 0.6);
            box(CYAN, x0 + 0.7, -8.25, az - 0.1, 3.2, 0.1, 0.2);
        }
        // backrest (leans toward the stern), x<0 is behind the seat plane
        PartPose lean = at(x0, -5.8, z0, 0, 0, -0.14);
        boxP(BLACK, lean, -2.6, -9.8, -3.9, 0.4, 9.8, 7.8);          // rear shell
        boxP(WHITE, lean, -2.2, -9.5, -3.6, 2.2, 9.5, 7.2);          // core
        boxP(WHITE, lean, 0.0, -3.5, -3.4, 0.5, 3.0, 6.8);           // lumbar pad
        boxP(WHITE, lean, 0.0, -6.6, -3.2, 0.6, 3.0, 6.4);           // mid pad
        boxP(WHITE, lean, 0.0, -9.2, -3.0, 0.5, 2.5, 6.0);           // shoulder pad
        boxP(BLACK, lean, 0.05, -3.65, -3.4, 0.45, 0.15, 6.8);       // piping between pads
        boxP(BLACK, lean, 0.05, -6.75, -3.2, 0.45, 0.15, 6.4);
        boxP(BLACK, lean, 0.05, -9.35, -3.0, 0.45, 0.15, 6.0);
        boxP(CYAN, lean, 0.62, -9.0, -1.8, 0.2, 8.0, 0.5);           // neon stripes
        boxP(CYAN, lean, 0.62, -9.0, 1.3, 0.2, 8.0, 0.5);
        boxP(BLACK, lean, -2.6, -10.0, -3.9, 2.8, 0.3, 7.8);         // top cap
        // headrest
        boxP(WHITE, lean, -2.0, -13.4, -2.6, 1.8, 3.6, 5.2);
        boxP(WHITE, lean, -0.2, -13.2, -2.4, 0.5, 3.2, 4.8);
        boxP(BLACK, lean, -0.25, -10.0, -2.4, 0.15, 0.15, 4.8);
        boxP(CHROME, lean, -1.5, -10.0, -1.6, 0.5, 0.8, 0.5);        // posts
        boxP(CHROME, lean, -1.5, -10.0, 1.1, 0.5, 0.8, 0.5);
        boxP(CYAN, lean, 0.35, -12.8, -0.3, 0.15, 2.6, 0.6);
        // wrap-around wings
        for (int s = -1; s <= 1; s += 2) {
            PartPose wing = at(x0, -5.8, z0 + s * 3.9, 0, s * 0.18, -0.14);
            double wz = s > 0 ? 0 : -1.3;
            boxP(GREY, wing, -2.6, -8.8, wz, 3.4, 8.8, 1.3);
            boxP(BLACK, wing, -2.6, -8.9, wz, 3.4, 0.25, 1.3);
            boxP(CYAN, wing, 0.8, -7.5, wz + 0.4, 0.15, 5.0, 0.5);
        }
        // seat belt strap + buckle
        boxP(BLACK, lean, 0.7, -9.0, -2.6, 0.15, 8.2, 0.9);
        boxP(CHROME, lean, 0.7, -2.0, -2.7, 0.2, 1.0, 1.1);
    }

    private void wheel(double cx, double cy, double cz, double tilt) {
        PartPose sw = at(cx, cy, cz, 0, 0, tilt);
        double r = 2.6;
        for (int k = 0; k < 12; k++) {
            double a = Math.toRadians(k * 30.0);
            double py = r * Math.sin(a), pz = r * Math.cos(a);
            double px = cx - py * Math.sin(tilt), pyy = cy + py * Math.cos(tilt);
            PartPose seg = at(px, pyy, cz + pz, -(a + Math.PI / 2), 0, tilt);
            boxP(k == 9 ? CYAN : BLACK, seg, -0.35, -0.35, -0.9, 0.7, 0.7, 1.8);
        }
        boxP(BLACK, sw, -0.3, -0.3, -2.6, 0.6, 0.6, 5.2);            // spokes
        boxP(BLACK, sw, -0.3, 0.0, -0.3, 0.6, 2.6, 0.6);
        boxP(CHROME, sw, -0.45, -0.7, -0.7, 0.9, 1.4, 1.4);          // hub
        boxP(CYAN, sw, -0.5, -0.2, -0.2, 0.2, 0.4, 0.4);
    }

    private void cockpit() {
        double[] zs = {-9.0, 9.0};
        for (double z : zs) { seat(-21, z); seat(-2.5, z); }

        // floor: non-slip ribs and border
        for (double x = -22; x < 10; x += 3) box(GREY, x, -3.2, -15.5, 1.2, 0.25, 31);
        box(CYAN, -22, -3.3, -16.3, 33, 0.2, 0.3);
        box(CYAN, -22, -3.3, 16.0, 33, 0.2, 0.3);

        // side wall padding panels with piping
        for (int i = 0; i < 5; i++) {
            double x = -22 + i * 6.5;
            box(GREY, x, -8.0, 16.2, 5.2, 4.0, 0.7);
            box(GREY, x, -8.0, -16.9, 5.2, 4.0, 0.7);
            box(BLACK, x, -8.1, 16.1, 5.2, 0.25, 0.9);
            box(BLACK, x, -8.1, -17.0, 5.2, 0.25, 0.9);
        }
        box(CYAN, -22, -4.2, 15.9, 32, 0.2, 0.3);
        box(CYAN, -22, -4.2, -16.2, 32, 0.2, 0.3);

        // centre console
        box(GREY, -20, -5.4, -2.2, 31, 2.8, 4.4);
        box(WHITE, -20, -6.1, -1.8, 9, 0.7, 3.6);
        box(WHITE, -9.5, -6.1, -1.8, 5, 0.7, 3.6);
        box(WHITE, -3.5, -6.1, -1.8, 5, 0.7, 3.6);
        box(CYAN, -20, -5.6, -0.4, 31, 0.3, 0.8);
        box(BLACK, -20, -6.2, -2.0, 31, 0.15, 0.15);
        box(BLACK, -20, -6.2, 1.85, 31, 0.15, 0.15);
        for (double cx : new double[]{-17.5, -12.5}) {                // cup holders
            box(BLACK, cx, -6.3, -1.2, 2.6, 0.3, 2.4);
            box(CHROME, cx - 0.2, -6.5, -1.4, 3.0, 0.2, 0.25);
            box(CHROME, cx - 0.2, -6.5, 1.15, 3.0, 0.2, 0.25);
            box(CHROME, cx - 0.2, -6.5, -1.4, 0.25, 0.2, 2.8);
            box(CHROME, cx + 2.55, -6.5, -1.4, 0.25, 0.2, 2.8);
        }
        // throttle lever
        box(BLACK, 1.0, -6.4, -1.0, 6.0, 0.7, 2.0);
        box(CYAN, 1.4, -6.5, -0.15, 5.2, 0.15, 0.3);
        box(CHROME, 3.4, -9.0, -0.5, 0.9, 2.7, 1.0);
        box(BLACK, 3.2, -9.8, -0.8, 1.4, 0.9, 1.6);
        box(CYAN, 3.9, -9.6, -0.2, 0.15, 0.4, 0.4);

        // dashboard shell
        box(BLACK, 11.5, -13.5, -17.2, 3.6, 10.5, 34.4);
        box(NAVY, 10.8, -14.0, -17.2, 2.6, 1.0, 34.4);
        box(CYAN, 10.6, -14.2, -16.5, 0.5, 0.4, 33);
        box(GREY, 10.8, -7.4, -17, 0.7, 3.6, 13.0);                   // glove box
        box(BLACK, 10.6, -7.5, -17, 0.3, 0.2, 13.0);
        box(BLACK, 10.6, -3.9, -17, 0.3, 0.2, 13.0);
        box(CHROME, 10.2, -6.0, -11.5, 0.5, 0.5, 3.0);                // handle
        // driver instrument cluster
        box(BLACK, 9.8, -14.8, 4.5, 3.4, 1.0, 9.0);                   // hood
        box(BLACK, 11.0, -13.2, 5.0, 0.5, 3.6, 8.0);
        box(GLASS, 10.7, -12.9, 5.4, 0.35, 2.8, 7.2);
        for (double gz : new double[]{6.7, 10.2}) {                   // two round-ish gauges
            box(CHROME, 10.4, -12.6, gz, 0.3, 0.35, 1.6);
            box(CHROME, 10.4, -10.55, gz, 0.3, 0.35, 1.6);
            box(CHROME, 10.4, -12.4, gz, 0.3, 2.0, 0.35);
            box(CHROME, 10.4, -12.4, gz + 1.25, 0.3, 2.0, 0.35);
            box(CYAN, 10.3, -11.9, gz + 0.7, 0.2, 0.9, 0.2);
            box(BLACK, 10.5, -12.2, gz + 0.35, 0.2, 1.5, 0.9);
        }
        // centre touch screen
        box(BLACK, 10.6, -13.0, -3.8, 0.8, 4.4, 7.6);
        box(GLASS, 10.2, -12.6, -3.4, 0.5, 3.6, 6.8);
        for (int i = 0; i < 3; i++) box(CYAN, 9.95, -12.0 + i * 1.0, -3.0, 0.25, 0.5, i == 1 ? 5.2 : 3.0);
        for (int i = 0; i < 4; i++) box(CHROME, 9.95, -9.4, -3.0 + i * 1.6, 0.25, 0.5, 0.8);
        // air vents
        for (int i = 0; i < 4; i++) box(GREY, 10.3, -12.0 + i * 0.7, -14.8, 0.6, 0.35, 6.0);
        for (int i = 0; i < 3; i++) box(GREY, 10.3, -12.0 + i * 0.7, 14.0, 0.6, 0.35, 2.8);
        // switch row
        box(BLACK, 10.5, -9.3, -16.4, 0.5, 1.4, 13);
        for (int i = 0; i < 7; i++) box(i % 2 == 0 ? CHROME : CYAN, 10.2, -9.0, -16.0 + i * 1.8, 0.5, 0.6, 0.8);

        // steering wheel (ring of 12 segments) + column
        wheel(7.0, -10.5, 9.0, -0.8);
        box(BLACK, 7.5, -11.0, 8.3, 4.2, 1.6, 1.4);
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
