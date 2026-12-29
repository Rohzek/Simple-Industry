package com.gmail.rohzek.simpleindustry.blockentities;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

/**
 * Stores FE. It charges through its back and sends power out of its front. Batteries that touch
 * on the other four sides and face the same way form a bank that shares what it holds.
 */
public class BatteryEntity extends MachineBlockEntity
{
	private static final int OUTPUT = 256;
	private static final int BASE_CAPACITY = 400_000;
	private static final int CAPACITY_PER_TIER = 200_000;
	private static final int MAX_BANK = 64;
	
	public BatteryEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.BATTERY.get(), MachineType.BATTERY, BASE_CAPACITY, pos, state);
	}
	
	@Override
	protected void onTierChanged() 
	{
		energy.setCapacity(BASE_CAPACITY + CAPACITY_PER_TIER * tier());
	}
	
	private Direction front() 
	{
		return getBlockState().getValue(BlockStateProperties.FACING);
	}
	
	/** This battery and every one linked to it. */
	public List<BatteryEntity> bank() 
	{
		Direction front = front();
		List<BatteryEntity> bank = new ArrayList<>();
		Set<BlockPos> visited = new HashSet<>();
		ArrayDeque<BatteryEntity> queue = new ArrayDeque<>();
		visited.add(worldPosition);
		queue.add(this);
		
		while (!queue.isEmpty() && bank.size() < MAX_BANK) 
		{
			BatteryEntity battery = queue.poll();
			bank.add(battery);
			for (Direction side : Direction.values()) 
			{
				BlockPos next = battery.worldPosition.relative(side);
				if (side.getAxis() == front.getAxis() || !visited.add(next) || !level.isLoaded(next)) continue;
				if (level.getBlockEntity(next) instanceof BatteryEntity other && other.front() == front) queue.add(other);
			}
		}
		return bank;
	}
	
	/** Spreads the bank's FE so that every member is equally full. */
	private void balance(List<BatteryEntity> bank) 
	{
		long stored = bank.stream().mapToLong(battery -> battery.energy.amount()).sum();
		long capacity = bank.stream().mapToLong(battery -> battery.energy.capacity()).sum();
		long left = stored;
		for (BatteryEntity battery : bank) 
		{
			int share = (int) (stored * battery.energy.capacity() / capacity);
			battery.energy.setAmount(share);
			left -= share;
		}
		// Hand out what rounding left over
		for (BatteryEntity battery : bank) 
		{
			if (left <= 0) break;
			int extra = (int) Math.min(left, battery.energy.capacity() - battery.energy.amount());
			battery.energy.setAmount(battery.energy.amount() + extra);
			left -= extra;
		}
	}
	
	@Override
	public void serverTick() 
	{
		List<BatteryEntity> bank = bank();
		// One member of the bank does the balancing
		boolean first = bank.stream().map(battery -> battery.worldPosition).min(Comparator.naturalOrder()).get().equals(worldPosition);
		if (bank.size() > 1 && first) balance(bank);
		
		Direction front = front();
		int taken = Power.offer(level, worldPosition.relative(front), front.getOpposite(), Math.min(energy.amount(), OUTPUT));
		if (taken > 0) energy.setAmount(energy.amount() - taken);
	}
	
	@Override protected int shownEnergy() { return bank().stream().mapToInt(battery -> battery.energy.amount()).sum(); }
	@Override protected int shownCapacity() { return bank().stream().mapToInt(battery -> battery.energy.capacity()).sum(); }
	
	@Override
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		if (side == null) return energy.view(false, false);
		if (side == front()) return energy.view(false, true);
		// The four linking sides take no wires
		return side == front().getOpposite() ? energy.view(true, false) : null;
	}
}
