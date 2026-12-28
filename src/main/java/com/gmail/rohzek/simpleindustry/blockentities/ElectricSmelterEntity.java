package com.gmail.rohzek.simpleindustry.blockentities;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.2
/*import net.minecraft.server.level.ServerLevel;*/

/** A furnace that runs on FE and works twice as fast. Uses the normal smelting recipes. */
public class ElectricSmelterEntity extends ProcessingEntity
{
	public ElectricSmelterEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.ELECTRIC_SMELTER.get(), MachineType.ELECTRIC_SMELTER, pos, state);
	}
	
	@Override
	protected ItemStack result(ItemStack input) 
	{
		SingleRecipeInput recipeInput = new SingleRecipeInput(input);
		//? if >=1.21.2 {
		/*var recipe = ((ServerLevel) level).recipeAccess().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
		*///?} else {
		var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
		//?}
		if (recipe.isEmpty()) return ItemStack.EMPTY;
		//? if >=26.1 {
		/*return recipe.get().value().assemble(recipeInput);
		*///?} else {
		return recipe.get().value().assemble(recipeInput, level.registryAccess());
		//?}
	}
}
