package com.slopdims.client;

import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import com.slopdims.SlopDims;

public final class NetherrackCreeperRenderer extends CreeperRenderer {
    public NetherrackCreeperRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(CreeperRenderState state) {
        return SlopDims.id("textures/entity/netherrack_creeper.png");
    }
}