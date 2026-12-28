package com.gmail.rohzek.simpleindustry.blocks;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.neoforged.neoforge.registries.DeferredBlock;

public class SIBlocks 
{
	public static final DeferredBlock<MachineBlock> COAL_GENERATOR = machine("coal_generator", MachineType.COAL_GENERATOR);
	public static final DeferredBlock<MachineBlock> BATTERY = machine("battery", MachineType.BATTERY);
	public static final DeferredBlock<MachineBlock> PULVERIZER = machine("pulverizer", MachineType.PULVERIZER);
	public static final DeferredBlock<MachineBlock> ELECTRIC_SMELTER = machine("electric_smelter", MachineType.ELECTRIC_SMELTER);
	public static final DeferredBlock<CableBlock> CABLE = DeferredRegistration.registerBlock("cable", CableBlock::new);
	
	private static DeferredBlock<MachineBlock> machine(String name, MachineType type) 
	{
		return DeferredRegistration.registerBlock(name, properties -> type == MachineType.BATTERY
				? new MachineBlock.Directional(properties, type)
				: new MachineBlock.Horizontal(properties, type));
	}

	public static void register() {}
}
