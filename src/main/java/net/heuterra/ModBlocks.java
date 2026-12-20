package net.heuterra;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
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

	private static final List<Item> BUILDING_ITEMS = new ArrayList<>();

	private static final List<Variant> VARIANTS = List.of(
		new Variant("hay_bale", Blocks.HAY_BLOCK),
		new Variant("terracotta", Blocks.TERRACOTTA),
		new Variant("white_terracotta", Blocks.WHITE_TERRACOTTA),
		new Variant("orange_terracotta", Blocks.ORANGE_TERRACOTTA),
		new Variant("magenta_terracotta", Blocks.MAGENTA_TERRACOTTA),
		new Variant("light_blue_terracotta", Blocks.LIGHT_BLUE_TERRACOTTA),
		new Variant("yellow_terracotta", Blocks.YELLOW_TERRACOTTA),
		new Variant("lime_terracotta", Blocks.LIME_TERRACOTTA),
		new Variant("pink_terracotta", Blocks.PINK_TERRACOTTA),
		new Variant("gray_terracotta", Blocks.GRAY_TERRACOTTA),
		new Variant("light_gray_terracotta", Blocks.LIGHT_GRAY_TERRACOTTA),
		new Variant("cyan_terracotta", Blocks.CYAN_TERRACOTTA),
		new Variant("purple_terracotta", Blocks.PURPLE_TERRACOTTA),
		new Variant("blue_terracotta", Blocks.BLUE_TERRACOTTA),
		new Variant("brown_terracotta", Blocks.BROWN_TERRACOTTA),
		new Variant("green_terracotta", Blocks.GREEN_TERRACOTTA),
		new Variant("red_terracotta", Blocks.RED_TERRACOTTA),
		new Variant("black_terracotta", Blocks.BLACK_TERRACOTTA)
	);

	private ModBlocks() {}

	public static void register() {
		for (Variant v : VARIANTS) {
			registerPair(v);
		}
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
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
