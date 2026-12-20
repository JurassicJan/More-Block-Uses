package net.heuterra;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	private record Variant(String name, Block base) {}

	public static Block BANDLESS_HAY_BLOCK;
	public static Block RIBBON_BAND;

	private static final List<Item> BUILDING_ITEMS = new ArrayList<>();

	private static final List<Variant> VARIANTS = List.of(
		new Variant("hay_bale", Blocks.HAY_BLOCK),
		new Variant("terracotta", Blocks.TERRACOTTA),
		new Variant("white_terracotta", vanilla("white_terracotta")),
		new Variant("orange_terracotta", vanilla("orange_terracotta")),
		new Variant("magenta_terracotta", vanilla("magenta_terracotta")),
		new Variant("light_blue_terracotta", vanilla("light_blue_terracotta")),
		new Variant("yellow_terracotta", vanilla("yellow_terracotta")),
		new Variant("lime_terracotta", vanilla("lime_terracotta")),
		new Variant("pink_terracotta", vanilla("pink_terracotta")),
		new Variant("gray_terracotta", vanilla("gray_terracotta")),
		new Variant("light_gray_terracotta", vanilla("light_gray_terracotta")),
		new Variant("cyan_terracotta", vanilla("cyan_terracotta")),
		new Variant("purple_terracotta", vanilla("purple_terracotta")),
		new Variant("blue_terracotta", vanilla("blue_terracotta")),
		new Variant("brown_terracotta", vanilla("brown_terracotta")),
		new Variant("green_terracotta", vanilla("green_terracotta")),
		new Variant("red_terracotta", vanilla("red_terracotta")),
		new Variant("black_terracotta", vanilla("black_terracotta"))
	);

	private static Block vanilla(String name) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name));
	}

	private ModBlocks() {}

	public static void register() {
		BANDLESS_HAY_BLOCK = registerBlock("bandless_hay_block", props -> new Block(props), Blocks.HAY_BLOCK);
		RIBBON_BAND = registerHidden("ribbon_band");
		for (Variant v : VARIANTS) {
			registerPair(v);
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
			for (Item item : BUILDING_ITEMS) {
				entries.accept(item);
			}
		});
	}

	private static void registerPair(Variant v) {
		Block slab = registerBlock(v.name() + "_slab",
			props -> new SlabBlock(props), v.base());
		Block stairs = registerBlock(v.name() + "_stairs",
			props -> new StairBlock(v.base().defaultBlockState(), props), v.base());
	}

	private static Block registerHidden(String name) {
		Identifier id = Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, name);
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
		Block block = new Block(BlockBehaviour.Properties.of().noCollision().noOcclusion().setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	private static Block registerBlock(String name, java.util.function.Function<BlockBehaviour.Properties, Block> factory, Block copyFrom) {
		Identifier id = Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		Block block = factory.apply(BlockBehaviour.Properties.ofFullCopy(copyFrom).setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
		BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		BUILDING_ITEMS.add(item);
		return block;
	}
}
