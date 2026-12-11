package com.slopdims.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.slopdims.SlopCreature;

/** Renderer for the mod's own geometry and original Slop Dimensions textures. */
public final class SlopCreatureRenderer extends MobRenderer<SlopCreature, LivingEntityRenderState, SlopCreatureModel> {
    private final Identifier texture;

    public SlopCreatureRenderer(EntityRendererProvider.Context context, int style) {
        super(context, new SlopCreatureModel(context.bakeLayer(SlopCreatureModel.layer(style)), style), style == 10 ? 1.1F : 0.45F);
        String name = switch (style) {
            case 0 -> "petal_stalker";
            case 1 -> "thornback";
            case 2 -> "nectar_wisp";
            case 3 -> "briarling";
            case 4 -> "roseguard";
            case 5 -> "static_hound";
            case 6 -> "glitch_mite";
            case 7 -> "null_walker";
            case 8 -> "fracture_brute";
            case 9 -> "error_wraith";
            default -> "spine_floater";
        };
        this.texture = Identifier.fromNamespaceAndPath("slopdims", "textures/entity/" + name + ".png");
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return texture;
    }
}
