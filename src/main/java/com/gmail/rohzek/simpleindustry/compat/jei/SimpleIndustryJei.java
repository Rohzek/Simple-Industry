package com.gmail.rohzek.simpleindustry.compat.jei;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.gmail.rohzek.simpleindustry.SimpleIndustry;
import com.gmail.rohzek.simpleindustry.blockentities.Crushing;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.CommonTags;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
//? if >=1.21.5 {
/*import mezz.jei.api.recipe.types.IRecipeType;
*///?} else {
import mezz.jei.api.recipe.RecipeType;
//?}
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** Shows what the pulverizers make, and which ingots the extra dusts smelt into. */
@JeiPlugin
public class SimpleIndustryJei implements IModPlugin
{
	/** Any of the inputs becomes the output. */
	public record Conversion(List<ItemStack> inputs, ItemStack output) {}
	
	//? if >=1.21.5 {
	/*private static final IRecipeType<Conversion> CRUSHING = IRecipeType.create("simpleindustry", "crushing", Conversion.class);
	private static final IRecipeType<Conversion> GEM_CRUSHING = IRecipeType.create("simpleindustry", "gem_crushing", Conversion.class);
	private static final IRecipeType<Conversion> DUST_SMELTING = IRecipeType.create("simpleindustry", "dust_smelting", Conversion.class);
	*///?} else {
	private static final RecipeType<Conversion> CRUSHING = RecipeType.create("simpleindustry", "crushing", Conversion.class);
	private static final RecipeType<Conversion> GEM_CRUSHING = RecipeType.create("simpleindustry", "gem_crushing", Conversion.class);
	private static final RecipeType<Conversion> DUST_SMELTING = RecipeType.create("simpleindustry", "dust_smelting", Conversion.class);
	//?}
	
	@Override
	public ResourceLocation getPluginUid() 
	{
		return DeferredRegistration.id("jei");
	}
	
	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) 
	{
		IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(
				new Category(CRUSHING, "crushing", gui.createDrawableItemStack(new ItemStack(SIBlocks.FUEL_PULVERIZER.get()))),
				new Category(GEM_CRUSHING, "gem_crushing", gui.createDrawableItemStack(new ItemStack(SIBlocks.PULVERIZER.get()))),
				new Category(DUST_SMELTING, "dust_smelting", gui.createDrawableItemStack(new ItemStack(Items.FURNACE))));
	}
	
	@Override
	public void registerRecipes(IRecipeRegistration registration) 
	{
		// Worked out from the item tags, so other mods' ores appear without any extra data
		List<Conversion> metals = crushing(false);
		List<Conversion> gems = crushing(true);
		List<Conversion> smelting = dustSmelting();
		registration.addRecipes(CRUSHING, metals);
		registration.addRecipes(GEM_CRUSHING, gems);
		registration.addRecipes(DUST_SMELTING, smelting);
		SimpleIndustry.LOGGER.info("JEI: {} crushing, {} gem crushing, {} dust smelting", metals.size(), gems.size(), smelting.size());
	}
	
	private static List<Conversion> crushing(boolean gems) 
	{
		Map<String, Conversion> byOutput = new LinkedHashMap<>();
		for (Item item : BuiltInRegistries.ITEM) 
		{
			ItemStack input = new ItemStack(item);
			ItemStack output = Crushing.result(input, gems);
			// The gem page only lists what the fuel pulverizer cannot do
			if (output.isEmpty() || gems && !Crushing.result(input, false).isEmpty()) continue;
			byOutput.computeIfAbsent(BuiltInRegistries.ITEM.getKey(output.getItem()) + "x" + output.getCount(), 
					key -> new Conversion(new ArrayList<>(), output)).inputs().add(input);
		}
		return List.copyOf(byOutput.values());
	}
	
	private static List<Conversion> dustSmelting() 
	{
		List<Conversion> list = new ArrayList<>();
		for (String metal : SIItems.EXTRA_METALS) 
		{
			Item ingot = CommonTags.first(CommonTags.of("ingots/" + metal), "minecraft");
			if (ingot != null) list.add(new Conversion(List.of(new ItemStack(SIItems.dust(metal))), new ItemStack(ingot)));
		}
		return list;
	}
	
	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) 
	{
		for (ItemLike machine : List.of(SIBlocks.FUEL_PULVERIZER.get(), SIBlocks.PULVERIZER.get())) 
		{
			registration.addRecipeCatalyst(new ItemStack(machine), CRUSHING);
		}
		registration.addRecipeCatalyst(new ItemStack(SIBlocks.PULVERIZER.get()), GEM_CRUSHING);
		for (ItemLike furnace : List.of(Items.FURNACE, Items.BLAST_FURNACE, SIBlocks.ELECTRIC_SMELTER.get())) 
		{
			registration.addRecipeCatalyst(new ItemStack(furnace), DUST_SMELTING);
		}
		registration.addRecipeCatalyst(new ItemStack(SIBlocks.ELECTRIC_SMELTER.get()), RecipeTypes.SMELTING);
	}
	
	private static class Category implements IRecipeCategory<Conversion>
	{
		//? if >=1.21.5 {
		/*private final IRecipeType<Conversion> type;
		*///?} else {
		private final RecipeType<Conversion> type;
		//?}
		private final Component title;
		private final IDrawable icon;
		
		//? if >=1.21.5 {
		/*Category(IRecipeType<Conversion> type, String name, IDrawable icon) 
		*///?} else {
		Category(RecipeType<Conversion> type, String name, IDrawable icon) 
		//?}
		{
			this.type = type;
			this.title = Component.translatable("jei.simpleindustry." + name);
			this.icon = icon;
		}
		
		//? if >=1.21.5 {
		/*@Override public IRecipeType<Conversion> getRecipeType() { return type; }
		*///?} else {
		@Override public RecipeType<Conversion> getRecipeType() { return type; }
		//?}
		@Override public Component getTitle() { return title; }
		@Override public IDrawable getIcon() { return icon; }
		@Override public int getWidth() { return 100; }
		@Override public int getHeight() { return 24; }
		
		@Override
		public void setRecipe(IRecipeLayoutBuilder builder, Conversion recipe, IFocusGroup focuses) 
		{
			builder.addSlot(RecipeIngredientRole.INPUT, 12, 4).setStandardSlotBackground().addItemStacks(recipe.inputs());
			builder.addSlot(RecipeIngredientRole.OUTPUT, 72, 4).setOutputSlotBackground().addItemStacks(List.of(recipe.output()));
		}
	}
}
