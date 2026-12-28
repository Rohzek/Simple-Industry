package com.gmail.rohzek.simpleindustry.blocks;

import java.util.EnumMap;
import java.util.Map;

import com.gmail.rohzek.simpleindustry.energy.Power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=1.21.2 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}

/** A wire. It joins other wires and anything that offers an FE capability. */
public class CableBlock extends Block
{
	public static final Map<Direction, BooleanProperty> SIDES = new EnumMap<>(Map.of(
			Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH,
			Direction.EAST, BlockStateProperties.EAST, Direction.WEST, BlockStateProperties.WEST,
			Direction.UP, BlockStateProperties.UP, Direction.DOWN, BlockStateProperties.DOWN));
	
	public CableBlock(Properties properties) 
	{
		super(properties);
		BlockState state = stateDefinition.any();
		for (BooleanProperty side : SIDES.values()) state = state.setValue(side, false);
		registerDefaultState(state);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) 
	{
		SIDES.values().forEach(builder::add);
	}
	
	private boolean connects(BlockGetter level, BlockPos pos, Direction direction) 
	{
		BlockPos neighbor = pos.relative(direction);
		if (level.getBlockState(neighbor).getBlock() instanceof CableBlock) return true;
		return level instanceof Level world && Power.hasEnergy(world, neighbor, direction.getOpposite());
	}
	
	public BlockState connected(BlockGetter level, BlockPos pos) 
	{
		BlockState state = defaultBlockState();
		for (Direction direction : Direction.values()) 
		{
			state = state.setValue(SIDES.get(direction), connects(level, pos, direction));
		}
		return state;
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) 
	{
		return connected(context.getLevel(), context.getClickedPos());
	}
	
	//? if >=1.21.2 {
	/*@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) 
	{
		return state.setValue(SIDES.get(direction), connects(level, pos, direction));
	}
	*///?} else {
	@Override
	protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) 
	{
		return state.setValue(SIDES.get(direction), connects(level, pos, direction));
	}
	//?}
	
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) 
	{
		VoxelShape shape = Block.box(6, 6, 6, 10, 10, 10);
		if (state.getValue(BlockStateProperties.NORTH)) shape = Shapes.or(shape, Block.box(6, 6, 0, 10, 10, 6));
		if (state.getValue(BlockStateProperties.SOUTH)) shape = Shapes.or(shape, Block.box(6, 6, 10, 10, 10, 16));
		if (state.getValue(BlockStateProperties.WEST)) shape = Shapes.or(shape, Block.box(0, 6, 6, 6, 10, 10));
		if (state.getValue(BlockStateProperties.EAST)) shape = Shapes.or(shape, Block.box(10, 6, 6, 16, 10, 10));
		if (state.getValue(BlockStateProperties.DOWN)) shape = Shapes.or(shape, Block.box(6, 0, 6, 10, 6, 10));
		if (state.getValue(BlockStateProperties.UP)) shape = Shapes.or(shape, Block.box(6, 10, 6, 10, 16, 10));
		return shape;
	}
}
