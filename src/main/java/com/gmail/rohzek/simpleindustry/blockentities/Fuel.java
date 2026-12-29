package com.gmail.rohzek.simpleindustry.blockentities;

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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Furnace fuel, for the machines that burn it. */
class Fuel 
{
	public static int burnTime(MachineBlockEntity machine, ItemStack stack) 
	{
		Level level = machine.getLevel();
		if (stack.isEmpty()) return 0;
		//? if >=26.3 {
		/*// Fuel is an item component from 26.3, and its burn time is looked up like a loot value
		LootContext context = new LootContext.Builder(new LootParams.Builder((ServerLevel) level)
				.withParameter(LootContextParams.BLOCK_STATE, machine.getBlockState())
				.withParameter(LootContextParams.BLOCK_ENTITY, machine)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machine.getBlockPos()))
				.withParameter(LootContextParams.CONTAINER, machine)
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
	
	/** Uses up one item of fuel, leaving the bucket behind for lava. */
	public static void consume(MachineBlockEntity machine, int slot) 
	{
		ItemStack fuel = machine.getItem(slot);
		boolean lava = fuel.is(Items.LAVA_BUCKET);
		fuel.shrink(1);
		if (lava) machine.setItem(slot, new ItemStack(Items.BUCKET));
		machine.setChanged();
	}
}
