package com.talhanation.smallships.client.model.sail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * Sail plan extracted from the supplied Blockbench galleon model.
 *
 * The ship mesh keeps the wooden masts/yards while these panels are rendered
 * with Small Ships' normal coloured sail textures and five sail states.
 */
public class GalleonSailModel extends SailModel {
    private static final float MODEL_LIFT_UNITS = (float) (GalleonEntity.MODEL_VERTICAL_OFFSET * 16.0D / 1.3D);

    private final ModelPart rig;
    private final ModelPart[] sailStates = new ModelPart[5];

    public GalleonSailModel() {
        ModelPart root = createBodyLayer().bakeRoot();
        this.rig = root.getChild("galleon_sails");
        for (int state = 0; state < this.sailStates.length; state++) {
            this.sailStates[state] = this.rig.getChild("state_" + state);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rig = root.addOrReplaceChild("galleon_sails", CubeListBuilder.create(), PartPose.ZERO);

        rig.addOrReplaceChild("state_0", CubeListBuilder.create(), PartPose.ZERO);
        addSailState(rig, 1, 0.25F);
        addSailState(rig, 2, 0.50F);
        addSailState(rig, 3, 0.75F);
        addSailState(rig, 4, 1.00F);

        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void addSailState(PartDefinition rig, int stateNumber, float deployment) {
        PartDefinition state = rig.addOrReplaceChild("state_" + stateNumber, CubeListBuilder.create(), PartPose.ZERO);

        // Reproduce the Blockbench hierarchy so the sail panels line up exactly
        // with the mast and yard pivots in GalleonModel.
        PartDefinition body = state.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(5.0F, 4.0F - MODEL_LIFT_UNITS, 15.0F));

        addRearSails(body, deployment);
        addFrontSails(body, deployment);
    }

    private static void addRearSails(PartDefinition body, float deployment) {
        PartDefinition back = body.addOrReplaceChild("back", CubeListBuilder.create(),
                PartPose.offset(-4.5718F, 4.2719F, -15.7137F));

        float h = 39.0F * deployment;
        float d = 39.0F * deployment;

        PartDefinition middlemast = back.addOrReplaceChild("middlemast",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(7.3176F, 29.6731F, -30.1684F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(-66.1754F, 29.6731F, -30.1684F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-0.4282F, -129.7385F, 54.8565F, 0.0F, 0.0F, 0.7854F));

        middlemast.addOrReplaceChild("cube_r26",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, 40.8379F, 13.8089F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, 40.8379F, 13.8089F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(7.0711F, 61.7595F, -12.3666F, -0.3927F, 0.0F, 0.0F));

        middlemast.addOrReplaceChild("cube_r27_sails",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, -0.39F, -19.0994F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, -0.39F, -19.0994F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(7.0711F, 61.7595F, -12.3666F, 0.3927F, 0.0F, 0.0F));

        middlemast.addOrReplaceChild("cube_r28",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, -35.2875F, 10.1325F,
                                73.0F, 0.0F, d, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, -35.2875F, 10.1325F,
                                73.0F, 0.0F, d, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(7.0711F, 61.7595F, -12.3666F, 0.7854F, 0.0F, 0.0F));
    }

    private static void addFrontSails(PartDefinition body, float deployment) {
        PartDefinition front = body.addOrReplaceChild("front", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -16.0F));

        float h = 39.0F * deployment;
        float d = 39.0F * deployment;

        PartDefinition frontmast = front.addOrReplaceChild("frontmast",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(49.0369F, 32.4635F, -29.1684F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(-24.4561F, 32.4635F, -29.1684F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-5.0F, -143.4666F, -30.8571F, 0.0F, 0.0F, 0.7854F));

        frontmast.addOrReplaceChild("cube_r42",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, 40.8379F, 13.8089F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, 40.8379F, 13.8089F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(48.7904F, 64.5498F, -11.3666F, -0.3927F, 0.0F, 0.0F));

        frontmast.addOrReplaceChild("cube_r43_sails",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, -0.39F, -19.0994F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, -0.39F, -19.0994F,
                                73.0F, h, 0.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(48.7904F, 64.5498F, -11.3666F, 0.3927F, 0.0F, 0.0F));

        frontmast.addOrReplaceChild("cube_r44",
                CubeListBuilder.create()
                        .texOffs(0, 0).mirror().addBox(-73.2465F, -35.2875F, 10.1325F,
                                73.0F, 0.0F, d, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 0).mirror().addBox(0.2465F, -35.2875F, 10.1325F,
                                73.0F, 0.0F, d, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(48.7904F, 64.5498F, -11.3666F, 0.7854F, 0.0F, 0.0F));
    }

    @Override
    public void setupAnim(Ship ship, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        int activeState = Mth.clamp(ship.getData(Ship.SAIL_STATE).intValue(), 0, 4);
        for (int state = 0; state < this.sailStates.length; state++) {
            this.sailStates[state].visible = state == activeState;
        }
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.rig.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
