package com.gmail.rohzek.simpleindustry.blocks;

import com.gmail.rohzek.simpleindustry.blocks.blocktypes.generators.CoalGenerator;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;

public class SIBlocks 
{
	public static final DeferredBlock<Block> COAL_GENERATOR = DeferredRegistration.registerBlock("COAL_GENERATOR", () -> new CoalGenerator());

	public static void register() {}
}
