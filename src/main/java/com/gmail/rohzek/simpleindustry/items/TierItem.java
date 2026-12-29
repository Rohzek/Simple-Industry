package com.gmail.rohzek.simpleindustry.items;

import java.util.Map;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
	
	// The block's own item stays the basic one; without this the last tier registered would replace it
	@Override
	public void registerBlocks(Map<Block, Item> blockToItem, Item item) {}
	
	//? if <1.21.2 {
	@Override
	public String getDescriptionId() 
	{
		return getOrCreateDescriptionId();
	}
	//?}
}
