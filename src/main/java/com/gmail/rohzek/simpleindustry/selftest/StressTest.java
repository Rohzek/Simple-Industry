package com.gmail.rohzek.simpleindustry.selftest;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.gmail.rohzek.simpleindustry.SimpleIndustry;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blocks.CableBlock;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.items.WrenchItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Development only. A 900-wire grid with 100 machines, two battery banks, a wire loop, and
 * constant rebuilding. Nothing may be created or lost, including across a save and reload.
 */
public class StressTest 
{
	private static final int Y = 150;
	private static final int DURATION = 1500;
	private static final int BANK_ENERGY = 400_000;
	private static final int LOOP_ENERGY = 100_000;
	
	private static final BlockPos BANK = new BlockPos(40, Y, 40);
	private static final BlockPos CHURN = new BlockPos(40, Y, 70);
	private static final BlockPos LOOP_A = new BlockPos(48, Y, 50);
	private static final BlockPos LOOP_B = new BlockPos(52, Y, 52);
	private static final BlockPos KEPT = new BlockPos(56, Y, 70);
	
	private static final Random RANDOM = new Random(4);
	private static final List<Long> TIMES = new ArrayList<>();
	private static boolean verifying;
	private static int ticks = -1;
	private static long started;
	
	public static void start(ServerLevel level, boolean verify) 
	{
		verifying = verify;
		for (int x = 0; x < 4; x++) for (int z = 2; z < 6; z++) level.setChunkForced(x, z, true);
		NeoForge.EVENT_BUS.addListener(StressTest::before);
		NeoForge.EVENT_BUS.addListener(StressTest::after);
		if (!verify) build(level);
		ticks = 0;
	}
	
	/** The positions on top of the wire grid. Every third one holds a generator. */
	private static List<BlockPos> gridMachines() 
	{
		List<BlockPos> positions = new ArrayList<>();
		for (int x = 0; x < 30; x += 3) for (int z = 32; z < 62; z += 3) positions.add(new BlockPos(x, Y + 1, z));
		return positions;
	}
	
	private static List<BlockPos> wall(BlockPos corner, int size) 
	{
		List<BlockPos> positions = new ArrayList<>();
		for (int x = 0; x < size; x++) for (int y = 0; y < size; y++) positions.add(corner.offset(x, y, 0));
		return positions;
	}
	
	/** A ring from each loop battery's front round to the other's back. */
	private static List<BlockPos> loopWires() 
	{
		List<BlockPos> wires = new ArrayList<>();
		// A faces east into these, which lead to the back of B
		for (int x = 49; x <= 54; x++) wires.add(new BlockPos(x, Y, 50));
		wires.add(new BlockPos(54, Y, 51));
		wires.add(new BlockPos(54, Y, 52));
		wires.add(new BlockPos(53, Y, 52));
		// B faces west into these, which lead to the back of A
		for (int x = 47; x <= 51; x++) wires.add(new BlockPos(x, Y, 52));
		wires.add(new BlockPos(47, Y, 51));
		wires.add(new BlockPos(47, Y, 50));
		return wires;
	}
	
	private static BlockState battery(Direction facing) 
	{
		return SIBlocks.BATTERY.get().defaultBlockState().setValue(BlockStateProperties.FACING, facing);
	}
	
	private static void wire(ServerLevel level, BlockPos pos) 
	{
		level.setBlock(pos, ((CableBlock) SIBlocks.CABLE.get()).connected(level, pos), 3);
	}
	
	private static MachineBlockEntity machine(ServerLevel level, BlockPos pos) 
	{
		return (MachineBlockEntity) level.getBlockEntity(pos);
	}
	
	private static void build(ServerLevel level) 
	{
		for (int x = 0; x < 30; x++) for (int z = 32; z < 62; z++) wire(level, new BlockPos(x, Y, z));
		List<BlockPos> grid = gridMachines();
		for (int i = 0; i < grid.size(); i++) 
		{
			boolean generator = i % 3 == 0;
			level.setBlock(grid.get(i), (generator ? SIBlocks.GENERATOR : SIBlocks.PULVERIZER).get().defaultBlockState(), 3);
			machine(level, grid.get(i)).setItem(0, generator ? new ItemStack(Items.COAL, 8) : new ItemStack(Items.RAW_IRON, 5));
		}
		
		wall(BANK, 8).forEach(pos -> level.setBlock(pos, battery(Direction.NORTH), 3));
		machine(level, BANK).energy.setAmount(BANK_ENERGY);
		wall(CHURN, 4).forEach(pos -> level.setBlock(pos, battery(Direction.NORTH), 3));
		machine(level, CHURN).energy.setAmount(BANK_ENERGY);
		
		level.setBlock(LOOP_A, battery(Direction.EAST), 3);
		level.setBlock(LOOP_B, battery(Direction.WEST), 3);
		loopWires().forEach(pos -> wire(level, pos));
		machine(level, LOOP_A).energy.setAmount(LOOP_ENERGY);
		
		level.setBlock(KEPT, battery(Direction.UP), 3);
		machine(level, KEPT).setTier(3);
		machine(level, KEPT).energy.setAmount(777_777);
	}
	
	/** Turns, breaks and rebuilds things while they are working. */
	private static void churn(ServerLevel level) 
	{
		BlockPos pos = wall(CHURN, 4).get(RANDOM.nextInt(16));
		WrenchItem.turn(level, pos, level.getBlockState(pos), Direction.from3DDataValue(RANDOM.nextInt(6)));
		if (ticks % 40 == 0) 
		{
			// Pick a battery up and put it back, as a player with a wrench would
			BlockState state = level.getBlockState(pos);
			ItemStack drop = Block.getDrops(state, level, pos, level.getBlockEntity(pos)).get(0);
			level.removeBlock(pos, false);
			level.setBlock(pos, state, 3);
			machine(level, pos).readItem(drop);
		}
		List<BlockPos> wires = loopWires();
		BlockPos wire = wires.get(RANDOM.nextInt(wires.size()));
		level.setBlock(wire, Blocks.AIR.defaultBlockState(), 3);
		wire(level, wire);
	}
	
	private static void before(ServerTickEvent.Pre event) 
	{
		started = System.nanoTime();
	}
	
	private static void after(ServerTickEvent.Post event) 
	{
		if (ticks < 0) return;
		ServerLevel level = event.getServer().overworld();
		ticks++;
		// The first seconds are chunk loading and class loading, not the machines
		if (ticks > 100) TIMES.add(System.nanoTime() - started);
		if (!verifying && ticks % 20 == 0) churn(level);
		if (ticks < (verifying ? 200 : DURATION)) return;
		ticks = -1;
		
		List<String> failures = new ArrayList<>();
		check(level, failures);
		double average = TIMES.stream().mapToLong(Long::longValue).average().orElse(0) / 1_000_000.0;
		double worst = TIMES.stream().mapToLong(Long::longValue).max().orElse(0) / 1_000_000.0;
		SimpleIndustry.LOGGER.info("STRESS {}: tick work averaged {} ms, worst {} ms", verifying ? "reload" : "run", 
				String.format("%.2f", average), String.format("%.2f", worst));
		if (average > 25) failures.add("ticks averaged " + average + " ms");
		
		if (failures.isEmpty()) SimpleIndustry.LOGGER.info("SELFTEST PASS");
		else SimpleIndustry.LOGGER.error("SELFTEST FAIL: {}", String.join("; ", failures.subList(0, Math.min(8, failures.size()))));
		event.getServer().halt(false);
	}
	
	private static void total(ServerLevel level, List<String> failures, String name, List<BlockPos> batteries, long expected) 
	{
		long sum = batteries.stream().mapToLong(pos -> machine(level, pos).energy.amount()).sum();
		if (sum != expected) failures.add(name + " holds " + sum + " FE instead of " + expected);
	}
	
	private static void check(ServerLevel level, List<String> failures) 
	{
		total(level, failures, "the 64 battery bank", wall(BANK, 8), BANK_ENERGY);
		total(level, failures, "the rebuilt bank", wall(CHURN, 4), BANK_ENERGY);
		total(level, failures, "the wire loop", List.of(LOOP_A, LOOP_B), LOOP_ENERGY);
		
		List<BlockPos> grid = gridMachines();
		for (int i = 0; i < grid.size(); i++) 
		{
			if (i % 3 == 0) continue;
			MachineBlockEntity pulverizer = machine(level, grid.get(i));
			if (!pulverizer.getItem(0).isEmpty() || !ItemStack.matches(pulverizer.getItem(1), new ItemStack(SIItems.IRON_DUST.get(), 10))) 
			{
				failures.add("pulverizer " + i + " has " + pulverizer.getItem(0) + " in and " + pulverizer.getItem(1) + " out");
			}
		}
		
		MachineBlockEntity kept = machine(level, KEPT);
		if (kept.tier() != 3 || kept.energy.amount() != 777_777 || kept.energy.capacity() != 1_000_000) 
		{
			failures.add("the upgraded battery is tier " + kept.tier() + " with " + kept.energy.amount() + " FE");
		}
	}
}
