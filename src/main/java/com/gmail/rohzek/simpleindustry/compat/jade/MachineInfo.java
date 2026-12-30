package com.gmail.rohzek.simpleindustry.compat.jade;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** The client half: what Jade writes under a machine's name. */
public enum MachineInfo implements IBlockComponentProvider
{
	INSTANCE;
	
	@Override
	public ResourceLocation getUid() 
	{
		return DeferredRegistration.id("machine");
	}
	
	private static int number(CompoundTag data, String key) 
	{
		//? if >=1.21.5 {
		/*return data.getIntOr(key, 0);
		*///?} else {
		return data.getInt(key);
		//?}
	}
	
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) 
	{
		CompoundTag data = accessor.getServerData();
		if (number(data, "tier") > 0) tooltip.add(Component.translatable("jade.simpleindustry.tier", number(data, "tier") + 1));
		if (data.contains("percent")) 
		{
			// A generator counts down its fuel; everything else counts up its work
			String key = accessor.getBlock() == com.gmail.rohzek.simpleindustry.blocks.SIBlocks.GENERATOR.get() ? "fuel" : "progress";
			tooltip.add(Component.translatable("jade.simpleindustry." + key, number(data, "percent")));
		}
		if (number(data, "bank") > 1) 
		{
			tooltip.add(Component.translatable("jade.simpleindustry.bank", number(data, "bank"), number(data, "stored"), number(data, "capacity")));
		}
	}
}
