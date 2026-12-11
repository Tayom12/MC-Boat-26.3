package com.example.neonboat.client;

import com.example.neonboat.NeonBoat;
import com.example.neonboat.NeonBoatMod;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class NeonBoatRenderer extends EntityRenderer<NeonBoat, NeonBoatRenderer.State> {
    private static final Identifier TEXTURE =
        Identifier.fromNamespaceAndPath(NeonBoatMod.MOD_ID, "textures/entity/neon_boat.png");

    public static class State extends EntityRenderState {
        public float yRot;
    }

    private final ModelPart root;

    public NeonBoatRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.root = ctx.bakeLayer(NeonBoatClient.LAYER);
        this.shadowRadius = 0.8f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(NeonBoat boat, State state, float partialTick) {
        super.extractRenderState(boat, state, partialTick);
        state.yRot = boat.getYRot(partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0f, 0.375f, 0.0f);
        pose.mulPose(new Matrix4f().rotationY((float) Math.toRadians(180.0f - state.yRot)));
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.mulPose(new Matrix4f().rotationY((float) Math.toRadians(90.0f))); // model bow is +X -> entity forward
        collector.submitModelPart(root, pose, RenderTypes.entityCutout(TEXTURE),
            state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
