package com.gmail.rohzek.simpleindustry.lib;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Lookups in the common "c" item tags that mods use to describe their ores and metals. */
public class CommonTags 
{
	public static TagKey<Item> of(String path) 
	{
		return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
	}
	
	/** An item carrying the tag, preferring one from the given mod, or null if there is none. */
	public static Item first(TagKey<Item> tag, String preferredNamespace) 
	{
		Item found = null;
		for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) 
		{
			if (BuiltInRegistries.ITEM.getKey(holder.value()).getNamespace().equals(preferredNamespace)) return holder.value();
			if (found == null) found = holder.value();
		}
		return found;
	}
	
	public static boolean exists(String path) 
	{
		return BuiltInRegistries.ITEM.getTagOrEmpty(of(path)).iterator().hasNext();
	}
}
