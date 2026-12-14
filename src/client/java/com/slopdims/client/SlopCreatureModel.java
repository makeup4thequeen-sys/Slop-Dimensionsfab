package com.slopdims.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.slopdims.SlopDims;

/** Hand-built block geometry: every creature style receives its own silhouette and model layer. */
public final class SlopCreatureModel extends EntityModel<LivingEntityRenderState> {
    private final int style;
    public SlopCreatureModel(ModelPart root, int style) {
        super(root);
        this.style = style;
        if (style == 11) {
            root.xScale = 0.125F;
            root.yScale = 0.125F;
            root.zScale = 0.125F;
        }
    }

    public static ModelLayerLocation layer(int style) {
        return new ModelLayerLocation(SlopDims.id("creature_" + style), "main");
    }

    public static LayerDefinition createLayer(int style) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        if (style == 11) {
            // Sheldon is a camera-facing sprite with a human-sized, non-stretched silhouette.
            root.addOrReplaceChild("sheldon_sprite", CubeListBuilder.create().texOffs(64, 16)
                .addBox(-42.0F, -218.0F, -0.5F, 84.0F, 218.0F, 1.0F), PartPose.ZERO);
            return LayerDefinition.create(mesh, 512, 256);
        }
        float bodyW = style == 10 ? 12 : (style == 8 ? 10 : 7 + (style % 3));
        float bodyH = style == 10 ? 14 : (style == 8 ? 10 : 8);
        root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-bodyW / 2, -bodyH / 2, -3, bodyW, bodyH, 6), PartPose.offset(0, 12, 0));
        root.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(0, 20)
            .addBox(-4, -4, -4, style == 10 ? 10 : 8, style == 10 ? 8 : 7, 7),
            PartPose.offset(0, style == 10 ? 1 : 3, -1));
        if (style == 10) {
            // Spine Floater: blocky skull/brain cap, long vertebral column and rib-like side bones.
            root.addOrReplaceChild("brain", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4, -3, -4, 8, 5, 8), PartPose.offset(1, -5, 0));
            for (int i = 0; i < 7; i++) {
                root.addOrReplaceChild("vertebra_" + i, CubeListBuilder.create().texOffs(32, 16)
                    .addBox(-2, -1, -2, 4, 3, 4), PartPose.offset(0, 10 + i * 2, 0));
                root.addOrReplaceChild("rib_left_" + i, CubeListBuilder.create().texOffs(32, 24)
                    .addBox(-5, -1, -1, 5, 2, 2), PartPose.offset(-1, 11 + i * 2, 0));
                root.addOrReplaceChild("rib_right_" + i, CubeListBuilder.create().texOffs(32, 24)
                    .addBox(0, -1, -1, 5, 2, 2), PartPose.offset(1, 11 + i * 2, 0));
            }
        } else {
            root.addOrReplaceChild("limb_left", CubeListBuilder.create().texOffs(0, 36)
                .addBox(-2, 0, -2, style == 8 ? 5 : 3, style == 8 ? 11 : 8, 4),
                PartPose.offset(-bodyW / 2, 15, 0));
            root.addOrReplaceChild("limb_right", CubeListBuilder.create().texOffs(0, 36)
                .addBox(-1, 0, -2, style == 8 ? 5 : 3, style == 8 ? 11 : 8, 4),
                PartPose.offset(bodyW / 2 - 1, 15, 0));
            if (style == 1 || style == 4 || style == 5 || style == 8) {
                root.addOrReplaceChild("spines", CubeListBuilder.create().texOffs(20, 36)
                    .addBox(-1, -9, -1, 2, 10, 2), PartPose.offset(0, 9, 4));
            }
            if (style == 2 || style == 6 || style == 9) {
                root.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(40, 36)
                    .addBox(-2, -8, -1, 4, 8, 2), PartPose.offset(0, 2, -3));
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }
}
