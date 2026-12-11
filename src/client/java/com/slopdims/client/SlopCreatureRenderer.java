package com.slopdims.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.slopdims.SlopCreature;

/** Renderer for the mod's own geometry and entity registrations. */
public final class SlopCreatureRenderer extends MobRenderer<SlopCreature, LivingEntityRenderState, SlopCreatureModel> {
    private final Identifier texture;

    public SlopCreatureRenderer(EntityRendererProvider.Context context, int style) {
        super(context, new SlopCreatureModel(context.bakeLayer(SlopCreatureModel.layer(style)), style), style == 10 ? 1.1F : 0.45F);
        this.texture = switch (style) {
            case 0 -> Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png");
            case 1 -> Identifier.withDefaultNamespace("textures/entity/iron_golem/iron_golem.png");
            case 2 -> Identifier.withDefaultNamespace("textures/entity/phantom.png");
            case 3 -> Identifier.withDefaultNamespace("textures/entity/slime/slime.png");
            case 4 -> Identifier.withDefaultNamespace("textures/entity/warden/warden.png");
            case 5 -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf.png");
            case 6 -> Identifier.withDefaultNamespace("textures/entity/spider/spider.png");
            case 7 -> Identifier.withDefaultNamespace("textures/entity/enderman/enderman.png");
            case 8 -> Identifier.withDefaultNamespace("textures/entity/illager/ravager.png");
            case 9 -> Identifier.withDefaultNamespace("textures/entity/phantom.png");
            default -> Identifier.withDefaultNamespace("textures/entity/wither/wither.png");
        };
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
