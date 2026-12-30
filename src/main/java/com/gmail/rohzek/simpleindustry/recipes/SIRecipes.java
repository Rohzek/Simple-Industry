package com.gmail.rohzek.simpleindustry.recipes;

import java.util.function.Function;
import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;
import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Furnace and blast furnace recipes whose ingot is looked up by tag, so any mod's ingot will do. */
public class SIRecipes 
{
	private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, Reference.MODID);
	
	public static final Supplier<RecipeSerializer<SmeltingRecipe>> SMELTING = serializer("tag_smelting", TagSmeltingRecipe::new, 
			recipe -> ((TagSmeltingRecipe) recipe).metal);
	public static final Supplier<RecipeSerializer<BlastingRecipe>> BLASTING = serializer("tag_blasting", TagBlastingRecipe::new, 
			recipe -> ((TagBlastingRecipe) recipe).metal);
	
	private static <T extends net.minecraft.world.item.crafting.Recipe<?>> Supplier<RecipeSerializer<T>> serializer(String name, 
			Function<String, T> create, Function<T, String> metal) 
	{
		MapCodec<T> codec = Codec.STRING.fieldOf("metal").xmap(create, metal);
		StreamCodec<RegistryFriendlyByteBuf, T> stream = ByteBufCodecs.STRING_UTF8.map(create, metal).cast();
		//? if >=26.1 {
		/*return SERIALIZERS.register(name, () -> new RecipeSerializer<>(codec, stream));
		*///?} else {
		return SERIALIZERS.register(name, () -> new RecipeSerializer<T>() 
		{
			@Override public MapCodec<T> codec() { return codec; }
			@Override public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() { return stream; }
		});
		//?}
	}
	
	public static void register() 
	{
		DeferredRegistration.add(SERIALIZERS);
	}
}
