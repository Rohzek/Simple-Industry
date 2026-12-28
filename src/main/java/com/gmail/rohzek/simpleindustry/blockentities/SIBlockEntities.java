package com.gmail.rohzek.simpleindustry.blockentities;

//? if >=1.21.2
/*import java.util.Set;*/
import java.util.List;
import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.lib.Reference;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SIBlockEntities 
{
	private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reference.MODID);
	
	public static final Supplier<BlockEntityType<CoalGeneratorEntity>> COAL_GENERATOR = type("coal_generator", CoalGeneratorEntity::new, SIBlocks.COAL_GENERATOR);
	public static final Supplier<BlockEntityType<BatteryEntity>> BATTERY = type("battery", BatteryEntity::new, SIBlocks.BATTERY);
	public static final Supplier<BlockEntityType<PulverizerEntity>> PULVERIZER = type("pulverizer", PulverizerEntity::new, SIBlocks.PULVERIZER);
	public static final Supplier<BlockEntityType<ElectricSmelterEntity>> ELECTRIC_SMELTER = type("electric_smelter", ElectricSmelterEntity::new, SIBlocks.ELECTRIC_SMELTER);
	
	private interface Factory<T extends MachineBlockEntity> 
	{
		T create(BlockPos pos, BlockState state);
	}
	
	private static <T extends MachineBlockEntity> Supplier<BlockEntityType<T>> type(String name, Factory<T> factory, Supplier<? extends Block> block) 
	{
		//? if >=1.21.2 {
		/*return TYPES.register(name, () -> new BlockEntityType<T>(factory::create, Set.of(block.get())));
		*///?} else {
		return TYPES.register(name, () -> BlockEntityType.Builder.<T>of(factory::create, block.get()).build(null));
		//?}
	}
	
	public static MachineBlockEntity create(MachineType type, BlockPos pos, BlockState state) 
	{
		return switch (type) 
		{
			case COAL_GENERATOR -> new CoalGeneratorEntity(pos, state);
			case BATTERY -> new BatteryEntity(pos, state);
			case PULVERIZER -> new PulverizerEntity(pos, state);
			case ELECTRIC_SMELTER -> new ElectricSmelterEntity(pos, state);
		};
	}
	
	public static List<BlockEntityType<? extends MachineBlockEntity>> all() 
	{
		return List.of(COAL_GENERATOR.get(), BATTERY.get(), PULVERIZER.get(), ELECTRIC_SMELTER.get());
	}
	
	public static void register() 
	{
		com.gmail.rohzek.simpleindustry.lib.DeferredRegistration.add(TYPES);
	}
}
