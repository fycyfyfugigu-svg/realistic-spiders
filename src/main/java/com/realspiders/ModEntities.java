package com.realspiders;

import com.realspiders.entity.RealisticSpiderEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Predicate;

public final class ModEntities {
	public static final Map<SpiderSpecies, EntityType<RealisticSpiderEntity>> TYPES = new EnumMap<>(SpiderSpecies.class);
	public static final Map<SpiderSpecies, Item> SPAWN_EGGS = new EnumMap<>(SpiderSpecies.class);

	private ModEntities() {
	}

	public static void register() {
		for (SpiderSpecies species : SpiderSpecies.values()) {
			Identifier id = Identifier.of(RealisticSpiders.MOD_ID, species.id);

			// Entity type
			RegistryKey<EntityType<?>> typeKey = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
			EntityType.EntityFactory<RealisticSpiderEntity> factory =
				(type, world) -> new RealisticSpiderEntity(type, world, species);
			EntityType<RealisticSpiderEntity> type = Registry.register(Registries.ENTITY_TYPE, typeKey,
				EntityType.Builder.create(factory, species.group)
					.dimensions(species.width, species.height)
					.eyeHeight(species.height * 0.7f)
					.maxTrackingRange(8)
					.build(typeKey));
			TYPES.put(species, type);

			FabricDefaultAttributeRegistry.register(type, RealisticSpiderEntity.createAttributes(species));

			// Spawn rules
			SpawnRestriction.SpawnPredicate<RealisticSpiderEntity> predicate;
			if (species.group == net.minecraft.entity.SpawnGroup.MONSTER) {
				predicate = HostileEntity::canSpawnInDark;
			} else {
				predicate = RealisticSpiderEntity::canSpawnOnSurface;
			}
			SpawnRestriction.register(type, SpawnLocationTypes.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, predicate);

			BiomeModifications.addSpawn(biomesFor(species), species.group, type,
				species.spawnWeight, species.minGroup, species.maxGroup);

			// Spawn egg
			RegistryKey<Item> eggKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(RealisticSpiders.MOD_ID, species.id + "_spawn_egg"));
			Item egg = Registry.register(Registries.ITEM, eggKey,
				new SpawnEggItem(type, new Item.Settings().registryKey(eggKey)));
			SPAWN_EGGS.put(species, egg);
			ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(egg));
		}
	}

	private static Predicate<BiomeSelectionContext> biomesFor(SpiderSpecies species) {
		return switch (species) {
			case WOLF_SPIDER -> BiomeSelectors.foundInOverworld();
			case TARANTULA -> BiomeSelectors.includeByKey(
				BiomeKeys.DESERT, BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS, BiomeKeys.WOODED_BADLANDS,
				BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WINDSWEPT_SAVANNA,
				BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE);
			case JUMPING_SPIDER -> BiomeSelectors.includeByKey(
				BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.FOREST, BiomeKeys.FLOWER_FOREST,
				BiomeKeys.BIRCH_FOREST, BiomeKeys.MEADOW, BiomeKeys.SWAMP, BiomeKeys.JUNGLE,
				BiomeKeys.SPARSE_JUNGLE, BiomeKeys.SAVANNA);
		};
	}
}
