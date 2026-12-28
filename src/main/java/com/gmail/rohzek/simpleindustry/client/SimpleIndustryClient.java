package com.gmail.rohzek.simpleindustry.client;

import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.gmail.rohzek.simpleindustry.menu.SIMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = Reference.MODID, dist = Dist.CLIENT)
public class SimpleIndustryClient 
{
	public SimpleIndustryClient(IEventBus modEventBus) 
	{
		modEventBus.addListener(this::registerScreens);
	}
	
	private void registerScreens(RegisterMenuScreensEvent event) 
	{
		event.register(SIMenus.COAL_GENERATOR.get(), MachineScreen::new);
		event.register(SIMenus.BATTERY.get(), MachineScreen::new);
		event.register(SIMenus.PULVERIZER.get(), MachineScreen::new);
		event.register(SIMenus.ELECTRIC_SMELTER.get(), MachineScreen::new);
	}
}
