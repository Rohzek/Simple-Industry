package com.gmail.rohzek.simpleindustry.blocks;

import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blockentities.SIBlockEntities;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if >=1.21.2 {
/*import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;
//? if <1.21.5
import net.minecraft.world.Containers;

public abstract class MachineBlock extends Block implements EntityBlock
{
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	
	public final MachineType type;
	
	protected MachineBlock(Properties properties, MachineType type) 
	{
		super(properties);
		this.type = type;
	}
	
	//? if >=1.21.2 {
	/*public abstract EnumProperty<Direction> facing();
	*///?} else {
	public abstract DirectionProperty facing();
	//?}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) 
	{
		Direction direction = facing() == BlockStateProperties.FACING ? context.getNearestLookingDirection() : context.getHorizontalDirection();
		return defaultBlockState().setValue(facing(), direction.getOpposite());
	}
	
	/** The dropped item carries the machine's tier and stored FE. */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) 
	{
		List<ItemStack> drops = super.getDrops(state, params);
		if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MachineBlockEntity machine)) return drops;
		return drops.stream().map(drop -> drop.is(asItem()) ? machine.asItem(drop.getCount()) : drop).toList();
	}
	
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) 
	{
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MachineBlockEntity machine) machine.readItem(stack);
	}
	
	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) 
	{
		return state.setValue(facing(), rotation.rotate(state.getValue(facing())));
	}
	
	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) 
	{
		return state.setValue(facing(), mirror.mirror(state.getValue(facing())));
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) 
	{
		return SIBlockEntities.create(type, pos, state);
	}
	
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) 
	{
		if (level.isClientSide()) return null;
		return (tickLevel, pos, tickState, blockEntity) -> {
			if (blockEntity instanceof MachineBlockEntity machine) machine.serverTick();
		};
	}
	
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) 
	{
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MachineBlockEntity machine) 
		{
			player.openMenu(machine);
		}
		return InteractionResult.SUCCESS;
	}
	
	//? if <1.21.5 {
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) 
	{
		Containers.dropContentsOnDestroy(state, newState, level, pos);
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	//?}
	
	/** A machine whose front faces one of the four horizontal directions. */
	public static class Horizontal extends MachineBlock 
	{
		public Horizontal(Properties properties, MachineType type) 
		{
			super(properties, type);
			registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(LIT, false));
		}
		
		@Override
		//? if >=1.21.2 {
		/*public EnumProperty<Direction> facing() 
		*///?} else {
		public DirectionProperty facing() 
		//?}
		{
			return BlockStateProperties.HORIZONTAL_FACING;
		}
		
		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) 
		{
			builder.add(BlockStateProperties.HORIZONTAL_FACING, LIT);
		}
	}
	
	/** A machine that can face any direction, used for the battery's output side. */
	public static class Directional extends MachineBlock 
	{
		public Directional(Properties properties, MachineType type) 
		{
			super(properties, type);
			registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.NORTH));
		}
		
		@Override
		//? if >=1.21.2 {
		/*public EnumProperty<Direction> facing() 
		*///?} else {
		public DirectionProperty facing() 
		//?}
		{
			return BlockStateProperties.FACING;
		}
		
		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) 
		{
			builder.add(BlockStateProperties.FACING);
		}
	}
}
