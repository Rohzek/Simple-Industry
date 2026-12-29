package com.gmail.rohzek.simpleindustry.blockentities;

import javax.annotation.Nullable;

import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;
import com.gmail.rohzek.simpleindustry.blocks.MachineType;
import com.gmail.rohzek.simpleindustry.energy.Buffer;
import com.gmail.rohzek.simpleindustry.items.SIComponents;
import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.items.TierItem;
import com.gmail.rohzek.simpleindustry.menu.MachineMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21.9
import net.neoforged.neoforge.energy.IEnergyStorage;
//? if >=1.21.9
/*import net.neoforged.neoforge.transfer.energy.EnergyHandler;*/
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//?}

public abstract class MachineBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider
{
	protected final MachineType machine;
	protected final NonNullList<ItemStack> items;
	public final Buffer energy;
	
	protected MachineBlockEntity(BlockEntityType<?> type, MachineType machine, int capacity, BlockPos pos, BlockState state) 
	{
		super(type, pos, state);
		this.machine = machine;
		this.items = NonNullList.withSize(machine.slots, ItemStack.EMPTY);
		this.energy = new Buffer(capacity, this::setChanged);
	}
	
	public abstract void serverTick();
	
	// Upgrades
	
	private int tier;
	
	public int tier() { return tier; }
	
	public void setTier(int tier) 
	{
		this.tier = Math.max(0, Math.min(tier, machine.maxTier));
		onTierChanged();
		setChanged();
	}
	
	protected void onTierChanged() {}
	
	/** This machine as an item, keeping its tier and stored FE. */
	public ItemStack asItem(int count) 
	{
		ItemStack stack = new ItemStack(SIItems.tierItem((MachineBlock) getBlockState().getBlock(), tier), count);
		if (energy.amount() > 0) stack.set(SIComponents.ENERGY.get(), energy.amount());
		return stack;
	}
	
	/** The other way round, when the item is placed. */
	public void readItem(ItemStack stack) 
	{
		setTier(stack.getItem() instanceof TierItem item ? item.tier : 0);
		energy.setAmount(stack.getOrDefault(SIComponents.ENERGY.get(), 0));
		setChanged();
	}
	
	/** The FE access other blocks get on the given side. */
	//? if >=1.21.9 {
	/*public EnergyHandler energyFor(@Nullable Direction side) 
	*///?} else {
	public IEnergyStorage energyFor(@Nullable Direction side) 
	//?}
	{
		return energy.view(true, false);
	}
	
	/** What the GUI shows. A battery reports its whole bank. */
	protected int shownEnergy() { return energy.amount(); }
	protected int shownCapacity() { return energy.capacity(); }
	
	/** Remaining fuel, out of 1000, for machines with their own fuel slot. */
	protected int burnShown() { return 0; }
	
	/** Current and maximum for the progress bar in the GUI. */
	public int progress() { return 0; }
	public int progressMax() { return 0; }
	
	protected void setLit(boolean lit) 
	{
		BlockState state = getBlockState();
		if (state.hasProperty(MachineBlock.LIT) && state.getValue(MachineBlock.LIT) != lit) 
		{
			level.setBlock(worldPosition, state.setValue(MachineBlock.LIT, lit), 3);
		}
	}
	
	// Saving
	
	protected int processTime() { return 0; }
	protected void loadProcessTime(int time) {}
	protected int savedFuel() { return 0; }
	protected void loadFuel(int fuel) {}
	
	//? if >=1.21.6 {
	/*@Override
	protected void saveAdditional(ValueOutput output) 
	{
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("tier", tier);
		output.putInt("energy", energy.amount());
		output.putInt("time", processTime());
		output.putInt("fuel", savedFuel());
	}
	
	@Override
	protected void loadAdditional(ValueInput input) 
	{
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
		setTier(input.getIntOr("tier", 0));
		energy.setAmount(input.getIntOr("energy", 0));
		loadProcessTime(input.getIntOr("time", 0));
		loadFuel(input.getIntOr("fuel", 0));
	}
	*///?} else {
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) 
	{
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.putInt("tier", tier);
		tag.putInt("energy", energy.amount());
		tag.putInt("time", processTime());
		tag.putInt("fuel", savedFuel());
	}
	
	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) 
	{
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		//? if >=1.21.5 {
		/*setTier(tag.getIntOr("tier", 0));
		energy.setAmount(tag.getIntOr("energy", 0));
		loadProcessTime(tag.getIntOr("time", 0));
		loadFuel(tag.getIntOr("fuel", 0));
		*///?} else {
		setTier(tag.getInt("tier"));
		energy.setAmount(tag.getInt("energy"));
		loadProcessTime(tag.getInt("time"));
		loadFuel(tag.getInt("fuel"));
		//?}
	}
	//?}
	
	// Menu
	
	private final ContainerData data = new ContainerData() 
	{
		// Data slots are only 16 bits wide on the wire, so large numbers are sent in two halves
		@Override
		public int get(int index) 
		{
			return switch (index) 
			{
				case 0 -> shownEnergy() & 0xFFFF;
				case 1 -> shownEnergy() >>> 16;
				case 2 -> shownCapacity() & 0xFFFF;
				case 3 -> shownCapacity() >>> 16;
				case 4 -> progress();
				case 5 -> progressMax();
				default -> burnShown();
			};
		}
		
		@Override public void set(int index, int value) {}
		@Override public int getCount() { return MachineMenu.DATA_COUNT; }
	};
	
	@Override
	public Component getDisplayName() 
	{
		return tier == 0 ? getBlockState().getBlock().getName() : asItem(1).getHoverName();
	}
	
	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) 
	{
		return new MachineMenu(machine, id, inventory, this, data);
	}
	
	// Container
	
	@Override public int getContainerSize() { return items.size(); }
	@Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
	@Override public ItemStack getItem(int slot) { return items.get(slot); }
	@Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
	@Override public void clearContent() { items.clear(); }
	
	@Override
	public ItemStack removeItem(int slot, int amount) 
	{
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) setChanged();
		return removed;
	}
	
	@Override
	public void setItem(int slot, ItemStack stack) 
	{
		items.set(slot, stack);
		setChanged();
	}
	
	@Override
	public boolean stillValid(Player player) 
	{
		return level != null && level.getBlockEntity(worldPosition) == this 
				&& player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
	}
	
	// Hoppers and pipes: slot 0 is the input, slot 1 (if any) is the output
	
	@Override
	public int[] getSlotsForFace(Direction side) 
	{
		return switch (items.size()) 
		{
			case 0 -> new int[] {};
			case 1 -> new int[] { 0 };
			default -> new int[] { 0, 1 };
		};
	}
	
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) 
	{
		return slot == 0;
	}
	
	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) 
	{
		return canPlaceItem(slot, stack);
	}
	
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) 
	{
		return slot == 1;
	}
}
