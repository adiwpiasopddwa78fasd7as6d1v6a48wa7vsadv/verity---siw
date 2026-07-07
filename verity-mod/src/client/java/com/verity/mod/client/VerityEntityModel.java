package com.verity.mod.client;

import com.verity.mod.VerityMod;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

/**
 * A tiny floating cube/orb model - deliberately simple so it can be
 * swapped out for a nicer Blockbench-authored model later without
 * touching any of the gameplay code.
 */
public class VerityEntityModel extends EntityModel<VerityRenderState> {

	public static final EntityModelLayer LAYER =
			new EntityModelLayer(Identifier.of(VerityMod.MOD_ID, "verity"), "main");

	private final ModelPart root;
	private final ModelPart body;

	public VerityEntityModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		root.addChild("body",
				ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8),
				ModelTransform.pivot(0.0F, 24.0F, 0.0F));

		return TexturedModelData.of(modelData, 64, 32);
	}

	@Override
	public void setAngles(VerityRenderState state) {
		// Gentle floating bob + slow spin so it reads as "alive" even
		// though it's just a cube. Gets twitchier the further corrupted it is.
		float wobbleSpeed = state.stage == 2 ? 4.0F : (state.stage == 1 ? 2.0F : 1.0F);
		float bob = (float) Math.sin(state.age * 0.1 * wobbleSpeed) * 0.05F;
		this.body.pivotY = 24.0F + bob * 8.0F;
		this.body.yaw = (state.age * 0.02F * wobbleSpeed) % ((float) Math.PI * 2);
	}

	@Override
	public ModelPart getPart() {
		return this.root;
	}
}
