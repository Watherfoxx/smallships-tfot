package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import com.talhanation.smallships.world.entity.ship.GalleonDeck;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Galleon model adapted from the supplied Blockbench 4.8.1 export.
 *
 * The refreshed Blockbench export no longer contains visual helper hitboxes. Embedded
 * sail cloth/flags are removed from this layer because Small Ships renders
 * coloured, state-dependent sails and banners separately.
 */
public class GalleonModel extends ShipModel<GalleonEntity> {
	private static final float MODEL_LIFT_UNITS = (float) (GalleonEntity.MODEL_VERTICAL_OFFSET * 16.0D / 1.3D);

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation(SmallShipsMod.MOD_ID, GalleonEntity.ID + "_model"), "main");

	private final ModelPart root;
	private final ModelPart wheel;

	public GalleonModel(ModelPart root) {
		this.root = root;
		ModelPart body = root.getChild("body");
		this.wheel = body.getChild("back").getChild("steerwheel");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(5.0F, 4.0F - MODEL_LIFT_UNITS, 15.0F));

		PartDefinition p_cargo = body.addOrReplaceChild("p_cargo", CubeListBuilder.create(), PartPose.offset(-3.0565F, -21.2389F, 102.991F));

		PartDefinition p_driver = body.addOrReplaceChild("p_driver", CubeListBuilder.create(), PartPose.offset(-5.0F, -32.203F, 82.2812F));

		PartDefinition back = body.addOrReplaceChild("back", CubeListBuilder.create().texOffs(2, 2).addBox(-23.9282F, -15.4974F, 0.8519F, 47.0F, 17.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 398).addBox(22.9498F, -15.2604F, 0.8519F, 6.0F, 3.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 786).addBox(26.9498F, -26.4266F, 0.8519F, 2.0F, 11.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(2, 324).addBox(-22.4282F, -5.0259F, 0.4637F, 44.0F, 23.0F, 81.0F, new CubeDeformation(0.0F))
		.texOffs(744, 866).addBox(26.272F, -27.7604F, 84.9608F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(2, 432).addBox(-23.9282F, -26.4974F, 86.9901F, 47.0F, 16.0F, 72.0F, new CubeDeformation(0.0F))
		.texOffs(460, 2).addBox(-5.4282F, -11.2618F, 80.1184F, 10.0F, 29.0F, 66.0F, new CubeDeformation(0.0F))
		.texOffs(616, 678).addBox(21.0718F, -45.4266F, 100.9901F, 2.0F, 19.0F, 56.0F, new CubeDeformation(0.0F))
		.texOffs(616, 856).addBox(-23.9282F, -45.4266F, 156.9901F, 47.0F, 19.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(616, 599).addBox(-23.9282F, -45.4266F, 100.9901F, 2.0F, 19.0F, 56.0F, new CubeDeformation(0.0F))
		.texOffs(616, 952).addBox(-18.0194F, -52.2719F, 110.7137F, 1.0F, 25.0F, 42.0F, new CubeDeformation(0.0F))
		.texOffs(616, 881).addBox(16.163F, -52.2719F, 110.7137F, 1.0F, 25.0F, 42.0F, new CubeDeformation(0.0F))
		.texOffs(592, 958).addBox(-1.9282F, -32.8401F, 89.9325F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(822, 266).addBox(-1.4282F, -40.6521F, 90.4325F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(790, 593).addBox(-2.7282F, -33.7716F, 73.8017F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(202, 756).addBox(-2.9282F, -67.8638F, 52.7137F, 5.0F, 52.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(592, 734).addBox(-2.4282F, -108.5308F, 53.2137F, 4.0F, 41.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(256, 216).addBox(-1.9282F, -187.9438F, 53.7137F, 3.0F, 80.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(790, 533).addBox(-2.7282F, -145.7716F, 52.8017F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(616, 840).addBox(-25.4282F, -148.2719F, 51.7137F, 50.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(790, 553).addBox(-2.7282F, -160.7716F, 52.8017F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(744, 887).addBox(-32.1285F, -27.7604F, 84.9608F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(272, 212).addBox(-29.8063F, -15.2604F, 0.8519F, 6.0F, 3.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 887).addBox(-29.8063F, -26.4266F, 0.8519F, 2.0F, 11.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 988).addBox(-22.4282F, -11.2268F, 80.3647F, 44.0F, 18.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.5718F, 4.2719F, -15.7137F));

		PartDefinition cube_r1 = back.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(244, 711).addBox(-1.0F, -86.3052F, 10.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(230, 708).addBox(-1.0F, 1.8052F, 10.5F, 2.0F, 81.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -54.1701F, -6.8055F, 0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r2 = back.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(244, 618).addBox(-1.0F, -48.3052F, 38.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(190, 953).addBox(-1.0F, 39.8052F, 38.5F, 2.0F, 58.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -75.3537F, -20.992F, 0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r3 = back.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(244, 525).addBox(-1.0F, -48.3052F, -39.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -75.3537F, 46.4194F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r4 = back.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(244, 432).addBox(-1.0F, -86.3052F, -11.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(230, 794).addBox(-1.0F, 1.8052F, -11.5F, 2.0F, 80.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -54.1701F, 32.2329F, -0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r5 = back.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(272, 2).addBox(-28.7595F, -6.7202F, -70.6487F, 6.0F, 15.0F, 86.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3973F, -17.1141F, 71.5006F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r6 = back.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(744, 792).addBox(-26.8736F, -7.6652F, -1.7398F, 5.0F, 22.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.3973F, -19.1141F, 86.2006F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r7 = back.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(744, 593).addBox(-50.7188F, -5.9158F, -71.8528F, 2.0F, 11.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(44.6167F, -20.5108F, 134.1679F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r8 = back.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(834, 25).addBox(-29.409F, 1.8537F, -70.6486F, 6.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(24.4682F, -17.1141F, 141.2104F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r9 = back.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(592, 830).addBox(-1.5F, -9.5F, -1.5F, 3.0F, 36.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-23.1282F, -36.0266F, 101.4901F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r10 = back.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(706, 881).addBox(-1.0F, 2.6948F, 10.5F, 2.0F, 79.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -54.9919F, 76.8541F, 0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r11 = back.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(190, 860).addBox(-1.0F, -86.3052F, 10.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -54.1701F, 77.1945F, 0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r12 = back.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(190, 767).addBox(-1.0F, -48.3052F, 38.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(706, 965).addBox(-1.0F, 39.8052F, 38.5F, 2.0F, 56.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7263F, -75.3537F, 63.008F, 0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r13 = back.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(616, 408).addBox(-1.0F, -1.0F, -54.0F, 20.0F, 2.0F, 42.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.113F, -59.2719F, 164.7137F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r14 = back.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(616, 360).addBox(-19.0F, -1.0F, -54.0F, 20.0F, 2.0F, 42.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9694F, -59.2719F, 164.7137F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r15 = back.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(744, 513).addBox(-1.1742F, -32.4203F, 31.6F, 10.0F, 33.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.2541F, 1.3137F, 106.514F, -0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r16 = back.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(592, 873).addBox(-1.5F, -9.5F, -1.5F, 3.0F, 36.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(22.2718F, -36.0266F, 101.4901F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r17 = back.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(744, 623).addBox(48.7188F, -5.9158F, -71.8528F, 2.0F, 11.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-45.4732F, -20.5108F, 134.1679F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r18 = back.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(834, 2).addBox(23.409F, 1.8537F, -70.6486F, 6.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-25.3247F, -17.1141F, 141.2104F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r19 = back.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(616, 757).addBox(-22.1242F, -6.7203F, -0.5F, 44.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3041F, 3.3137F, 79.514F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r20 = back.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(744, 760).addBox(21.8736F, -7.6652F, -1.7398F, 5.0F, 22.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5408F, -19.1141F, 86.2006F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r21 = back.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(744, 696).addBox(29.2103F, 1.8537F, -70.6486F, 0.0F, 14.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-25.3247F, -13.7817F, 141.2104F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r22 = back.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(2, 872).addBox(22.7595F, -6.7202F, -70.6487F, 6.0F, 15.0F, 86.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4592F, -17.1141F, 71.5006F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r23 = back.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(2, 977).addBox(-50.4935F, -6.2887F, 14.213F, 47.0F, 11.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(26.5652F, -3.5108F, 48.7047F, 0.3927F, 0.0F, 0.0F));

		PartDefinition paddle11 = back.addOrReplaceChild("paddle11", CubeListBuilder.create().texOffs(790, 743).addBox(-55.2716F, -2.0F, -13.5665F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 222).addBox(-84.2716F, -2.0F, -18.0665F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 563).addBox(-52.4394F, -1.0F, 9.0258F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 178).addBox(-84.2394F, -2.0F, 3.5258F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(790, 717).addBox(-55.2394F, -2.0F, 8.0258F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(616, 581).addBox(-52.4716F, -1.0F, -12.5665F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-24.9282F, -19.2719F, 43.0137F, 0.0F, 0.0F, -0.7854F));

		PartDefinition paddle3 = back.addOrReplaceChild("paddle3", CubeListBuilder.create().texOffs(790, 639).addBox(52.2716F, -2.0F, -11.5665F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 46).addBox(55.2716F, -2.0F, -16.0665F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 500).addBox(-4.5606F, -1.0F, 9.0258F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 24).addBox(55.2394F, -2.0F, 3.5258F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(790, 626).addBox(52.2394F, -2.0F, 8.0258F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(616, 509).addBox(-4.5284F, -1.0F, -10.5665F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(24.0718F, -19.2719F, 42.0137F, 0.0F, 0.0F, 0.7854F));

		PartDefinition steerwheel = back.addOrReplaceChild("steerwheel", CubeListBuilder.create().texOffs(160, 1009).addBox(-5.0F, -5.0F, -0.5F, 10.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(452, 630).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 16.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(744, 653).addBox(-8.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(822, 280).addBox(-1.0F, -6.2288F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(822, 287).addBox(-1.0F, 5.2288F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(190, 1016).addBox(-6.2288F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(244, 990).addBox(5.2288F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.4282F, -38.4749F, 92.9949F));

		PartDefinition cube_r24 = steerwheel.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(822, 315).addBox(-1.0F, 6.2704F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(822, 294).addBox(-1.0F, -7.2704F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(452, 607).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r25 = steerwheel.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(822, 308).addBox(-1.0F, 6.2704F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(822, 301).addBox(-1.0F, -7.2704F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(452, 584).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition middlemast = back.addOrReplaceChild("middlemast", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.4282F, -129.7385F, 54.8565F, 0.0F, 0.0F, 0.7854F));

		// Keep the wooden yard from the Blockbench export here. Sail cloth is rendered
		// separately by GalleonSailModel so Small Ships can still change sail colour/state.
		PartDefinition cube_r27 = middlemast.addOrReplaceChild("cube_r27", CubeListBuilder.create()
				.texOffs(460, 210).addBox(-146.7395F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(460, 202).addBox(-73.2465F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(460, 194).addBox(0.2465F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.0711F, 61.7595F, -12.3666F, 0.3927F, 0.0F, 0.0F));

		PartDefinition thirdflag = back.addOrReplaceChild("thirdflag", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition p_cannon = body.addOrReplaceChild("p_cannon", CubeListBuilder.create(), PartPose.offset(-5.1525F, -37.1482F, -109.7739F));

		PartDefinition p_mortar = body.addOrReplaceChild("p_mortar", CubeListBuilder.create(), PartPose.offset(-3.0F, -4.0F, -17.0F));

		PartDefinition front = body.addOrReplaceChild("front", CubeListBuilder.create().texOffs(592, 782).addBox(-7.0F, -104.2588F, -31.5F, 4.0F, 41.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(202, 816).addBox(-7.5F, -63.5918F, -32.0F, 5.0F, 52.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(256, 302).addBox(-6.5F, -183.6719F, -31.0F, 3.0F, 80.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(790, 513).addBox(-7.3F, -141.4997F, -32.2119F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(616, 848).addBox(-30.0F, -144.0F, -33.0F, 50.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(790, 573).addBox(-7.3F, -156.4997F, -32.2119F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(2, 216).addBox(-27.0F, -0.754F, -79.75F, 44.0F, 23.0F, 81.0F, new CubeDeformation(0.0F))
		.texOffs(2, 109).addBox(-28.5F, -11.2254F, -85.1382F, 47.0F, 17.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 305).addBox(-34.378F, -10.9885F, -85.1382F, 6.0F, 3.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(272, 584).addBox(-34.378F, -22.1547F, -85.1382F, 2.0F, 11.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(744, 824).addBox(-36.7002F, -23.4885F, -88.2471F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(616, 152).addBox(-12.414F, -22.1062F, -200.1029F, 2.0F, 11.0F, 60.0F, new CubeDeformation(0.0F))
		.texOffs(616, 227).addBox(0.414F, -22.1062F, -200.1029F, 2.0F, 11.0F, 60.0F, new CubeDeformation(0.0F))
		.texOffs(744, 679).addBox(-12.0F, -22.1062F, -201.8784F, 14.0F, 11.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(460, 101).addBox(-12.0F, -11.0092F, -201.9906F, 14.0F, 3.0F, 62.0F, new CubeDeformation(0.0F))
		.texOffs(272, 685).addBox(22.378F, -22.1547F, -85.1382F, 2.0F, 11.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(744, 845).addBox(21.7002F, -23.4885F, -88.2471F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(272, 491).addBox(18.378F, -10.9885F, -85.1382F, 6.0F, 3.0F, 86.0F, new CubeDeformation(0.0F))
		.texOffs(2, 696).addBox(-28.5F, -10.8254F, -136.0833F, 47.0F, 16.0F, 51.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -16.0F));

		PartDefinition cube_r29 = front.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(744, 728).addBox(21.8736F, -7.6652F, -4.2602F, 5.0F, 22.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.031F, -14.8422F, -84.4869F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r30 = front.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(744, 561).addBox(-46.1051F, -7.1143F, 32.4742F, 10.0F, 18.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4325F, -5.045F, -196.3926F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r31 = front.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(616, 77).addBox(48.7188F, -5.9643F, -17.3977F, 2.0F, 11.0F, 60.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-37.9663F, -16.1419F, -105.5257F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r32 = front.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(616, 2).addBox(-50.7188F, -5.9643F, -17.3977F, 2.0F, 11.0F, 60.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(27.9663F, -16.1419F, -105.5257F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r33 = front.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(272, 107).addBox(-28.7595F, -6.7202F, -15.2675F, 6.0F, 15.0F, 86.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.969F, -12.8422F, -69.7869F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r34 = front.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(2, 767).addBox(22.7595F, -6.7202F, -15.2675F, 6.0F, 15.0F, 86.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.031F, -12.8422F, -69.7869F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r35 = front.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(616, 302).addBox(-30.8376F, -23.2834F, -29.9316F, 31.0F, 23.0F, 31.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.05F, 22.4795F, -80.1406F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r36 = front.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(160, 977).addBox(-26.8736F, -7.6652F, -4.2602F, 5.0F, 22.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.969F, -14.8422F, -84.4869F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r37 = front.addOrReplaceChild("cube_r37", CubeListBuilder.create().texOffs(744, 266).addBox(-10.5742F, 6.9758F, 2.0696F, 22.0F, 14.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.4258F, -16.1929F, -104.1509F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r38 = front.addOrReplaceChild("cube_r38", CubeListBuilder.create().texOffs(616, 789).addBox(-11.1242F, 4.3258F, -12.9304F, 23.0F, 17.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.3758F, -3.6782F, -86.8747F, -0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r39 = front.addOrReplaceChild("cube_r39", CubeListBuilder.create().texOffs(244, 897).addBox(-1.0F, -86.3052F, -11.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(230, 879).addBox(-1.0F, 1.8052F, -11.5F, 2.0F, 80.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2981F, -49.8982F, -52.4808F, -0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r40 = front.addOrReplaceChild("cube_r40", CubeListBuilder.create().texOffs(230, 616).addBox(-1.0F, 39.8052F, -39.5F, 2.0F, 87.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(244, 804).addBox(-1.0F, -48.3052F, -39.5F, 2.0F, 88.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2981F, -71.0818F, -38.2943F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r41 = front.addOrReplaceChild("cube_r41", CubeListBuilder.create().texOffs(230, 524).addBox(-1.0F, 39.8052F, -39.5F, 2.0F, 87.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2981F, -71.0818F, 46.7057F, -0.7854F, 0.0F, 0.0F));

		PartDefinition secondflag = front.addOrReplaceChild("secondflag", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition frontmast = front.addOrReplaceChild("frontmast", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -143.4666F, -30.8571F, 0.0F, 0.0F, 0.7854F));

		// Wooden yard only; the sail surfaces live in GalleonSailModel.
		PartDefinition cube_r43 = frontmast.addOrReplaceChild("cube_r43", CubeListBuilder.create()
				.texOffs(460, 186).addBox(-146.7395F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(460, 178).addBox(-73.2465F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(460, 170).addBox(0.2465F, -53.4297F, 31.9009F, 73.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(48.7904F, 64.5498F, -11.3666F, 0.3927F, 0.0F, 0.0F));

		PartDefinition paddle = front.addOrReplaceChild("paddle", CubeListBuilder.create().texOffs(790, 613).addBox(52.5F, -2.0F, -13.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(616, 518).addBox(-4.3F, -1.0F, 8.0F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 68).addBox(55.5F, -2.0F, 2.5F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(790, 652).addBox(52.5F, -2.0F, 7.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 2).addBox(55.5F, -2.0F, -17.5F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 491).addBox(-4.3F, -1.0F, -12.0F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(19.5F, -15.0F, 1.5F, 0.0F, 0.0F, 0.7854F));

		PartDefinition paddle6 = front.addOrReplaceChild("paddle6", CubeListBuilder.create().texOffs(790, 678).addBox(52.2394F, -2.0F, -14.0258F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(790, 665).addBox(52.2716F, -2.0F, 6.5665F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 90).addBox(55.2716F, -2.0F, 2.0665F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 527).addBox(-4.5284F, -1.0F, 7.5665F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 112).addBox(55.2394F, -2.0F, -18.5258F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 536).addBox(-4.5606F, -1.0F, -13.0258F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(19.5F, -15.0F, -38.3F, 0.0F, 0.0F, 0.7854F));

		PartDefinition paddle7 = front.addOrReplaceChild("paddle7", CubeListBuilder.create().texOffs(790, 691).addBox(-54.0F, -2.0F, -12.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(790, 704).addBox(-54.0F, -2.0F, 8.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 156).addBox(-83.0F, -2.0F, 3.5F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 554).addBox(-51.2F, -1.0F, 9.0F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 134).addBox(-83.0F, -2.0F, -16.5F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 545).addBox(-51.2F, -1.0F, -11.0F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-31.0F, -15.0F, 0.5F, 0.0F, 0.0F, -0.7854F));

		PartDefinition paddle10 = front.addOrReplaceChild("paddle10", CubeListBuilder.create().texOffs(790, 730).addBox(-55.2394F, -2.0F, -12.0258F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(790, 756).addBox(-55.2716F, -2.0F, 8.5665F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(744, 244).addBox(-84.2716F, -2.0F, 4.0665F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 590).addBox(-52.4716F, -1.0F, 9.5665F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(744, 200).addBox(-84.2394F, -2.0F, -16.5258F, 29.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(616, 572).addBox(-52.4394F, -1.0F, -11.0258F, 57.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-29.5F, -15.0F, -40.3F, 0.0F, 0.0F, -0.7854F));

		PartDefinition head = front.addOrReplaceChild("head", CubeListBuilder.create().texOffs(460, 950).addBox(6.4284F, 11.5572F, -18.2374F, 6.0F, 3.0F, 57.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-25.0541F, -22.5226F, -126.2922F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r45 = head.addOrReplaceChild("cube_r45", CubeListBuilder.create().texOffs(460, 810).addBox(-28.9245F, -6.6587F, -19.3508F, 7.0F, 15.0F, 57.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(35.4651F, 9.6804F, 1.1133F, 0.0F, 0.0F, -0.3927F));

		PartDefinition head2 = front.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(460, 886).addBox(-12.4284F, 11.5572F, -18.2374F, 6.0F, 3.0F, 57.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.0541F, -22.5226F, -126.2922F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r46 = head2.addOrReplaceChild("cube_r46", CubeListBuilder.create().texOffs(460, 734).addBox(21.9245F, -6.6587F, -19.3508F, 7.0F, 15.0F, 57.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-35.4651F, 9.6804F, 1.1133F, 0.0F, 0.0F, 0.3927F));

		// The supplied galleon texture is a 2x high-resolution version of the
		// Blockbench 1024x1024 UV atlas. Model UVs therefore remain 1024x1024.
		addBoardingGeometry(partdefinition);
		return LayerDefinition.create(meshdefinition, 1024, 1024);
	}

    private static void addBoardingGeometry(PartDefinition root) {
        PartDefinition boarding = root.addOrReplaceChild("boarding", CubeListBuilder.create(), PartPose.ZERO);
        int index = 0;
        for (AABB box : GalleonDeck.ADDITIONS) addWorldBox(boarding, "step_" + index++, box);
        for (AABB box : GalleonDeck.RAILS) {
            // Thin upper rail and posts; collision retains the full railing height.
            addWorldBox(boarding, "rail_" + index++, new AABB(box.minX, box.maxY - 0.12D, box.minZ,
                    box.maxX, box.maxY, box.maxZ));
            addWorldBox(boarding, "post_" + index++, new AABB(box.minX, box.minY, box.minZ,
                    box.minX + 0.10D, box.maxY, box.maxZ));
        }
        for (double longitudinal : GalleonDeck.LADDER_POSITIONS) {
            for (int side : new int[]{-1, 1}) {
                double lateral = side * GalleonDeck.LADDER_SIDE;
                for (double offset : new double[]{-0.5D, 0.5D}) {
                    addWorldBox(boarding, "ladder_rail_" + index++, new AABB(longitudinal + offset - 0.06D,
                            -0.80D, lateral - 0.06D, longitudinal + offset + 0.06D,
                            GalleonDeck.MAIN + 0.7D, lateral + 0.06D));
                }
                for (double height = -0.65D; height < GalleonDeck.MAIN + 0.1D; height += 0.35D) {
                    addWorldBox(boarding, "rung_" + index++, new AABB(longitudinal - 0.5D, height,
                            lateral - 0.09D, longitudinal + 0.5D, height + 0.09D, lateral + 0.09D));
                }
            }
        }
    }

    private static void addWorldBox(PartDefinition root, String name, AABB box) {
        double units = 16.0D / 1.3D;
        // Root-space mesh: lateral = X, vertical = -Y, longitudinal = -Z.
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(8, 8)
                .addBox((float) (box.minZ * units), (float) (-box.maxY * units), (float) (-box.maxX * units),
                        (float) (box.getZsize() * units), (float) (box.getYsize() * units),
                        (float) (box.getXsize() * units), new CubeDeformation(0)), PartPose.ZERO);
    }


	@Override
	public void setupAnim(GalleonEntity galleon, float partialTicks, float limbSwingAmount,
						  float ageInTicks, float netHeadYaw, float headPitch) {
		float rudderAngle = galleon.getRudderAngle(partialTicks);
		// The supplied model has a steering wheel but no separate rudder bone.
		this.wheel.zRot = -rudderAngle * 1.8F;
	}

	@Override
	public @NotNull ModelPart root() {
		return this.root;
	}
}
