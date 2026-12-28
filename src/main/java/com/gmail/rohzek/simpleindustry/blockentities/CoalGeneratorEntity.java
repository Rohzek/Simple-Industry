package com.gmail.rohzek.simpleindustry.blockentities;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.energy.Power;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21.9
import net.neoforged.neoforge.energy.IEnergyStorage;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;*/

/** Burns anything a furnace would burn, for as long as a furnace would. */
public class CoalGeneratorEntity extends MachineBlockEntity
{
	private static final int OUTPUT_PER_SIDE = 256;
	
	private int burnTime, burnDuration;
	
	public CoalGeneratorEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.COAL_GENERATOR.get(), MachineType.COAL_GENERATOR, 20_000, pos, state);
	}
	
	private int fuelTime(ItemStack stack) 
	{
		if (stack.isEmpty()) return 0;
		//? if >=1.21.2 {
		/*return stack.getBurnTime(RecipeType.SMELTING, level.fuelValues());
		*///?} else {
		return stack.getBurnTime(RecipeType.SMELTING);
		//?}
	}
	
	@Override
	public void serverTick() 
	{
		int rate = ConfigurationManager.GENERAL.generatorOutput.get();
		boolean room = energy.amount() < energy.capacity();
		
		if (burnTime <= 0 && room) 
		{
			ItemStack fuel = items.get(0);
			int time = fuelTime(fuel);
			if (time > 0) 
			{
				burnTime = burnDuration = time;
				boolean lava = fuel.is(Items.LAVA_BUCKET);
				fuel.shrink(1);
				if (lava) items.set(0, new ItemStack(Items.BUCKET));
				setChanged();
			}
		}
		
		if (burnTime > 0) 
		{
			burnTime--;
			energy.setAmount(energy.amount() + rate);
		}
		setLit(burnTime > 0);
		
		for (Direction direction : Direction.values()) 
		{
			int offered = Math.min(energy.amount(), OUTPUT_PER_SIDE);
			int taken = Power.offer(level, worldPosition.relative(direction), direction.getOpposite(), offered);
			if (taken > 0) energy.setAmount(energy.amount() - taken);
		}
	}
	
	@Override
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		return energy.view(false, true);
	}
	
	@Override public int progress() { return burnTime * 1000 / Math.max(1, burnDuration); }
	@Override public int progressMax() { return 1000; }
	@Override protected int processTime() { return burnTime; }
	@Override protected void loadProcessTime(int time) { burnTime = burnDuration = time; }
	
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) 
	{
		return level != null && fuelTime(stack) > 0;
	}
	
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) 
	{
		return stack.is(Items.BUCKET);
	}
}
