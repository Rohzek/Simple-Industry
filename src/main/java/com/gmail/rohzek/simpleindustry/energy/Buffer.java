package com.gmail.rohzek.simpleindustry.energy;

//? if >=1.21.9 {
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
*///?} else {
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
//?}

/** A machine's stored FE. The machine itself uses amount()/set(); other blocks use view(). */
//? if >=1.21.9 {
/*public class Buffer extends SimpleEnergyHandler
{
	private final Runnable changed;
	
	public Buffer(int capacity, Runnable changed) 
	{
		super(capacity, capacity, capacity);
		this.changed = changed;
	}
	
	@Override
	protected void onEnergyChanged(int previous) 
	{
		changed.run();
	}
	
	public int amount() 
	{
		return getAmountAsInt();
	}
	
	public void setAmount(int amount) 
	{
		set(Math.max(0, Math.min(amount, getCapacityAsInt())));
	}
	
	public int capacity() 
	{
		return getCapacityAsInt();
	}
	
	public void setCapacity(int size) 
	{
		capacity = maxInsert = maxExtract = size;
	}
	
	public EnergyHandler view(boolean in, boolean out) 
	{
		Buffer buffer = this;
		return new EnergyHandler() 
		{
			@Override public long getAmountAsLong() { return buffer.getAmountAsLong(); }
			@Override public long getCapacityAsLong() { return buffer.getCapacityAsLong(); }
			@Override public int insert(int amount, TransactionContext tx) { return in ? buffer.insert(amount, tx) : 0; }
			@Override public int extract(int amount, TransactionContext tx) { return out ? buffer.extract(amount, tx) : 0; }
		};
	}
}
*///?} else {
public class Buffer extends EnergyStorage
{
	private final Runnable changed;
	
	public Buffer(int capacity, Runnable changed) 
	{
		super(capacity);
		this.changed = changed;
	}
	
	public int amount() 
	{
		return energy;
	}
	
	public void setAmount(int amount) 
	{
		int clamped = Math.max(0, Math.min(amount, capacity));
		if (clamped != energy) 
		{
			energy = clamped;
			changed.run();
		}
	}
	
	public int capacity() 
	{
		return capacity;
	}
	
	public void setCapacity(int size) 
	{
		capacity = maxReceive = maxExtract = size;
	}
	
	public IEnergyStorage view(boolean in, boolean out) 
	{
		Buffer buffer = this;
		return new IEnergyStorage() 
		{
			@Override public int receiveEnergy(int amount, boolean simulate) 
			{
				if (!in) return 0;
				int accepted = buffer.receiveEnergy(amount, simulate);
				if (!simulate && accepted > 0) buffer.changed.run();
				return accepted;
			}
			@Override public int extractEnergy(int amount, boolean simulate) 
			{
				if (!out) return 0;
				int taken = buffer.extractEnergy(amount, simulate);
				if (!simulate && taken > 0) buffer.changed.run();
				return taken;
			}
			@Override public int getEnergyStored() { return buffer.amount(); }
			@Override public int getMaxEnergyStored() { return buffer.capacity(); }
			@Override public boolean canExtract() { return out; }
			@Override public boolean canReceive() { return in; }
		};
	}
}
//?}
