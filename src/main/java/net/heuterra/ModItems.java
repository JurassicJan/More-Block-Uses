package net.heuterra;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static Item RED_RIBBON;

	private ModItems() {}

	public static void register() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, "red_ribbon"));
		RED_RIBBON = Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> output.accept(RED_RIBBON));
	}
}
