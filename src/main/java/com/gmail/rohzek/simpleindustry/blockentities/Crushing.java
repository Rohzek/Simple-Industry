package com.gmail.rohzek.simpleindustry.blockentities;

import java.util.List;
import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.CommonTags;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What the two pulverizers make. Inputs are matched by the common "c" tags, so other mods' ores work. */
public class Crushing 
{
	private record Entry(TagKey<Item> input, Supplier<? extends Item> output, Supplier<Integer> count) {}
	
	private static final ConfigurationManager.General CONFIG = ConfigurationManager.GENERAL;
	
	private static final List<Entry> METALS = List.of(
			entry("ores/iron", SIItems.IRON_DUST, CONFIG.dustPerOre),
			entry("raw_materials/iron", SIItems.IRON_DUST, CONFIG.dustPerRaw),
			entry("ores/gold", SIItems.GOLD_DUST, CONFIG.dustPerOre),
			entry("raw_materials/gold", SIItems.GOLD_DUST, CONFIG.dustPerRaw),
			entry("ores/copper", SIItems.COPPER_DUST, CONFIG.dustPerOre),
			entry("raw_materials/copper", SIItems.COPPER_DUST, CONFIG.dustPerRaw));
	
	private static final List<Entry> GEMS = List.of(
			entry("ores/diamond", () -> Items.DIAMOND, CONFIG.diamondPerOre),
			entry("ores/emerald", () -> Items.EMERALD, CONFIG.emeraldPerOre),
			entry("ores/lapis", () -> Items.LAPIS_LAZULI, CONFIG.lapisPerOre),
			entry("ores/redstone", () -> Items.REDSTONE, CONFIG.redstonePerOre));
	
	private static Entry entry(String tag, Supplier<? extends Item> output, Supplier<Integer> count) 
	{
		return new Entry(CommonTags.of(tag), output, count);
	}
	
	/** Gems and other non-metals only work in the electric pulverizer. */
	public static ItemStack result(ItemStack input, boolean gems) 
	{
		for (Entry entry : METALS) 
		{
			if (input.is(entry.input())) return new ItemStack(entry.output().get(), entry.count().get());
		}
		if (gems) 
		{
			for (Entry entry : GEMS) 
			{
				if (input.is(entry.input())) return new ItemStack(entry.output().get(), entry.count().get());
			}
		}
		
		// Common modded metals, when their ingot is around
		for (String metal : SIItems.EXTRA_METALS) 
		{
			if (!CommonTags.exists("ingots/" + metal)) continue;
			if (input.is(CommonTags.of("ores/" + metal))) return new ItemStack(SIItems.dust(metal), CONFIG.dustPerOre.get());
			if (input.is(CommonTags.of("raw_materials/" + metal))) return new ItemStack(SIItems.dust(metal), CONFIG.dustPerRaw.get());
		}
		
		return otherOre(input, gems);
	}
	
	/**
	 * Any other ore block gives more of whatever its mod already provides: its raw metal, or its gem.
	 * Only ore blocks, as turning one raw metal into two would duplicate it forever.
	 */
	private static ItemStack otherOre(ItemStack input, boolean gems) 
	{
		String mod = BuiltInRegistries.ITEM.getKey(input.getItem()).getNamespace();
		List<String> materials = input.getItem().builtInRegistryHolder().tags()
				.map(tag -> tag.location())
				.filter(id -> id.getNamespace().equals("c") && id.getPath().startsWith("ores/"))
				.map(id -> id.getPath().substring("ores/".length()))
				.sorted().toList();
		
		for (String material : materials) 
		{
			Item found = CommonTags.first(CommonTags.of("raw_materials/" + material), mod);
			if (found == null && gems) found = CommonTags.first(CommonTags.of("gems/" + material), mod);
			// An output that is itself an ore could be fed straight back in
			if (found != null && !new ItemStack(found).is(CommonTags.of("ores/" + material))) 
			{
				return new ItemStack(found, CONFIG.otherPerOre.get());
			}
		}
		return ItemStack.EMPTY;
	}
}
