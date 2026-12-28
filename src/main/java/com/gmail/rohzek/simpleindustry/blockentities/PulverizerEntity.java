package com.gmail.rohzek.simpleindustry.blockentities;

import java.util.List;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredItem;

/** Crushes ore blocks and raw metals into dust. Uses the common "c" tags, so other mods' ores work. */
public class PulverizerEntity extends ProcessingEntity
{
	private record Metal(TagKey<Item> ores, TagKey<Item> raws, DeferredItem<Item> dust) 
	{
		static Metal of(String name, DeferredItem<Item> dust) 
		{
			return new Metal(tag("ores/" + name), tag("raw_materials/" + name), dust);
		}
		
		private static TagKey<Item> tag(String path) 
		{
			return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
		}
	}
	
	private static final List<Metal> METALS = List.of(
			Metal.of("iron", SIItems.IRON_DUST),
			Metal.of("gold", SIItems.GOLD_DUST),
			Metal.of("copper", SIItems.COPPER_DUST));
	
	public PulverizerEntity(BlockPos pos, BlockState state) 
	{
		super(SIBlockEntities.PULVERIZER.get(), MachineType.PULVERIZER, pos, state);
	}
	
	@Override
	protected ItemStack result(ItemStack input) 
	{
		for (Metal metal : METALS) 
		{
			if (input.is(metal.ores())) return new ItemStack(metal.dust().get(), ConfigurationManager.GENERAL.dustPerOre.get());
			if (input.is(metal.raws())) return new ItemStack(metal.dust().get(), ConfigurationManager.GENERAL.dustPerRaw.get());
		}
		return ItemStack.EMPTY;
	}
}
