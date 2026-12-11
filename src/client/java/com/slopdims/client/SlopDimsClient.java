package com.slopdims.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import com.slopdims.SlopCreatures;

public final class SlopDimsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (int style = 0; style <= 11; style++) {
            final int selectedStyle = style;
            ModelLayerRegistry.registerModelLayer(SlopCreatureModel.layer(style),
                () -> SlopCreatureModel.createLayer(selectedStyle));
        }
        EntityRenderers.register(SlopCreatures.PETAL_STALKER, c -> new SlopCreatureRenderer(c, 0));
        EntityRenderers.register(SlopCreatures.THORNBACK, c -> new SlopCreatureRenderer(c, 1));
        EntityRenderers.register(SlopCreatures.NECTAR_WISP, c -> new SlopCreatureRenderer(c, 2));
        EntityRenderers.register(SlopCreatures.BRIARLING, c -> new SlopCreatureRenderer(c, 3));
        EntityRenderers.register(SlopCreatures.ROSEGUARD, c -> new SlopCreatureRenderer(c, 4));
        EntityRenderers.register(SlopCreatures.STATIC_HOUND, c -> new SlopCreatureRenderer(c, 5));
        EntityRenderers.register(SlopCreatures.GLITCH_MITE, c -> new SlopCreatureRenderer(c, 6));
        EntityRenderers.register(SlopCreatures.NULL_WALKER, c -> new SlopCreatureRenderer(c, 7));
        EntityRenderers.register(SlopCreatures.FRACTURE_BRUTE, c -> new SlopCreatureRenderer(c, 8));
        EntityRenderers.register(SlopCreatures.ERROR_WRAITH, c -> new SlopCreatureRenderer(c, 9));
        EntityRenderers.register(SlopCreatures.SPINE_FLOATER, c -> new SlopCreatureRenderer(c, 10));
        EntityRenderers.register(SlopCreatures.SHELDON, c -> new SlopCreatureRenderer(c, 11));
        EntityRenderers.register(SlopCreatures.NETHERRACK_CREEPER, NetherrackCreeperRenderer::new);
    }
}
