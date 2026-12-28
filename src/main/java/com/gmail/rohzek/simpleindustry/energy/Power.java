package com.gmail.rohzek.simpleindustry.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.transaction.Transaction;*/

/** The parts of the FE API that differ between versions. */
public class Power 
{
	public static boolean hasEnergy(Level level, BlockPos pos, Direction side) 
	{
		//? if >=1.21.9 {
		/*return level.getCapability(Capabilities.Energy.BLOCK, pos, side) != null;
		*///?} else {
		return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side) != null;
		//?}
	}
	
	/** Offers FE to the block at pos and returns how much it took. */
	public static int offer(Level level, BlockPos pos, Direction side, int amount) 
	{
		if (amount <= 0) return 0;
		//? if >=1.21.9 {
		/*var handler = level.getCapability(Capabilities.Energy.BLOCK, pos, side);
		if (handler == null) return 0;
		try (Transaction transaction = Transaction.openRoot()) 
		{
			int accepted = handler.insert(amount, transaction);
			transaction.commit();
			return accepted;
		}
		*///?} else {
		var handler = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
		return handler == null ? 0 : handler.receiveEnergy(amount, false);
		//?}
	}
}
