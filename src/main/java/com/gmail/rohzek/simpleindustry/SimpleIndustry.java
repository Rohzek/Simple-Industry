package com.gmail.rohzek.simpleindustry;

import org.slf4j.Logger;

import com.gmail.rohzek.simpleindustry.blockentities.SIBlockEntities;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.energy.SICapabilities;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;
import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.gmail.rohzek.simpleindustry.menu.SIMenus;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Reference.MODID)
public class SimpleIndustry 
{
	public final static Logger LOGGER = LogUtils.getLogger();
	
	public SimpleIndustry(IEventBus modEventBus, ModContainer modContainer)
	{
		SIItems.register();
		SIBlocks.register();
		SIBlockEntities.register();
		SIMenus.register();
		DeferredRegistration.register(modEventBus);
		
		modEventBus.addListener(SICapabilities::register);

		// Register configuration file
		//? if >=26.3 {
		/*modContainer.registerConfig(ModConfig.Type.LOCAL, ConfigurationManager.spec, Reference.MODID + "-common.toml");
		*///?} else {
		modContainer.registerConfig(ModConfig.Type.COMMON, ConfigurationManager.spec);
		//?}
		
		// Development only: the self test is not included in the released jar
		if (Boolean.getBoolean("simpleindustry.selftest")) 
		{
			try 
			{
				Class.forName("com.gmail.rohzek.simpleindustry.selftest.SelfTest").getMethod("register").invoke(null);
			}
			catch (ReflectiveOperationException e) 
			{
				throw new IllegalStateException(e);
			}
		}
	}
}
