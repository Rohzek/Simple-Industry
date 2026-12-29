package com.gmail.rohzek.simpleindustry.items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;
import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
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
