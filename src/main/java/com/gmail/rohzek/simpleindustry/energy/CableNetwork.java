package com.gmail.rohzek.simpleindustry.energy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blockentities.BatteryEntity;
import com.gmail.rohzek.simpleindustry.blocks.CableBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
//? if >=1.21.9 {
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
*///?} else {
import net.neoforged.neoforge.energy.IEnergyStorage;
//?}

/**
 * Wires store nothing. FE put into any wire is passed straight on to the machines attached to
 * the same run of wire, split evenly between those that will take it.
 */
public class CableNetwork 
{
	/** FE that can enter the wires in one transfer. */
	private static final int TRANSFER_LIMIT = 512;
	private static final int MAX_CABLES = 1024;
	
	/** Stops another mod's pipe from feeding the same wires in a loop. */
	private static boolean distributing;
	
	private record Target(BlockPos pos, Direction side) {}
	
	private static List<Target> targets(Level level, BlockPos start, @Nullable BlockPos source) 
	{
		List<Target> targets = new ArrayList<>();
		Set<BlockPos> own = new HashSet<>();
		if (source != null && level.getBlockEntity(source) instanceof BatteryEntity battery) 
		{
			battery.bank().forEach(member -> own.add(member.getBlockPos()));
		}
		Set<BlockPos> visited = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		visited.add(start);
		queue.add(start);
		
		while (!queue.isEmpty() && visited.size() <= MAX_CABLES) 
		{
			BlockPos cable = queue.poll();
			for (Direction direction : Direction.values()) 
			{
				BlockPos next = cable.relative(direction);
				if (!level.isLoaded(next)) continue;
				if (level.getBlockState(next).getBlock() instanceof CableBlock) 
				{
					if (visited.add(next)) queue.add(next);
				}
				else if (!next.equals(source) && !own.contains(next) && Power.hasEnergy(level, next, direction.getOpposite())) 
				{
					targets.add(new Target(next, direction.getOpposite()));
				}
			}
		}
		return targets;
	}
	
	//? if >=1.21.9 {
	/*public static EnergyHandler entry(Level level, BlockPos pos, @Nullable Direction side) 
	{
		BlockPos source = side == null ? null : pos.relative(side);
		return new EnergyHandler() 
		{
			@Override public long getAmountAsLong() { return 0; }
			@Override public long getCapacityAsLong() { return TRANSFER_LIMIT; }
			@Override public int extract(int amount, TransactionContext tx) { return 0; }
			
			@Override
			public int insert(int amount, TransactionContext tx) 
			{
				if (distributing || level.isClientSide()) return 0;
				distributing = true;
				try 
				{
					List<Target> targets = targets(level, pos, source);
					int remaining = Math.min(amount, TRANSFER_LIMIT);
					int moved = 0;
					for (int i = 0; i < targets.size() && remaining > 0; i++) 
					{
						Target target = targets.get(i);
						var handler = level.getCapability(Capabilities.Energy.BLOCK, target.pos(), target.side());
						if (handler == null) continue;
						int share = (remaining + targets.size() - i - 1) / (targets.size() - i);
						int accepted = handler.insert(share, tx);
						remaining -= accepted;
						moved += accepted;
					}
					return moved;
				}
				finally 
				{
					distributing = false;
				}
			}
		};
	}
	*///?} else {
	public static IEnergyStorage entry(Level level, BlockPos pos, @Nullable Direction side) 
	{
		BlockPos source = side == null ? null : pos.relative(side);
		return new IEnergyStorage() 
		{
			@Override public int getEnergyStored() { return 0; }
			@Override public int getMaxEnergyStored() { return TRANSFER_LIMIT; }
			@Override public int extractEnergy(int amount, boolean simulate) { return 0; }
			@Override public boolean canExtract() { return false; }
			@Override public boolean canReceive() { return true; }
			
			@Override
			public int receiveEnergy(int amount, boolean simulate) 
			{
				if (distributing || level.isClientSide()) return 0;
				distributing = true;
				try 
				{
					List<Target> targets = targets(level, pos, source);
					int remaining = Math.min(amount, TRANSFER_LIMIT);
					int moved = 0;
					for (int i = 0; i < targets.size() && remaining > 0; i++) 
					{
						Target target = targets.get(i);
						var handler = level.getCapability(Capabilities.EnergyStorage.BLOCK, target.pos(), target.side());
						if (handler == null) continue;
						int share = (remaining + targets.size() - i - 1) / (targets.size() - i);
						int accepted = handler.receiveEnergy(share, simulate);
						remaining -= accepted;
						moved += accepted;
					}
					return moved;
				}
				finally 
				{
					distributing = false;
				}
			}
		};
	}
	//?}
}
