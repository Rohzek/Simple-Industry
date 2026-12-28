package com.gmail.rohzek.simpleindustry.items;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public class SIItems 
{
	// Dusts
	public static final DeferredItem<Item> IRON_DUST = DeferredRegistration.ITEMS.registerSimpleItem("iron_dust");
	public static final DeferredItem<Item> GOLD_DUST = DeferredRegistration.ITEMS.registerSimpleItem("gold_dust");
	public static final DeferredItem<Item> COPPER_DUST = DeferredRegistration.ITEMS.registerSimpleItem("copper_dust");
    
    public static void register() {}
}
