package net.heuterra;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.heuterra.entity.Hedgehog;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
	public static EntityType<Hedgehog> HEDGEHOG;
	public static Item HEDGEHOG_SPAWN_EGG;

	private ModEntities() {}

	public static void register() {
		Identifier id = Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, "hedgehog");
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		HEDGEHOG = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
			EntityType.Builder.of(Hedgehog::new, MobCategory.CREATURE)
				.sized(0.5F, 0.4F)
				.eyeHeight(0.25F)
				.clientTrackingRange(8)
				.noLootTable()
				.build(key));

		FabricDefaultAttributeRegistry.register(HEDGEHOG, Hedgehog.createAttributes());

		SpawnPlacements.register(HEDGEHOG, SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);

		// spawns alone (group size 1) in all forest biomes
		BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), MobCategory.CREATURE, HEDGEHOG, 6, 1, 1);

		ResourceKey<Item> eggKey = ResourceKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, "hedgehog_spawn_egg"));
		HEDGEHOG_SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, eggKey,
			new SpawnEggItem(new Item.Properties().setId(eggKey).spawns(HEDGEHOG)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
			.register(output -> output.accept(HEDGEHOG_SPAWN_EGG));
	}
}
