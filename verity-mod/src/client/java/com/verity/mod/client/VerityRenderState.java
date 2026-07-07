package com.verity.mod.client;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;

/**
 * Minecraft 1.21.x renders entities through an immutable "render state"
 * snapshot instead of touching the live entity directly on the render
 * thread. We extend the living entity state with just the one extra
 * field we need: which corruption stage to draw.
 */
public class VerityRenderState extends LivingEntityRenderState {
	public int stage = 0;
}
