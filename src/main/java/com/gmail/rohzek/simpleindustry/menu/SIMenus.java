package com.gmail.rohzek.simpleindustry.menu;

import java.util.function.Supplier;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.lib.DeferredRegistration;
import com.gmail.rohzek.simpleindustry.lib.Reference;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SIMenus 
{
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, Reference.MODID);
	
	public static final Supplier<MenuType<MachineMenu>> GENERATOR = menu("generator", MachineType.GENERATOR);
	public static final Supplier<MenuType<MachineMenu>> FUEL_PULVERIZER = menu("fuel_pulverizer", MachineType.FUEL_PULVERIZER);
	public static final Supplier<MenuType<MachineMenu>> BATTERY = menu("battery", MachineType.BATTERY);
	public static final Supplier<MenuType<MachineMenu>> PULVERIZER = menu("pulverizer", MachineType.PULVERIZER);
	public static final Supplier<MenuType<MachineMenu>> ELECTRIC_SMELTER = menu("electric_smelter", MachineType.ELECTRIC_SMELTER);
	
	private static Supplier<MenuType<MachineMenu>> menu(String name, MachineType type) 
	{
		return MENUS.register(name, () -> IMenuTypeExtension.create((id, inventory, buffer) -> new MachineMenu(type, id, inventory)));
	}
	
	public static MenuType<MachineMenu> of(MachineType type) 
	{
		return switch (type) 
		{
			case GENERATOR -> GENERATOR.get();
			case FUEL_PULVERIZER -> FUEL_PULVERIZER.get();
			case BATTERY -> BATTERY.get();
			case PULVERIZER -> PULVERIZER.get();
			case ELECTRIC_SMELTER -> ELECTRIC_SMELTER.get();
		};
	}
	
	public static void register() 
	{
		DeferredRegistration.add(MENUS);
	}
}
