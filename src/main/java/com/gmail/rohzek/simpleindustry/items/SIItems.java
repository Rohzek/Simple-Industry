package com.gmail.rohzek.simpleindustry.items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;
import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.lib.CommonTags;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public class SIItems 
{
	// Dusts
	public static final DeferredItem<Item> IRON_DUST = DeferredRegistration.ITEMS.registerSimpleItem("iron_dust");
	public static final DeferredItem<Item> GOLD_DUST = DeferredRegistration.ITEMS.registerSimpleItem("gold_dust");
	public static final DeferredItem<Item> COPPER_DUST = DeferredRegistration.ITEMS.registerSimpleItem("copper_dust");
	
	/** Common modded metals. Their dusts are only shown when a mod provides that metal. */
	public static final List<String> EXTRA_METALS = List.of("tin", "lead", "silver", "nickel", "zinc", "aluminum", "uranium", "osmium");
	private static final Map<String, DeferredItem<Item>> EXTRA_DUSTS = new LinkedHashMap<>();
	
	static 
	{
		EXTRA_METALS.forEach(metal -> EXTRA_DUSTS.put(metal, DeferredRegistration.ITEMS.registerSimpleItem(metal + "_dust")));
	}
	
	public static Item dust(String metal) 
	{
		return EXTRA_DUSTS.get(metal).get();
	}
	
	/** False for an extra dust whose metal no installed mod has. */
	public static boolean isUseful(Item item) 
	{
		return EXTRA_DUSTS.entrySet().stream().noneMatch(entry -> entry.getValue().get() == item 
				&& !CommonTags.exists("ingots/" + entry.getKey()));
	}
	
	// Tools and upgrades
	public static final DeferredItem<WrenchItem> WRENCH = DeferredRegistration.ITEMS.registerItem("wrench", WrenchItem::new);
	public static final DeferredItem<Item> BATTERY_CELL = DeferredRegistration.ITEMS.registerSimpleItem("battery_cell");
	public static final DeferredItem<Item> EFFICIENCY_UPGRADE = DeferredRegistration.ITEMS.registerSimpleItem("efficiency_upgrade");
	
	private static final Map<MachineType, List<DeferredItem<TierItem>>> TIERS = new EnumMap<>(MachineType.class);
	
	static 
	{
		upgrades(SIBlocks.GENERATOR, MachineType.GENERATOR, "generator");
		upgrades(SIBlocks.BATTERY, MachineType.BATTERY, "battery");
		upgrades(SIBlocks.PULVERIZER, MachineType.PULVERIZER, "pulverizer");
		upgrades(SIBlocks.ELECTRIC_SMELTER, MachineType.ELECTRIC_SMELTER, "electric_smelter");
	}
	
	/** Tier 0 is the plain block item; upgraded ones are named _mk2, _mk3 and so on. */
	private static void upgrades(DeferredBlock<MachineBlock> block, MachineType type, String name) 
	{
		List<DeferredItem<TierItem>> items = new ArrayList<>();
		for (int tier = 1; tier <= type.maxTier; tier++) 
		{
			int level = tier;
			items.add(DeferredRegistration.ITEMS.registerItem(name + "_mk" + (tier + 1), properties -> new TierItem(block.get(), level, properties)));
		}
		TIERS.put(type, items);
	}
	
	public static Item tierItem(MachineBlock block, int tier) 
	{
		return tier == 0 ? block.asItem() : TIERS.get(block.type).get(tier - 1).get();
	}
    
    public static void register() {}
}
