package com.gmail.rohzek.simpleindustry.blockentities;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21.9
import net.neoforged.neoforge.energy.IEnergyStorage;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;*/

/**
 * The first pulverizer: burns furnace fuel, works at furnace speed and only handles metals.
 * Slots are 0 input, 1 output, 2 fuel, and hoppers treat it like a furnace.
 */
public class FuelPulverizerEntity extends MachineBlockEntity
{
	private static final int TICKS = 200;
	
	private int time, burnTime, burnDuration;
	
	public FuelPulverizerEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.FUEL_PULVERIZER.get(), MachineType.FUEL_PULVERIZER, 0, pos, state);
	}
	
	@Override
	public void serverTick() 
	{
		ItemStack input = items.get(0);
		ItemStack result = input.isEmpty() ? ItemStack.EMPTY : Crushing.result(input, false);
		ItemStack output = items.get(1);
		boolean fits = !result.isEmpty() && (output.isEmpty() ? result.getCount() <= result.getMaxStackSize()
				: ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize());
		
		// Fuel is only lit when there is work to do
		if (burnTime <= 0 && fits) 
		{
			int fuel = Fuel.burnTime(this, items.get(2));
			if (fuel > 0) 
			{
				burnTime = burnDuration = fuel;
				Fuel.consume(this, 2);
			}
		}
		
		if (!fits) time = 0;
		
		if (burnTime > 0) 
		{
			burnTime--;
			if (fits && ++time >= TICKS) 
			{
				time = 0;
				if (output.isEmpty()) items.set(1, result.copy());
				else output.grow(result.getCount());
				input.shrink(1);
			}
			setChanged();
		}
		setLit(burnTime > 0);
	}
	
	@Override
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		return null;
	}
	
	@Override public int progress() { return time; }
	@Override public int progressMax() { return TICKS; }
	@Override protected int burnShown() { return burnTime * 1000 / Math.max(1, burnDuration); }
	@Override protected int processTime() { return time; }
	@Override protected void loadProcessTime(int time) { this.time = time; }
	
	@Override protected int savedFuel() { return burnTime; }
	@Override protected void loadFuel(int fuel) { burnTime = burnDuration = fuel; }
	
	@Override
	public int[] getSlotsForFace(Direction side) 
	{
		return switch (side) 
		{
			case UP -> new int[] { 0 };
			case DOWN -> new int[] { 1, 2 };
			default -> new int[] { 2 };
		};
	}
	
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) 
	{
		if (level == null || level.isClientSide()) return false;
		if (slot == 0) return !Crushing.result(stack, false).isEmpty();
		return slot == 2 && Fuel.burnTime(this, stack) > 0;
	}
	
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) 
	{
		return slot == 1 || (slot == 2 && stack.is(Items.BUCKET));
	}
}
