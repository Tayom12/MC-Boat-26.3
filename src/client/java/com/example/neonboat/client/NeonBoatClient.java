package com.example.neonboat.client;

import com.example.neonboat.NeonBoatMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

public class NeonBoatClient implements ClientModInitializer {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(NeonBoatMod.MOD_ID, "neon_boat"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, NeonBoatModel::createLayer);
        EntityRenderers.register(NeonBoatMod.NEON_BOAT, NeonBoatRenderer::new);
    }
}
