package com.verity.mod.item;

import com.verity.mod.VerityMod;
import com.verity.mod.entity.ModEntities;
import com.verity.mod.entity.VerityEntity;

import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ModItems {

	public static final Item VERITY_BOX = Registry.register(
			Registries.ITEM,
			Identifier.of(VerityMod.MOD_ID, "verity_box"),
			new Item(new Item.Settings().maxCount(1)) {
				@Override
				public ActionResult useOnBlock(ItemUsageContext context) {
					World world = context.getWorld();
					BlockPos placePos = context.getBlockPos().offset(context.getSide());

					if (!world.isClient && world instanceof ServerWorld serverWorld) {
						VerityEntity verity = ModEntities.VERITY.create(serverWorld, SpawnReason.SPAWN_ITEM_USE);
						if (verity != null) {
							verity.refreshPositionAndAngles(
									placePos.getX() + 0.5, placePos.getY(), placePos.getZ() + 0.5,
									0.0F, 0.0F);
							serverWorld.spawnEntity(verity);

							ItemStack stack = context.getStack();
							if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode) {
								stack.decrement(1);
							}
						}
					}
					return ActionResult.SUCCESS;
				}
			}
	);

	private ModItems() {
	}

	public static void register() {
		// Registration happens via the static initializer above; this method
		// exists just so VerityMod can force class-loading in a readable way.
	}
}
