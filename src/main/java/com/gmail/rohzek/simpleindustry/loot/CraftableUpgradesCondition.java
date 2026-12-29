package com.gmail.rohzek.simpleindustry.loot;

import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;
import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.conditions.ICondition;

/** Loads the efficiency upgrade's recipe unless the config says it is found as loot only. */
public record CraftableUpgradesCondition() implements ICondition 
{
	public static final MapCodec<CraftableUpgradesCondition> CODEC = MapCodec.unit(new CraftableUpgradesCondition());
	
	@Override
	public boolean test(IContext context) 
	{
		return ConfigurationManager.GENERAL.upgradeSource.get() != ConfigurationManager.UpgradeSource.LOOT;
	}
	
	@Override
	public MapCodec<? extends ICondition> codec() 
	{
		return CODEC;
	}
}
