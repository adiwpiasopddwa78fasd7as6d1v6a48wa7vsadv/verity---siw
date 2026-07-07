package com.verity.mod.client;

import com.verity.mod.VerityMod;
import com.verity.mod.entity.VerityEntity;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.util.Identifier;

public class VerityEntityRenderer extends LivingEntityRenderer<VerityEntity, VerityRenderState, VerityEntityModel> {

	private static final Identifier TEXTURE_FRIENDLY =
			Identifier.of(VerityMod.MOD_ID, "textures/entity/verity_friendly.png");
	private static final Identifier TEXTURE_UNSETTLED =
			Identifier.of(VerityMod.MOD_ID, "textures/entity/verity_unsettled.png");
	private static final Identifier TEXTURE_HOSTILE =
			Identifier.of(VerityMod.MOD_ID, "textures/entity/verity_hostile.png");

	public VerityEntityRenderer(EntityRendererFactory.Context context) {
		super(context, new VerityEntityModel(context.getPart(VerityEntityModel.LAYER)), 0.4F);
	}

	@Override
	public VerityRenderState createRenderState() {
		return new VerityRenderState();
	}

	@Override
	public void updateRenderState(VerityEntity entity, VerityRenderState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		state.stage = entity.getStage().ordinal();
	}

	@Override
	public Identifier getTexture(VerityRenderState state) {
		return switch (state.stage) {
			case 2 -> TEXTURE_HOSTILE;
			case 1 -> TEXTURE_UNSETTLED;
			default -> TEXTURE_FRIENDLY;
		};
	}
}
