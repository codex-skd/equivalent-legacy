package com.skd.equivalentlegacy.gameObjs.blocks;

import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.gameObjs.block_entities.EmcPipeBlockEntity;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.Constants;
import com.skd.equivalentlegacy.utils.WorldHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EmcPipe extends Block implements PEEntityBlock<EmcPipeBlockEntity> {

	public static final EnumProperty<EmcPipeSide> NORTH = EnumProperty.create("north", EmcPipeSide.class);
	public static final EnumProperty<EmcPipeSide> EAST = EnumProperty.create("east", EmcPipeSide.class);
	public static final EnumProperty<EmcPipeSide> SOUTH = EnumProperty.create("south", EmcPipeSide.class);
	public static final EnumProperty<EmcPipeSide> WEST = EnumProperty.create("west", EmcPipeSide.class);
	public static final EnumProperty<EmcPipeSide> UP = EnumProperty.create("up", EmcPipeSide.class);
	public static final EnumProperty<EmcPipeSide> DOWN = EnumProperty.create("down", EmcPipeSide.class);

	private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
	private static final VoxelShape[] SHAPES = buildShapes();
	private static final double CORE_MIN = 5.0 / 16.0;
	private static final double CORE_MAX = 11.0 / 16.0;

	public enum EmcPipeFaceMode {
		NORMAL,
		INPUT,
		OUTPUT,
		DISABLED;

		public EmcPipeFaceMode next() {
			return switch (this) {
				case NORMAL -> INPUT;
				case INPUT -> OUTPUT;
				case OUTPUT -> DISABLED;
				case DISABLED -> NORMAL;
			};
		}

		public EmcPipeFaceMode previous() {
			return switch (this) {
				case NORMAL -> DISABLED;
				case INPUT -> NORMAL;
				case OUTPUT -> INPUT;
				case DISABLED -> OUTPUT;
			};
		}

		public static EmcPipeFaceMode fromSide(@Nullable EmcPipeSide side, boolean disabled) {
			if (disabled || side == null || side == EmcPipeSide.NONE) {
				return DISABLED;
			}
			return switch (side) {
				case NONE -> DISABLED;
				case NORMAL -> NORMAL;
				case INPUT -> INPUT;
				case OUTPUT -> OUTPUT;
			};
		}
	}

	public EmcPipe(Properties props) {
		super(props);
		registerDefaultState(getStateDefinition().any()
				.setValue(NORTH, EmcPipeSide.NONE)
				.setValue(EAST, EmcPipeSide.NONE)
				.setValue(SOUTH, EmcPipeSide.NONE)
				.setValue(WEST, EmcPipeSide.NONE)
				.setValue(UP, EmcPipeSide.NONE)
				.setValue(DOWN, EmcPipeSide.NONE));
	}

	@Nullable
	@Override
	public BlockEntityTypeRegistryObject<? extends EmcPipeBlockEntity> getType() {
		return PEBlockEntityTypes.EMC_PIPE;
	}

	private static VoxelShape[] buildShapes() {
		VoxelShape[] shapes = new VoxelShape[1 << Constants.DIRECTIONS.length];
		for (int bits = 0; bits < shapes.length; bits++) {
			VoxelShape shape = CORE;
			for (Direction dir : Constants.DIRECTIONS) {
				if ((bits & (1 << dir.ordinal())) != 0) {
					shape = Shapes.or(shape, arm(dir));
				}
			}
			shapes[bits] = shape;
		}
		return shapes;
	}

	private static VoxelShape arm(Direction dir) {
		return switch (dir) {
			case DOWN -> Block.box(5, 0, 5, 11, 5, 11);
			case UP -> Block.box(5, 11, 5, 11, 16, 11);
			case NORTH -> Block.box(5, 5, 0, 11, 11, 5);
			case SOUTH -> Block.box(5, 5, 11, 11, 11, 16);
			case WEST -> Block.box(0, 5, 5, 5, 11, 11);
			case EAST -> Block.box(11, 5, 5, 16, 11, 11);
		};
	}

	public static EnumProperty<EmcPipeSide> propertyFor(@NotNull Direction dir) {
		return switch (dir) {
			case DOWN -> DOWN;
			case UP -> UP;
			case NORTH -> NORTH;
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			case EAST -> EAST;
		};
	}

	// Picks the clicked arm from the exact hit location: if exactly one axis is outside the core
	// range [5/16, 11/16] while the other two are inside it, that axis gives the arm direction.
	// Otherwise (core click or ambiguity) we fall back to the clicked face.
	public static Direction targetFace(@NotNull Vec3 hitLocation, @NotNull BlockPos pos, @NotNull Direction clickedFace) {
		double x = hitLocation.x - pos.getX();
		double y = hitLocation.y - pos.getY();
		double z = hitLocation.z - pos.getZ();
		boolean xOut = x < CORE_MIN || x > CORE_MAX;
		boolean yOut = y < CORE_MIN || y > CORE_MAX;
		boolean zOut = z < CORE_MIN || z > CORE_MAX;
		if (xOut && !yOut && !zOut) {
			return x < CORE_MIN ? Direction.WEST : Direction.EAST;
		}
		if (yOut && !xOut && !zOut) {
			return y < CORE_MIN ? Direction.DOWN : Direction.UP;
		}
		if (zOut && !xOut && !yOut) {
			return z < CORE_MIN ? Direction.NORTH : Direction.SOUTH;
		}
		return clickedFace;
	}

	private static EmcPipeSide updatedFaceValue(EmcPipeSide current, boolean connectable) {
		if (!connectable) {
			return EmcPipeSide.NONE;
		}
		if (current == EmcPipeSide.INPUT || current == EmcPipeSide.OUTPUT) {
			return current;
		}
		return EmcPipeSide.NORMAL;
	}

	private static boolean isConnected(LevelReader level, BlockPos pos, Direction dir) {
		if (level.getBlockEntity(pos) instanceof EmcPipeBlockEntity pipe && pipe.isFaceDisabled(dir)) {
			return false;
		}
		BlockPos neighborPos = pos.relative(dir);
		if (level.getBlockState(neighborPos).getBlock() instanceof EmcPipe) {
			return true;
		}
		if (level instanceof Level realLevel) {
			return WorldHelper.getCapability(realLevel, PECapabilities.EMC_STORAGE_CAPABILITY, neighborPos, dir.getOpposite()) != null;
		}
		return false;
	}

	public static BlockState refreshFaces(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state) {
		BlockState result = state;
		for (Direction dir : Constants.DIRECTIONS) {
			EmcPipeSide current = result.getValue(propertyFor(dir));
			EmcPipeSide next = updatedFaceValue(current, isConnected(level, pos, dir));
			if (next != current) {
				result = result.setValue(propertyFor(dir), next);
			}
		}
		return result;
	}

	public static EmcPipeFaceMode getFaceMode(@NotNull BlockState state, @Nullable EmcPipeBlockEntity pipe, @NotNull Direction face) {
		boolean disabled = pipe != null && pipe.isFaceDisabled(face);
		return EmcPipeFaceMode.fromSide(state.getValue(propertyFor(face)), disabled);
	}

	public static EmcPipeFaceMode getFaceMode(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face) {
		EmcPipeBlockEntity pipe = level.getBlockEntity(pos) instanceof EmcPipeBlockEntity be ? be : null;
		return getFaceMode(state, pipe, face);
	}

	public static boolean cycleFaceMode(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Direction face, boolean reverse) {
		if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof EmcPipeBlockEntity pipe)) {
			return false;
		}
		boolean wasDisabled = pipe.isFaceDisabled(face);
		EmcPipeSide currentSide = state.getValue(propertyFor(face));
		if (currentSide == EmcPipeSide.NONE && !wasDisabled) {
			return false;
		}
		EmcPipeFaceMode currentMode = EmcPipeFaceMode.fromSide(currentSide, wasDisabled);
		EmcPipeFaceMode nextMode = reverse ? currentMode.previous() : currentMode.next();
		BlockState newState = state;
		if (nextMode == EmcPipeFaceMode.DISABLED) {
			pipe.setFaceDisabled(face, true);
			if (currentSide != EmcPipeSide.NONE) {
				newState = newState.setValue(propertyFor(face), EmcPipeSide.NONE);
			}
		} else {
			if (wasDisabled) {
				pipe.setFaceDisabled(face, false);
			}
			boolean connectable = isConnected(level, pos, face);
			EmcPipeSide targetSide = switch (nextMode) {
				case NORMAL -> updatedFaceValue(EmcPipeSide.NONE, connectable);
				case INPUT -> connectable ? EmcPipeSide.INPUT : EmcPipeSide.NONE;
				case OUTPUT -> connectable ? EmcPipeSide.OUTPUT : EmcPipeSide.NONE;
				case DISABLED -> EmcPipeSide.NONE;
			};
			if (targetSide != currentSide) {
				newState = newState.setValue(propertyFor(face), targetSide);
			}
		}
		if (newState != state) {
			level.setBlock(pos, newState, Block.UPDATE_ALL);
		}
		pipe.setChanged();
		return true;
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = defaultBlockState();
		for (Direction dir : Constants.DIRECTIONS) {
			state = state.setValue(propertyFor(dir), updatedFaceValue(state.getValue(propertyFor(dir)), isConnected(level, pos, dir)));
		}
		return state;
	}

	@NotNull
	@Override
	@Deprecated
	public BlockState updateShape(@NotNull BlockState state, @NotNull LevelReader level, @NotNull ScheduledTickAccess ticks, @NotNull BlockPos currentPos,
			@NotNull Direction facing, @NotNull BlockPos facingPos, @NotNull BlockState facingState, @NotNull RandomSource random) {
		EmcPipeSide current = state.getValue(propertyFor(facing));
		EmcPipeSide next = updatedFaceValue(current, isConnected(level, currentPos, facing));
		return next == current ? state : state.setValue(propertyFor(facing), next);
	}

	@Override
	protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> props) {
		super.createBlockStateDefinition(props);
		props.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	@NotNull
	@Override
	@Deprecated
	public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext ctx) {
		int bits = 0;
		for (Direction dir : Constants.DIRECTIONS) {
			if (state.getValue(propertyFor(dir)) != EmcPipeSide.NONE) {
				bits |= 1 << dir.ordinal();
			}
		}
		return SHAPES[bits];
	}
}
