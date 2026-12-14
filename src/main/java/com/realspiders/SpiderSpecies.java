package com.realspiders;

import net.minecraft.entity.SpawnGroup;

/**
 * Every species shares one anatomically accurate model (see RealisticSpiderModel);
 * they differ by size proportions, texture, stats and behaviour.
 */
public enum SpiderSpecies {
	//            id                 group              scaleXZ scaleY width height hp    dmg  speed pounce venom  weight min max
	WOLF_SPIDER  ("wolf_spider",     SpawnGroup.MONSTER, 0.85f, 0.85f, 1.00f, 0.60f, 14.0, 3.0, 0.33, 0.50f, 0,    30,   1,  2),
	TARANTULA    ("tarantula",       SpawnGroup.CREATURE,1.10f, 0.95f, 1.20f, 0.70f, 22.0, 5.0, 0.20, 0.00f, 4,    8,    1,  2),
	JUMPING_SPIDER("jumping_spider", SpawnGroup.CREATURE,0.42f, 0.42f, 0.50f, 0.30f, 6.0,  1.5, 0.30, 0.55f, 0,    14,   1,  3);

	public final String id;
	public final SpawnGroup group;
	public final float scaleXZ;
	public final float scaleY;
	public final float width;
	public final float height;
	public final double maxHealth;
	public final double attackDamage;
	public final double speed;
	/** Vertical leap strength of the pounce attack (0 = no pounce). */
	public final float pounce;
	/** Seconds of poison applied by the bite (0 = harmless bite). */
	public final int venomSeconds;
	public final int spawnWeight;
	public final int minGroup;
	public final int maxGroup;

	SpiderSpecies(String id, SpawnGroup group, float scaleXZ, float scaleY, float width, float height,
				  double maxHealth, double attackDamage, double speed, float pounce, int venomSeconds,
				  int spawnWeight, int minGroup, int maxGroup) {
		this.id = id;
		this.group = group;
		this.scaleXZ = scaleXZ;
		this.scaleY = scaleY;
		this.width = width;
		this.height = height;
		this.maxHealth = maxHealth;
		this.attackDamage = attackDamage;
		this.speed = speed;
		this.pounce = pounce;
		this.venomSeconds = venomSeconds;
		this.spawnWeight = spawnWeight;
		this.minGroup = minGroup;
		this.maxGroup = maxGroup;
	}
}
