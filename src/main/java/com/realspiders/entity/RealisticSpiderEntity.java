package com.realspiders.entity;

import com.realspiders.SpiderSpecies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/**
 * Extends the vanilla spider so we keep wall climbing, web immunity, poison immunity, etc.
 * Behaviour differs per species:
 *  - Wolf spider:    active hunter. Attacks players in the dark and hunts rabbits and chickens. Big pounce.
 *  - Tarantula:      slow and defensive. Ignores you unless provoked. Venomous bite,
 *                    flicks irritating hairs at whoever hits it.
 *  - Jumping spider: tiny and curious. Watches players, hunts silverfish and endermites, huge leaps.
 */
public class RealisticSpiderEntity extends SpiderEntity {
	private final SpiderSpecies species;

	public RealisticSpiderEntity(EntityType<? extends SpiderEntity> type, World world, SpiderSpecies species) {
		super(type, world);
		this.species = species;
	}

	public SpiderSpecies getSpecies() {
		return species;
	}

	public static DefaultAttributeContainer.Builder createAttributes(SpiderSpecies species) {
		return SpiderEntity.createSpiderAttributes()
			.add(EntityAttributes.MAX_HEALTH, species.maxHealth)
			.add(EntityAttributes.ATTACK_DAMAGE, species.attackDamage)
			.add(EntityAttributes.MOVEMENT_SPEED, species.speed);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		if (species.pounce > 0.0f) {
			this.goalSelector.add(3, new PounceAtTargetGoal(this, species.pounce));
		}
		this.goalSelector.add(4, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8, 0.001f));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, species == SpiderSpecies.JUMPING_SPIDER ? 10.0f : 6.0f));
		this.goalSelector.add(7, new LookAroundGoal(this));

		this.targetSelector.add(1, new RevengeGoal(this));
		switch (species) {
			case WOLF_SPIDER -> {
				this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false,
					(target, world) -> this.isDarkAround()));
				this.targetSelector.add(3, new ActiveTargetGoal<>(this, RabbitEntity.class, true));
				this.targetSelector.add(3, new ActiveTargetGoal<>(this, ChickenEntity.class, true));
			}
			case JUMPING_SPIDER -> {
				this.targetSelector.add(3, new ActiveTargetGoal<>(this, SilverfishEntity.class, true));
				this.targetSelector.add(3, new ActiveTargetGoal<>(this, EndermiteEntity.class, true));
			}
			case TARANTULA -> {
				// Purely defensive: only the RevengeGoal above.
			}
		}
	}

	private boolean isDarkAround() {
		return this.getWorld().getLightLevel(this.getBlockPos()) < 9;
	}

	@Override
	public boolean tryAttack(ServerWorld world, Entity target) {
		if (!super.tryAttack(world, target)) {
			return false;
		}
		if (species.venomSeconds > 0 && target instanceof LivingEntity living) {
			int seconds = world.getDifficulty() == Difficulty.HARD ? species.venomSeconds * 2 : species.venomSeconds;
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, seconds * 20, 0), this);
		}
		return true;
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		boolean hurt = super.damage(world, source, amount);
		// Real tarantulas kick urticating hairs off their abdomen at attackers.
		if (hurt && species == SpiderSpecies.TARANTULA
			&& source.getAttacker() instanceof LivingEntity attacker
			&& attacker.squaredDistanceTo(this) < 9.0
			&& this.random.nextFloat() < 0.5f) {
			attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0), this);
			world.spawnParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.4, this.getZ(),
				20, 0.4, 0.2, 0.4, 0.02);
		}
		return hurt;
	}

	/** Spawn rule for the daylight-active species: solid ground and some light. */
	public static boolean canSpawnOnSurface(EntityType<? extends MobEntity> type, ServerWorldAccess world,
											SpawnReason reason, BlockPos pos, Random random) {
		return MobEntity.canMobSpawn(type, world, reason, pos, random) && world.getBaseLightLevel(pos, 0) > 8;
	}
}
