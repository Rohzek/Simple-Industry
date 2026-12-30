package com.gmail.rohzek.simpleindustry;

import org.slf4j.Logger;

import com.gmail.rohzek.simpleindustry.blockentities.SIBlockEntities;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.energy.SICapabilities;
import com.gmail.rohzek.simpleindustry.items.SIComponents;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;
import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.gmail.rohzek.simpleindustry.loot.UpgradeLoot;
import com.gmail.rohzek.simpleindustry.menu.SIMenus;
import com.gmail.rohzek.simpleindustry.recipes.SIRecipes;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Reference.MODID)
public class SimpleIndustry 
{
	public final static Logger LOGGER = LogUtils.getLogger();
	
	public SimpleIndustry(IEventBus modEventBus, ModContainer modContainer)
	{
		SIComponents.register();
		SIItems.register();
		SIBlocks.register();
		SIBlockEntities.register();
		SIMenus.register();
		SIRecipes.register();
		DeferredRegistration.add(UpgradeLoot.CONDITIONS);
		DeferredRegistration.register(modEventBus);
		
		modEventBus.addListener(SICapabilities::register);
		NeoForge.EVENT_BUS.addListener(UpgradeLoot::addToChests);

		// Register configuration file
		//? if >=26.3 {
		/*modContainer.registerConfig(ModConfig.Type.LOCAL, ConfigurationManager.spec, Reference.MODID + "-common.toml");
		*///?} else {
		modContainer.registerConfig(ModConfig.Type.COMMON, ConfigurationManager.spec);
		//?}
		
		// Development only: the tests are not included in the released jar
		String test = System.getProperty("simpleindustry.selftest", "false");
		if (!test.equals("false")) 
		{
			try 
			{
				String name = test.equals("client") ? "ClientTest" : "SelfTest";
				Class.forName("com.gmail.rohzek.simpleindustry.selftest." + name).getMethod("register").invoke(null);
			}
			catch (ReflectiveOperationException e) 
			{
				throw new IllegalStateException(e);
			}
		}
	}
}
