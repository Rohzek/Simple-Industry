package com.gmail.rohzek.simpleindustry.client;

import com.gmail.rohzek.simpleindustry.items.SIComponents;
import com.gmail.rohzek.simpleindustry.lib.Reference;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** A line or two of help on this mod's items, plus the FE a picked-up machine is holding. */
public class Tooltips 
{
	public static void add(ItemTooltipEvent event) 
	{
		ItemStack stack = event.getItemStack();
		var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (!id.getNamespace().equals(Reference.MODID)) return;
		
		String help = id.getPath().replaceAll("_mk\\d$", "");
		if (help.equals("pulverizer") || help.equals("fuel_pulverizer") || help.equals("wrench") || help.equals("battery") 
				|| help.equals("generator") || help.equals("efficiency_upgrade") || help.equals("battery_cell")) 
		{
			event.getToolTip().add(Component.translatable("tooltip.simpleindustry." + help).withStyle(ChatFormatting.GRAY));
		}
		
		int energy = stack.getOrDefault(SIComponents.ENERGY.get(), 0);
		if (energy > 0) event.getToolTip().add(Component.translatable("tooltip.simpleindustry.stored", energy).withStyle(ChatFormatting.RED));
	}
}
