package com.gmail.rohzek.simpleindustry.blockentities;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The electric pulverizer. */
public class PulverizerEntity extends ProcessingEntity
{
	public PulverizerEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.PULVERIZER.get(), MachineType.PULVERIZER, pos, state);
	}
	
	@Override
	protected ItemStack result(ItemStack input) 
	{
		return Crushing.result(input, true);
	}
}
