package com.gmail.rohzek.simpleindustry.blocks;

public enum MachineType 
{
	GENERATOR(1, 3), BATTERY(0, 3), PULVERIZER(2, 1), ELECTRIC_SMELTER(2, 1), FUEL_PULVERIZER(3, 0);
	
	public final int slots;
	/** How many times the machine can be upgraded at a smithing table. */
	public final int maxTier;
	
	MachineType(int slots, int maxTier) 
	{
		this.slots = slots;
		this.maxTier = maxTier;
	}
}
