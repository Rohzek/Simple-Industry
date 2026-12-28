package com.gmail.rohzek.simpleindustry.blockentities;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.energy.Power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if <1.21.9
import net.neoforged.neoforge.energy.IEnergyStorage;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;*/

/** Stores FE. It charges through five sides and sends power out of its front. */
public class BatteryEntity extends MachineBlockEntity
{
	private static final int OUTPUT = 256;
	
	public BatteryEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.BATTERY.get(), MachineType.BATTERY, 400_000, pos, state);
	}
	
	@Override
	public void serverTick() 
	{
		Direction front = getBlockState().getValue(BlockStateProperties.FACING);
		int taken = Power.offer(level, worldPosition.relative(front), front.getOpposite(), Math.min(energy.amount(), OUTPUT));
		if (taken > 0) energy.setAmount(energy.amount() - taken);
	}
	
	@Override
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		boolean output = side == getBlockState().getValue(BlockStateProperties.FACING);
		return energy.view(!output, output);
	}
}
