package com.gmail.rohzek.simpleindustry.blockentities;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A machine that spends FE to turn the input slot into the output slot. */
public abstract class ProcessingEntity extends MachineBlockEntity
{
	private static final int ENERGY_PER_TICK = 20;
	private static final int TICKS = 100;
	
	private int time;
	
	protected ProcessingEntity(BlockEntityType<?> type, MachineType machine, BlockPos pos, BlockState state) 
	{
		super(type, machine, 10_000, pos, state);
	}
	
	/** What one of this input becomes, or an empty stack if this machine cannot use it. */
	protected abstract ItemStack result(ItemStack input);
	
	@Override
	public void serverTick() 
	{
		ItemStack input = items.get(0);
		ItemStack result = input.isEmpty() ? ItemStack.EMPTY : result(input);
		ItemStack output = items.get(1);
		
		boolean fits = !result.isEmpty() && (output.isEmpty() ? result.getCount() <= result.getMaxStackSize()
				: ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize());
		
		if (!fits) 
		{
			time = 0;
			setLit(false);
			return;
		}
		
		if (energy.amount() < ENERGY_PER_TICK) 
		{
			setLit(false);
			return;
		}
		
		energy.setAmount(energy.amount() - ENERGY_PER_TICK);
		setLit(true);
		
		if (++time >= TICKS) 
		{
			time = 0;
			if (output.isEmpty()) items.set(1, result.copy());
			else output.grow(result.getCount());
			input.shrink(1);
		}
		setChanged();
	}
	
	@Override public int progress() { return time; }
	@Override public int progressMax() { return TICKS; }
	@Override protected int processTime() { return time; }
	@Override protected void loadProcessTime(int time) { this.time = time; }
}
