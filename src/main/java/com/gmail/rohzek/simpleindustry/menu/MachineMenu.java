package com.gmail.rohzek.simpleindustry.menu;

import com.gmail.rohzek.simpleindustry.blocks.MachineType;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class MachineMenu extends AbstractContainerMenu
{
	public static final int DATA_COUNT = 7;
	
	private final Container container;
	private final ContainerData data;
	private final int machineSlots;
	
	/** Client side. */
	public MachineMenu(MachineType type, int id, Inventory inventory) 
	{
		this(type, id, inventory, new SimpleContainer(type.slots), new SimpleContainerData(DATA_COUNT));
	}
	
	public MachineMenu(MachineType type, int id, Inventory inventory, Container container, ContainerData data) 
	{
		super(SIMenus.of(type), id);
		this.container = container;
		this.data = data;
		this.machineSlots = type.slots;
		
		// The fuel pulverizer is laid out like a furnace: input on top, fuel below
		boolean furnaceLike = machineSlots == 3;
		if (machineSlots > 0) addSlot(new Slot(container, 0, 56, furnaceLike ? 17 : 34) 
		{
			@Override
			public boolean mayPlace(ItemStack stack) 
			{
				return container.canPlaceItem(0, stack);
			}
		});
		
		if (machineSlots > 1) addSlot(new Slot(container, 1, 116, 34) 
		{
			@Override
			public boolean mayPlace(ItemStack stack) 
			{
				return false;
			}
		});
		
		if (furnaceLike) addSlot(new Slot(container, 2, 56, 53) 
		{
			@Override
			public boolean mayPlace(ItemStack stack) 
			{
				return container.canPlaceItem(2, stack);
			}
		});
		
		for (int row = 0; row < 3; row++) 
		{
			for (int column = 0; column < 9; column++) 
			{
				addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) 
		{
			addSlot(new Slot(inventory, column, 8 + column * 18, 142));
		}
		
		addDataSlots(data);
	}
	
	private int combined(int index) 
	{
		return (data.get(index) & 0xFFFF) | (data.get(index + 1) & 0xFFFF) << 16;
	}
	
	public int energy() { return combined(0); }
	public int capacity() { return combined(2); }
	public int progress() { return data.get(4); }
	public int progressMax() { return data.get(5); }
	public int burn() { return data.get(6); }
	
	@Override
	public ItemStack quickMoveStack(Player player, int index) 
	{
		Slot slot = slots.get(index);
		if (!slot.hasItem()) return ItemStack.EMPTY;
		
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		
		if (index < machineSlots) 
		{
			if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
		}
		else if (machineSlots == 0 || !(moveItemStackTo(stack, 0, 1, false) || machineSlots == 3 && moveItemStackTo(stack, 2, 3, false))) 
		{
			return ItemStack.EMPTY;
		}
		
		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		return copy;
	}
	
	@Override
	public boolean stillValid(Player player) 
	{
		return container.stillValid(player);
	}
}
