package com.verity.mod.entity;

import com.verity.mod.VerityMod;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {

	public static final EntityType<VerityEntity> VERITY = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(VerityMod.MOD_ID, "verity"),
			EntityType.Builder.create(VerityEntity::new, SpawnGroup.CREATURE)
					.dimensions(EntityDimensions.fixed(0.5F, 0.5F))
					.maxTrackingRange(48)
					.build()
	);

	private ModEntities() {
	}

	public static void register() {
		DefaultAttributeRegistry.register(VERITY, VerityEntity.createVerityAttributes());
	}
}
