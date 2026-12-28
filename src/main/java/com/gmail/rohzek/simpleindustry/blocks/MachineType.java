package com.gmail.rohzek.simpleindustry.blocks;

public enum MachineType 
{
	COAL_GENERATOR(1), BATTERY(0), PULVERIZER(2), ELECTRIC_SMELTER(2);
	
	public final int slots;
	
	MachineType(int slots) 
	{
		this.slots = slots;
	}
}
