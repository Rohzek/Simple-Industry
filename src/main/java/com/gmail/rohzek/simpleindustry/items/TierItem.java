package com.gmail.rohzek.simpleindustry.items;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** An upgraded machine. It places the same block as the basic one, which remembers the tier. */
public class TierItem extends BlockItem
{
	public final int tier;
	
	public TierItem(Block block, int tier, Properties properties) 
	{
		super(block, properties);
		this.tier = tier;
	}
	
	//? if <1.21.2 {
	@Override
	public String getDescriptionId() 
	{
		return getOrCreateDescriptionId();
	}
	//?}
}
