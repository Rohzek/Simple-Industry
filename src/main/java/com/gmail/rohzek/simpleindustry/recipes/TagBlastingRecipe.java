package com.gmail.rohzek.simpleindustry.recipes;

//? if >=1.21.2 {
/*import java.util.List;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
*///?}

import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.CommonTags;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
*///?} else {
import net.minecraft.core.HolderLookup;
//?}

/** One of this mod's extra dusts into whichever ingot of that metal is installed. */
public class TagBlastingRecipe extends BlastingRecipe
{
	public final String metal;
	
	public TagBlastingRecipe(String metal) 
	{
		//? if >=26.1 {
		/*super(new Recipe.CommonInfo(false), new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, ""), 
				Ingredient.of(SIItems.dust(metal)), new ItemStackTemplate(SIItems.dust(metal)), 0.7f, 100);
		*///?} else {
		super("", CookingBookCategory.MISC, Ingredient.of(SIItems.dust(metal)), new ItemStack(SIItems.dust(metal)), 0.7f, 100);
		//?}
		this.metal = metal;
	}
	
	private ItemStack ingot() 
	{
		var item = CommonTags.first(CommonTags.of("ingots/" + metal), "minecraft");
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}
	
	@Override
	public boolean matches(SingleRecipeInput input, Level level) 
	{
		return super.matches(input, level) && !ingot().isEmpty();
	}
	
	//? if >=26.1 {
	/*@Override
	public ItemStack assemble(SingleRecipeInput input) 
	{
		return ingot();
	}
	*///?} else {
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) 
	{
		return ingot();
	}
	//?}
	
	//? if <1.21.2 {
	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries) 
	{
		return ingot();
	}
	//?}
	
	//? if >=1.21.2 {
	/*@Override
	public List<RecipeDisplay> display() 
	{
		return List.of();
	}
	*///?}
	
	// The ingot is not known in advance, so these stay out of the recipe book
	@Override
	public boolean isSpecial() 
	{
		return true;
	}
	
	@Override
	//? if >=1.21.2 {
	/*public RecipeSerializer<BlastingRecipe> getSerializer() 
	*///?} else {
	public RecipeSerializer<?> getSerializer() 
	//?}
	{
		return SIRecipes.BLASTING.get();
	}
}
