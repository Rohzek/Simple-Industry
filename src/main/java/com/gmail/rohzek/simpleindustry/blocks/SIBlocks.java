package com.gmail.rohzek.simpleindustry.blocks;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.neoforged.neoforge.registries.DeferredBlock;

public class SIBlocks 
{
	public static final DeferredBlock<MachineBlock> GENERATOR = machine("generator", MachineType.GENERATOR);
	public static final DeferredBlock<MachineBlock> BATTERY = machine("battery", MachineType.BATTERY);
	public static final DeferredBlock<MachineBlock> PULVERIZER = machine("pulverizer", MachineType.PULVERIZER);
	public static final DeferredBlock<MachineBlock> ELECTRIC_SMELTER = machine("electric_smelter", MachineType.ELECTRIC_SMELTER);
	public static final DeferredBlock<MachineBlock> FUEL_PULVERIZER = machine("fuel_pulverizer", MachineType.FUEL_PULVERIZER);
	public static final DeferredBlock<CableBlock> CABLE = DeferredRegistration.registerBlock("cable", CableBlock::new);
	
	private static DeferredBlock<MachineBlock> machine(String name, MachineType type) 
	{
		return DeferredRegistration.registerBlock(name, properties -> type == MachineType.BATTERY
				? new MachineBlock.Directional(properties, type)
				: new MachineBlock.Horizontal(properties, type));
	}

	public static void register() {}
}
