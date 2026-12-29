package com.gmail.rohzek.simpleindustry.items;

import com.gmail.rohzek.simpleindustry.blocks.CableBlock;
import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Right-click a side to turn a machine to face it. Sneak and right-click to pick a block up. */
public class WrenchItem extends Item
{
	public WrenchItem(Properties properties) 
	{
		super(properties);
	}
	
	// "First" so that it runs before the machine opens its screen
	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) 
	{
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		Player player = context.getPlayer();
		
		if (!(state.getBlock() instanceof MachineBlock || state.getBlock() instanceof CableBlock)) return InteractionResult.PASS;
		
		if (level instanceof ServerLevel server) 
		{
			if (player != null && player.isShiftKeyDown()) pickUp(server, pos, state, player);
			else turn(server, pos, state, context.getClickedFace());
		}
		return InteractionResult.SUCCESS;
	}
	
	public static void turn(ServerLevel level, BlockPos pos, BlockState state, Direction face) 
	{
		if (state.getBlock() instanceof MachineBlock machine && machine.facing().getPossibleValues().contains(face)) 
		{
			level.setBlock(pos, state.setValue(machine.facing(), face), 3);
		}
	}
	
	private static void pickUp(ServerLevel level, BlockPos pos, BlockState state, Player player) 
	{
		var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos));
		level.removeBlock(pos, false);
		for (ItemStack drop : drops) 
		{
			if (!player.getInventory().add(drop) && !drop.isEmpty()) Block.popResource(level, pos, drop);
		}
	}
}
