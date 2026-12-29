package com.gmail.rohzek.simpleindustry.items;

import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;
import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SIComponents 
{
	private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, Reference.MODID);
	
	/** The FE a machine held when it was picked up. */
	public static final Supplier<DataComponentType<Integer>> ENERGY = COMPONENTS.register("energy", 
			() -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
	
	public static void register() 
	{
		DeferredRegistration.add(COMPONENTS);
	}
}
