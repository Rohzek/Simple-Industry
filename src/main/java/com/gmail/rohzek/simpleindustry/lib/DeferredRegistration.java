package com.gmail.rohzek.simpleindustry.lib;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.items.SIItems;

//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DeferredRegistration 
{
	public static final DeferredRegister.Items ITEMS = DeferredRegister.Items.createItems(Reference.MODID);
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.Blocks.createBlocks(Reference.MODID);
	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Reference.MODID);
	
	private static final List<DeferredRegister<?>> OTHERS = new ArrayList<>();
	
	/** Other registries, hooked up to the mod bus along with these. */
	public static void add(DeferredRegister<?> register) 
	{
		OTHERS.add(register);
	}
	
	/** Registers a metal block together with its block item. */
	public static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> factory)
	{
		DeferredBlock<T> block = BLOCKS.register(name, id -> {
			BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
					.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops();
			//? if >=1.21.2
			/*properties.setId(ResourceKey.create(Registries.BLOCK, id));*/
			return factory.apply(properties);
		});
		ITEMS.registerSimpleBlockItem(block);
		return block;
	}
	
	public static void register(IEventBus bus)
	{
		// The generator was first called coal_generator
		BLOCKS.addAlias(id("coal_generator"), id("generator"));
		ITEMS.addAlias(id("coal_generator"), id("generator"));

		BLOCKS.register(bus);
		ITEMS.register(bus);
		TABS.register(bus);
		OTHERS.forEach(register -> register.register(bus));
	}

	public static ResourceLocation id(String path) 
	{
		return ResourceLocation.fromNamespaceAndPath(Reference.MODID, path);
	}

	public static final Supplier<CreativeModeTab> ITEM_GROUP = TABS.register(Reference.MODID, () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + Reference.MODID))
			.icon(() -> new ItemStack(Blocks.IRON_ORE))
			.displayItems((params, output) -> ITEMS.getEntries().stream().filter(entry -> SIItems.isUseful(entry.get()))
					.forEach(entry -> output.accept(entry.get())))
			.build()
	);
}
