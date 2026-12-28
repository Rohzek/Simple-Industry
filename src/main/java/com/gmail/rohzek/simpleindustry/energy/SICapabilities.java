package com.gmail.rohzek.simpleindustry.energy;

import com.gmail.rohzek.simpleindustry.blockentities.SIBlockEntities;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
//? if >=1.21.9 {
/*import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
*///?} else {
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
//?}

public class SICapabilities 
{
	public static void register(RegisterCapabilitiesEvent event) 
	{
		SIBlockEntities.all().forEach(type -> {
			//? if >=1.21.9 {
			/*event.registerBlockEntity(Capabilities.Energy.BLOCK, type, (machine, side) -> machine.energyFor(side));
			event.registerBlockEntity(Capabilities.Item.BLOCK, type, (machine, side) -> new WorldlyContainerWrapper(machine, side));
			*///?} else {
			event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (machine, side) -> machine.energyFor(side));
			event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (machine, side) -> new SidedInvWrapper(machine, side));
			//?}
		});
		
		//? if >=1.21.9 {
		/*event.registerBlock(Capabilities.Energy.BLOCK, (level, pos, state, blockEntity, side) -> CableNetwork.entry(level, pos, side), SIBlocks.CABLE.get());
		*///?} else {
		event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> CableNetwork.entry(level, pos, side), SIBlocks.CABLE.get());
		//?}
	}
}
