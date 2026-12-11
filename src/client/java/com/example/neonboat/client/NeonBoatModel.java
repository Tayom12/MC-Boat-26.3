package com.example.neonboat.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * Geometry approximating the screenshot. Units are model pixels (16 = 1 block).
 * Texture is 128x128 made of flat colour zones: dark (v 0-63), white (v 64-87), cyan (v 88-111), glass (v 112-127).
 * Y is DOWN in model space (vanilla convention), so negative y = up. Bow points toward +X here; the renderer rotates it.
 */
public final class NeonBoatModel {
    private static final int DARK = 0, WHITE = 64, CYAN = 88, GLASS = 112;

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Hull: main body + tapered bow steps
        root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-18f, -6f, -9f, 30f, 6f, 18f), PartPose.ZERO);
        root.addOrReplaceChild("bow1", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(12f, -6f, -7f, 8f, 5f, 14f), PartPose.ZERO);
        root.addOrReplaceChild("bow2", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(20f, -5f, -4f, 8f, 4f, 8f), PartPose.ZERO);
        root.addOrReplaceChild("bow_tip", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(28f, -4f, -2f, 4f, 3f, 4f), PartPose.ZERO);
        // Foredeck
        root.addOrReplaceChild("deck", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(2f, -8f, -8f, 20f, 2f, 16f), PartPose.ZERO);
        // Cyan trim along both sides + side accent
        root.addOrReplaceChild("trim_l", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-17f, -7f, -9.5f, 34f, 1f, 1f), PartPose.ZERO);
        root.addOrReplaceChild("trim_r", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-17f, -7f, 8.5f, 34f, 1f, 1f), PartPose.ZERO);
        root.addOrReplaceChild("accent_l", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-6f, -4f, -9.5f, 14f, 2f, 1f), PartPose.ZERO);
        root.addOrReplaceChild("accent_r", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-6f, -4f, 8.5f, 14f, 2f, 1f), PartPose.ZERO);

        // Windshield (glass) + dark frame
        root.addOrReplaceChild("glass", CubeListBuilder.create().texOffs(0, GLASS)
            .addBox(0f, -16f, -7f, 1f, 8f, 14f), PartPose.rotation(0f, 0f, 0.35f));
        root.addOrReplaceChild("frame_l", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-1f, -17f, -8f, 3f, 9f, 2f), PartPose.rotation(0f, 0f, 0.35f));
        root.addOrReplaceChild("frame_r", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-1f, -17f, 6f, 3f, 9f, 2f), PartPose.rotation(0f, 0f, 0.35f));
        root.addOrReplaceChild("dash", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-4f, -12f, -8f, 4f, 6f, 16f), PartPose.ZERO);

        // Four white seats: 2 front, 2 rear
        float[][] seats = {{-4f,-6f},{-4f,1f},{-13f,-6f},{-13f,1f}};
        int n = 0;
        for (float[] s : seats) {
            root.addOrReplaceChild("seat" + n++, CubeListBuilder.create().texOffs(0, WHITE)
                .addBox(s[0], -13f, s[1], 5f, 7f, 5f), PartPose.ZERO);
        }
        // White side benches
        root.addOrReplaceChild("bench_l", CubeListBuilder.create().texOffs(0, WHITE)
            .addBox(-17f, -8f, -8f, 14f, 2f, 3f), PartPose.ZERO);
        root.addOrReplaceChild("bench_r", CubeListBuilder.create().texOffs(0, WHITE)
            .addBox(-17f, -8f, 5f, 14f, 2f, 3f), PartPose.ZERO);

        // Rear tower canopy: two raked pillars, roof, cyan strips
        root.addOrReplaceChild("pillar_l", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-2f, -34f, -2f, 3f, 30f, 3f), PartPose.offsetAndRotation(-14f, 0f, -9f, 0f, 0f, 0.0f));
        root.addOrReplaceChild("pillar_r", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-2f, -34f, -2f, 3f, 30f, 3f), PartPose.offsetAndRotation(-14f, 0f, 11f, 0f, 0f, 0.0f));
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-20f, -38f, -10f, 22f, 4f, 22f), PartPose.ZERO);
        root.addOrReplaceChild("roof_trim_front", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(2f, -37f, -10f, 1f, 1f, 22f), PartPose.ZERO);
        root.addOrReplaceChild("pillar_strip_l", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-12.5f, -33f, -9.5f, 1f, 26f, 1f), PartPose.ZERO);
        root.addOrReplaceChild("pillar_strip_r", CubeListBuilder.create().texOffs(0, CYAN)
            .addBox(-12.5f, -33f, 9.5f, 1f, 26f, 1f), PartPose.ZERO);
        // Outboard stub at the stern
        root.addOrReplaceChild("stern", CubeListBuilder.create().texOffs(0, DARK)
            .addBox(-22f, -5f, -6f, 4f, 4f, 12f), PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }
}
