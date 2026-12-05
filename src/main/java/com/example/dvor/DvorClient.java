package com.example.dvor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

public class DvorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(DvorMod.SVOI, context -> new PatsanRenderer(context, "svoi"));
        EntityRendererRegistry.register(DvorMod.CHUZHIE, context -> new PatsanRenderer(context, "chuzhie"));
    }

    static class PatsanRenderer extends HumanoidMobRenderer<Patsan, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
        private final Identifier texture;

        PatsanRenderer(EntityRendererProvider.Context context, String name) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
            texture = Identifier.fromNamespaceAndPath(DvorMod.ID, "textures/entity/" + name + ".png");
        }

        @Override
        public HumanoidRenderState createRenderState() {
            return new HumanoidRenderState();
        }

        @Override
        public Identifier getTextureLocation(HumanoidRenderState state) {
            return texture;
        }
    }
}
