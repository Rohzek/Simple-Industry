package com.gmail.rohzek.simpleindustry.compat.jade;

import com.gmail.rohzek.simpleindustry.blockentities.BatteryEntity;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum MachineInfo implements IBlockComponentProvider, IServerDataProvider<BlockAccessor>
{
	INSTANCE;
	
	@Override
	public ResourceLocation getUid() 
	{
		return DeferredRegistration.id("machine");
	}
	
	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) 
	{
		if (!(accessor.getBlockEntity() instanceof MachineBlockEntity machine)) return;
		data.putInt("tier", machine.tier());
		if (machine.progressMax() > 0 && machine.progress() > 0) data.putInt("percent", machine.progress() * 100 / machine.progressMax());
		if (machine instanceof BatteryEntity battery) 
		{
			var bank = battery.bank();
			if (bank.size() > 1) 
			{
				data.putInt("bank", bank.size());
				data.putInt("stored", bank.stream().mapToInt(member -> member.energy.amount()).sum());
				data.putInt("capacity", bank.stream().mapToInt(member -> member.energy.capacity()).sum());
			}
		}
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
