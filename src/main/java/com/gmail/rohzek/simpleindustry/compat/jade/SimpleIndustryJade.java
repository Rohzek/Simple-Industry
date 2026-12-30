package com.gmail.rohzek.simpleindustry.compat.jade;

import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade already shows items and stored FE; this adds progress, upgrade level and battery bank totals. */
@WailaPlugin
public class SimpleIndustryJade implements IWailaPlugin
{
	@Override
	public void register(IWailaCommonRegistration registration) 
	{
		registration.registerBlockDataProvider(MachineInfo.INSTANCE, MachineBlockEntity.class);
	}
	
	@Override
	public void registerClient(IWailaClientRegistration registration) 
	{
		registration.registerBlockComponent(MachineInfo.INSTANCE, MachineBlock.class);
	}
}
