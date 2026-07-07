package com.verity.mod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Verity: starts as a small friendly floating companion, then slowly
 * "corrupts" over time until it becomes hostile and hunts the nearest
 * player. Loosely based on the ThatMob "Verity" horror ARG concept.
 */
public class VerityEntity extends PathAwareEntity {

	public enum Stage {
		FRIENDLY,
		UNSETTLED,
		HOSTILE
	}

	private static final TrackedData<Integer> STAGE =
			DataTracker.registerData(VerityEntity.class, TrackedDataHandlerRegistry.INTEGER);

	// Tune these to change how quickly Verity corrupts.
	// Minecraft runs at 20 ticks/second, so 24000 ticks = 1 in-game day.
	private static final int UNSETTLED_AFTER_TICKS = 24000 * 2;   // ~2 days
	private static final int HOSTILE_AFTER_TICKS = 24000 * 5;     // ~5 days

	private int aliveTicks = 0;

	public VerityEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setPersistent();
	}

	public static DefaultAttributeContainer.Builder createVerityAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.MAX_HEALTH, 20.0)
				.add(EntityAttributes.MOVEMENT_SPEED, 0.3)
				.add(EntityAttributes.ATTACK_DAMAGE, 3.0)
				.add(EntityAttributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(STAGE, Stage.FRIENDLY.ordinal());
	}

	@Override
	protected void initGoals() {
		// Always-on goals; the target/attack goals only activate once
		// Verity has actually reached the hostile stage (see canStart overrides below).
		this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false) {
			@Override
			public boolean canStart() {
				return getStage() == Stage.HOSTILE && super.canStart();
			}
		});
		this.goalSelector.add(2, new WanderAroundGoal(this, 0.9));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
		this.goalSelector.add(4, new LookAroundGoal(this));

		this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, 5, true, false, null) {
			@Override
			public boolean canStart() {
				return getStage() == Stage.HOSTILE && super.canStart();
			}
		});
	}

	public Stage getStage() {
		int i = this.dataTracker.get(STAGE);
		Stage[] values = Stage.values();
		return values[Math.max(0, Math.min(i, values.length - 1))];
	}

	private void setStage(Stage stage) {
		this.dataTracker.set(STAGE, stage.ordinal());
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.getWorld().isClient) {
			this.aliveTicks++;

			Stage current = getStage();
			Stage shouldBe;
			if (this.aliveTicks >= HOSTILE_AFTER_TICKS) {
				shouldBe = Stage.HOSTILE;
			} else if (this.aliveTicks >= UNSETTLED_AFTER_TICKS) {
				shouldBe = Stage.UNSETTLED;
			} else {
				shouldBe = Stage.FRIENDLY;
			}

			if (shouldBe != current) {
				setStage(shouldBe);
				onStageChanged(shouldBe);
			}

			// Faster, angrier once hostile.
			if (current == Stage.HOSTILE) {
				this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(0.35);
			}

			// Occasional ambient sound depending on stage, so players get
			// audio cues before Verity actually turns.
			if (this.aliveTicks % 200 == 0 && this.getWorld() instanceof ServerWorld serverWorld) {
				switch (current) {
					case UNSETTLED -> serverWorld.playSound(null, this.getBlockPos(),
							SoundEvents.ENTITY_ALLAY_AMBIENT_WITH_ITEM, SoundCategory.HOSTILE, 0.6F, 0.6F);
					case HOSTILE -> serverWorld.playSound(null, this.getBlockPos(),
							SoundEvents.ENTITY_VEX_AMBIENT, SoundCategory.HOSTILE, 0.8F, 0.5F);
					default -> {
					}
				}
			}
		}
	}

	private void onStageChanged(Stage newStage) {
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			switch (newStage) {
				case UNSETTLED -> serverWorld.playSound(null, this.getBlockPos(),
						SoundEvents.ENTITY_ALLAY_HURT, SoundCategory.HOSTILE, 1.0F, 0.5F);
				case HOSTILE -> serverWorld.playSound(null, this.getBlockPos(),
						SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.HOSTILE, 1.0F, 0.6F);
				default -> {
				}
			}
		}
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	public boolean isPersistent() {
		return true;
	}
}
