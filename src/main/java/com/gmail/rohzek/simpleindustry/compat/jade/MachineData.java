package com.gmail.rohzek.simpleindustry.compat.jade;

import com.gmail.rohzek.simpleindustry.blockentities.BatteryEntity;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/** The server half. Jade requires this to be a separate class from 1.21.6 on. */
public enum MachineData implements IServerDataProvider<BlockAccessor>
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
}
