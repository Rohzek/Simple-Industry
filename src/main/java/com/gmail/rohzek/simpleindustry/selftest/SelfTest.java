package com.gmail.rohzek.simpleindustry.selftest;

import java.util.ArrayList;
import java.util.List;

import com.gmail.rohzek.simpleindustry.SimpleIndustry;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blocks.CableBlock;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.items.SIItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Development only. Builds two small setups in the world and checks them after 30 seconds:
 * generator - wire - pulverizer, smelter and battery; and a charged battery - wire - pulverizer.
 */
public class SelfTest 
{
	private static final BlockPos GENERATOR = new BlockPos(2, 100, 2);
	private static final BlockPos PULVERIZER = GENERATOR.east(3);
	private static final BlockPos SMELTER = GENERATOR.east(2).south();
	private static final BlockPos CHARGER = GENERATOR.east(1).south();
	private static final BlockPos SUPPLY = GENERATOR.south(5);
	private static final BlockPos SUPPLIED = SUPPLY.east(2);
	
	private static int ticks = -1;
	
	public static void register() 
	{
		NeoForge.EVENT_BUS.addListener(SelfTest::started);
		NeoForge.EVENT_BUS.addListener(SelfTest::tick);
	}
	
	private static void started(ServerStartedEvent event) 
	{
		ServerLevel level = event.getServer().overworld();
		level.setChunkForced(0, 0, true);
		
		place(level, GENERATOR, SIBlocks.COAL_GENERATOR.get().defaultBlockState());
		place(level, PULVERIZER, SIBlocks.PULVERIZER.get().defaultBlockState());
		place(level, SMELTER, SIBlocks.ELECTRIC_SMELTER.get().defaultBlockState());
		// The battery's front faces away from the wire, so here it only charges
		place(level, CHARGER, SIBlocks.BATTERY.get().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.SOUTH));
		cable(level, GENERATOR.east());
		cable(level, GENERATOR.east(2));
		
		place(level, SUPPLY, SIBlocks.BATTERY.get().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST));
		place(level, SUPPLIED, SIBlocks.PULVERIZER.get().defaultBlockState());
		cable(level, SUPPLY.east());
		
		machine(level, GENERATOR).setItem(0, new ItemStack(Items.COAL, 4));
		machine(level, PULVERIZER).setItem(0, new ItemStack(Items.RAW_IRON, 2));
		machine(level, SMELTER).setItem(0, new ItemStack(SIItems.IRON_DUST.get(), 2));
		machine(level, SUPPLY).energy.setAmount(100_000);
		machine(level, SUPPLIED).setItem(0, new ItemStack(Items.GOLD_ORE, 1));
		ticks = 0;
	}
	
	private static void place(ServerLevel level, BlockPos pos, BlockState state) 
	{
		level.setBlock(pos, state, 3);
	}
	
	private static void cable(ServerLevel level, BlockPos pos) 
	{
		place(level, pos, ((CableBlock) SIBlocks.CABLE.get()).connected(level, pos));
	}
	
	private static MachineBlockEntity machine(ServerLevel level, BlockPos pos) 
	{
		return (MachineBlockEntity) level.getBlockEntity(pos);
	}
	
	private static void tick(ServerTickEvent.Post event) 
	{
		if (ticks < 0 || ++ticks < 600) return;
		ticks = -1;
		
		ServerLevel level = event.getServer().overworld();
		List<String> failures = new ArrayList<>();
		
		expect(failures, "pulverizer output", machine(level, PULVERIZER).getItem(1), new ItemStack(SIItems.IRON_DUST.get(), 4));
		expect(failures, "smelter output", machine(level, SMELTER).getItem(1), new ItemStack(Items.IRON_INGOT, 2));
		expect(failures, "battery-powered pulverizer output", machine(level, SUPPLIED).getItem(1), new ItemStack(SIItems.GOLD_DUST.get(), 2));
		
		if (machine(level, CHARGER).energy.amount() <= 0) failures.add("the battery did not charge");
		int left = machine(level, SUPPLY).energy.amount();
		// 2000 FE for the one gold ore, plus the pulverizer's 10000 FE buffer refilled
		if (left != 100_000 - 12_000) failures.add("the supply battery holds " + left + " FE instead of 88000");
		
		BlockState wire = level.getBlockState(GENERATOR.east());
		if (!wire.getValue(BlockStateProperties.WEST) || !wire.getValue(BlockStateProperties.EAST) 
				|| !wire.getValue(BlockStateProperties.SOUTH) || wire.getValue(BlockStateProperties.NORTH)) 
		{
			failures.add("wrong wire connections: " + wire);
		}
		
		if (failures.isEmpty()) SimpleIndustry.LOGGER.info("SELFTEST PASS (charger holds {} FE)", machine(level, CHARGER).energy.amount());
		else SimpleIndustry.LOGGER.error("SELFTEST FAIL: {}", String.join("; ", failures));
	}
	
	private static void expect(List<String> failures, String name, ItemStack actual, ItemStack expected) 
	{
		if (!ItemStack.matches(actual, expected)) failures.add(name + " was " + actual + " instead of " + expected);
	}
}
