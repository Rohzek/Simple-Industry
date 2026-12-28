package com.gmail.rohzek.simpleindustry.blockentities;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.energy.Power;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if <26.3
import net.minecraft.world.item.crafting.RecipeType;
//? if >=26.3 {
/*import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;
*///?}
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21.9
import net.neoforged.neoforge.energy.IEnergyStorage;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;*/

/** Burns anything a furnace would burn, for as long as a furnace would. */
public class CoalGeneratorEntity extends MachineBlockEntity
{
	private static final int OUTPUT_PER_SIDE = 256;
	
	private int burnTime, burnDuration;
	
	public CoalGeneratorEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.COAL_GENERATOR.get(), MachineType.COAL_GENERATOR, 20_000, pos, state);
	}
	
	private int fuelTime(ItemStack stack) 
	{
		if (stack.isEmpty()) return 0;
		//? if >=26.3 {
		/*// Fuel is an item component from 26.3, and its burn time is looked up like a loot value
		LootContext context = new LootContext.Builder(new LootParams.Builder((ServerLevel) level)
				.withParameter(LootContextParams.BLOCK_STATE, getBlockState())
				.withParameter(LootContextParams.BLOCK_ENTITY, this)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
				.withParameter(LootContextParams.CONTAINER, this)
				.withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK, stack)
				.create(LootContextParamSets.CONTAINER_PROCESS))
				.create(Optional.empty());
		return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
		*///?} else if >=1.21.2 {
		/*return stack.getBurnTime(RecipeType.SMELTING, level.fuelValues());
		*///?} else {
		return stack.getBurnTime(RecipeType.SMELTING);
		//?}
	}
	
	@Override
	public void serverTick() 
	{
		int rate = ConfigurationManager.GENERAL.generatorOutput.get();
		boolean room = energy.amount() < energy.capacity();
		
		if (burnTime <= 0 && room) 
		{
			ItemStack fuel = items.get(0);
			int time = fuelTime(fuel);
			if (time > 0) 
			{
				burnTime = burnDuration = time;
				boolean lava = fuel.is(Items.LAVA_BUCKET);
				fuel.shrink(1);
				if (lava) items.set(0, new ItemStack(Items.BUCKET));
				setChanged();
			}
		}
		
		if (burnTime > 0) 
		{
			burnTime--;
			energy.setAmount(energy.amount() + rate);
		}
		setLit(burnTime > 0);
		
		for (Direction direction : Direction.values()) 
		{
			int offered = Math.min(energy.amount(), OUTPUT_PER_SIDE);
			int taken = Power.offer(level, worldPosition.relative(direction), direction.getOpposite(), offered);
			if (taken > 0) energy.setAmount(energy.amount() - taken);
		}
	}
	
	@Override
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		return energy.view(false, true);
	}
	
	@Override public int progress() { return burnTime * 1000 / Math.max(1, burnDuration); }
	@Override public int progressMax() { return 1000; }
	@Override protected int processTime() { return burnTime; }
	@Override protected void loadProcessTime(int time) { burnTime = burnDuration = time; }
	
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) 
	{
		return level != null && fuelTime(stack) > 0;
	}
	
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) 
	{
		return stack.is(Items.BUCKET);
	}
}
