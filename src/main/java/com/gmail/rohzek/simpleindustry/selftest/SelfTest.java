package com.gmail.rohzek.simpleindustry.selftest;

import java.util.ArrayList;
import java.util.List;

import com.gmail.rohzek.simpleindustry.SimpleIndustry;
import com.gmail.rohzek.simpleindustry.blockentities.Crushing;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blocks.CableBlock;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.items.SIComponents;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.items.TierItem;
import com.gmail.rohzek.simpleindustry.items.WrenchItem;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Development only. Builds a few small setups in the world and checks them after 30 seconds:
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
	
	// Fuel pulverizer fed and emptied by real hoppers
	private static final BlockPos CRUSHER = new BlockPos(2, 101, 12);
	private static final BlockPos ELECTRIC = new BlockPos(6, 101, 12);
	private static final BlockPos BANK = new BlockPos(10, 101, 12);
	
	// A vanilla furnace smelting one of the extra dusts
	private static final BlockPos FURNACE = new BlockPos(2, 101, 16);
	
	private static int ticks = -1;
	
	public static void register() 
	{
		NeoForge.EVENT_BUS.addListener(SelfTest::started);
		NeoForge.EVENT_BUS.addListener(SelfTest::tick);
	}
	
	private static void started(ServerStartedEvent event) 
	{
		ServerLevel level = event.getServer().overworld();
		// A second start on the same world only checks that everything was saved
		if (System.getProperty("simpleindustry.selftest").equals("verify")) 
		{
			StressTest.start(level, true);
			return;
		}
		level.setChunkForced(0, 0, true);
		
		place(level, GENERATOR, SIBlocks.GENERATOR.get().defaultBlockState());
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
		place(level, CRUSHER.below(), Blocks.HOPPER.defaultBlockState());
		place(level, CRUSHER, SIBlocks.FUEL_PULVERIZER.get().defaultBlockState());
		place(level, CRUSHER.above(), Blocks.HOPPER.defaultBlockState());
		place(level, CRUSHER.west(), Blocks.HOPPER.defaultBlockState().setValue(BlockStateProperties.FACING_HOPPER, Direction.EAST));
		hopper(level, CRUSHER.above()).setItem(0, new ItemStack(Items.RAW_COPPER, 2));
		hopper(level, CRUSHER.west()).setItem(0, new ItemStack(Items.COAL, 1));
		
		// A hopper must not push junk into an electric pulverizer, and gem ores must work
		place(level, ELECTRIC, SIBlocks.PULVERIZER.get().defaultBlockState());
		place(level, ELECTRIC.above(), Blocks.HOPPER.defaultBlockState());
		hopper(level, ELECTRIC.above()).setItem(0, new ItemStack(Items.COBBLESTONE, 1));
		hopper(level, ELECTRIC.above()).setItem(1, new ItemStack(Items.DIAMOND_ORE, 1));
		machine(level, ELECTRIC).energy.setAmount(10_000);
		
		// Two batteries side by side, facing north
		place(level, BANK, SIBlocks.BATTERY.get().defaultBlockState());
		place(level, BANK.east(), SIBlocks.BATTERY.get().defaultBlockState());
		machine(level, BANK).energy.setAmount(100_000);
		place(level, FURNACE, Blocks.FURNACE.defaultBlockState());
		AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) level.getBlockEntity(FURNACE);
		furnace.setItem(0, new ItemStack(SIItems.dust("tin"), 1));
		furnace.setItem(1, new ItemStack(Items.COAL, 1));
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
		
		expect(failures, "hopper under the fuel pulverizer", hopper(level, CRUSHER.below()).getItem(0), new ItemStack(SIItems.COPPER_DUST.get(), 4));
		expect(failures, "diamond output", machine(level, ELECTRIC).getItem(1), new ItemStack(Items.DIAMOND, 2));
		expect(failures, "cobblestone left in the hopper", hopper(level, ELECTRIC.above()).getItem(0), new ItemStack(Items.COBBLESTONE, 1));
		int first = machine(level, BANK).energy.amount(), second = machine(level, BANK.east()).energy.amount();
		if (first != 50_000 || second != 50_000) failures.add("the bank holds " + first + " and " + second + " instead of 50000 each");
		
		expect(failures, "vanilla furnace output", ((AbstractFurnaceBlockEntity) level.getBlockEntity(FURNACE)).getItem(2), new ItemStack(Items.BRICK, 1));
		checkOtherOres(level, failures);
		checkUpgrades(level, failures);
		checkAdvancements(level, failures);
		
		if (failures.isEmpty()) 
		{
			SimpleIndustry.LOGGER.info("Machine checks passed, starting the stress test");
			StressTest.start(level, false);
		}
		else 
		{
			SimpleIndustry.LOGGER.error("SELFTEST FAIL: {}", String.join("; ", failures));
			event.getServer().halt(false);
		}
	}
	
	private static HopperBlockEntity hopper(ServerLevel level, BlockPos pos) 
	{
		return (HopperBlockEntity) level.getBlockEntity(pos);
	}
	
	private static void checkOtherOres(ServerLevel level, List<String> failures) 
	{
		crush(failures, Items.ANDESITE, false, new ItemStack(SIItems.dust("tin"), 2));
		crush(failures, Items.FLINT, false, new ItemStack(SIItems.dust("tin"), 2));
		crush(failures, Items.DIORITE, false, new ItemStack(Items.CLAY_BALL, 2));
		crush(failures, Items.CLAY_BALL, true, ItemStack.EMPTY);
		crush(failures, Items.GRANITE, true, new ItemStack(Items.AMETHYST_SHARD, 2));
		crush(failures, Items.GRANITE, false, ItemStack.EMPTY);
		crush(failures, Items.DIAMOND_ORE, false, ItemStack.EMPTY);
		crush(failures, Items.ANCIENT_DEBRIS, true, ItemStack.EMPTY);
		crush(failures, Items.COAL_ORE, true, ItemStack.EMPTY);
		
		smelt(level, failures, "tin", new ItemStack(Items.BRICK));
		smelt(level, failures, "lead", ItemStack.EMPTY);
		if (!SIItems.isUseful(SIItems.dust("tin")) || SIItems.isUseful(SIItems.dust("lead"))) failures.add("wrong dusts hidden");
	}
	
	private static void crush(List<String> failures, Item input, boolean gems, ItemStack expected) 
	{
		ItemStack actual = Crushing.result(new ItemStack(input), gems);
		if (!ItemStack.matches(actual, expected)) failures.add("crushing " + input + " gave " + actual + " instead of " + expected);
	}
	
	/** Checks both the furnace and the blast furnace recipe for an extra dust. */
	private static void smelt(ServerLevel level, List<String> failures, String metal, ItemStack expected) 
	{
		SingleRecipeInput input = new SingleRecipeInput(new ItemStack(SIItems.dust(metal)));
		//? if >=1.21.2 {
		/*var smelting = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
		var blasting = level.recipeAccess().getRecipeFor(RecipeType.BLASTING, input, level);
		*///?} else {
		var smelting = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
		var blasting = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, input, level);
		//?}
		//? if >=26.1 {
		/*ItemStack smelted = smelting.map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
		ItemStack blasted = blasting.map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
		*///?} else {
		ItemStack smelted = smelting.map(holder -> holder.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
		ItemStack blasted = blasting.map(holder -> holder.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
		//?}
		if (!ItemStack.matches(smelted, expected) || !ItemStack.matches(blasted, expected)) 
		{
			failures.add(metal + " dust smelts to " + smelted + " and blasts to " + blasted + " instead of " + expected);
		}
	}
	
	/** Smithing keeps the charge, upgraded blocks drop upgraded items, and the wrench turns them. */
	private static void checkUpgrades(ServerLevel level, List<String> failures) 
	{
		for (Block block : List.of(SIBlocks.GENERATOR.get(), SIBlocks.BATTERY.get(), SIBlocks.PULVERIZER.get(), SIBlocks.ELECTRIC_SMELTER.get())) 
		{
			if (block.asItem() instanceof TierItem) failures.add(block + " gives the upgraded item " + block.asItem());
		}
		ItemStack charged = new ItemStack(SIBlocks.BATTERY.get());
		charged.set(SIComponents.ENERGY.get(), 1234);
		SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(Items.IRON_INGOT), charged, new ItemStack(SIItems.BATTERY_CELL.get()));
		//? if >=1.21.2 {
		/*var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMITHING, input, level);
		*///?} else {
		var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, level);
		//?}
		if (recipe.isEmpty()) 
		{
			failures.add("no smithing recipe for the battery upgrade");
			return;
		}
		//? if >=26.1 {
		/*ItemStack upgraded = recipe.get().value().assemble(input);
		*///?} else {
		ItemStack upgraded = recipe.get().value().assemble(input, level.registryAccess());
		//?}
		
		BlockPos pos = BANK.south(4);
		place(level, pos, SIBlocks.BATTERY.get().defaultBlockState());
		MachineBlockEntity battery = machine(level, pos);
		battery.readItem(upgraded);
		if (battery.tier() != 1 || battery.energy.capacity() != 600_000 || battery.energy.amount() != 1234) 
		{
			failures.add("upgraded battery has tier " + battery.tier() + ", " + battery.energy.amount() + "/" + battery.energy.capacity() + " FE");
		}
		
		List<ItemStack> drops = Block.getDrops(level.getBlockState(pos), level, pos, battery);
		if (drops.size() != 1 || !ItemStack.matches(drops.get(0), upgraded)) failures.add("upgraded battery dropped " + drops);
		
		WrenchItem.turn(level, pos, level.getBlockState(pos), Direction.UP);
		if (level.getBlockState(pos).getValue(BlockStateProperties.FACING) != Direction.UP) failures.add("the wrench did not turn the battery");
	}
	
	private static void checkAdvancements(ServerLevel level, List<String> failures) 
	{
		for (String name : List.of("root", "crush_it", "two_for_one", "power_up", "wired", "saving_for_later", "hands_off", "fine_tuning", "peak_industry")) 
		{
			if (level.getServer().getAdvancements().get(DeferredRegistration.id(name)) == null) failures.add("missing advancement " + name);
		}
	}
	
	private static void expect(List<String> failures, String name, ItemStack actual, ItemStack expected) 
	{
		if (!ItemStack.matches(actual, expected)) failures.add(name + " was " + actual + " instead of " + expected);
	}
}
