package com.skd.equivalentlegacy.gameObjs.block_entities;

import java.util.ArrayList;
import java.util.List;
import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.api.capabilities.block_entity.IEmcStorage;
import com.skd.equivalentlegacy.api.capabilities.block_entity.IEmcStorage.EmcAction;
import com.skd.equivalentlegacy.gameObjs.EmcPipeBalance;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.Constants;
import com.skd.equivalentlegacy.utils.WorldHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EmcPipeBlockEntity extends EmcBlockEntity {

	@Nullable
	private Direction lastSourceDir;
	private byte disabledFaces;
	private transient boolean healed;

	public EmcPipeBlockEntity(BlockPos pos, BlockState state) {
		super(PEBlockEntityTypes.EMC_PIPE, pos, state, EmcPipeBalance.MAX_STORAGE);
	}

	@Override
	protected boolean canAcceptEmc() {
		return true;
	}

	@Override
	protected boolean canProvideEmc() {
		return true;
	}

	@Override
	public boolean isRelay() {
		return false;
	}

	@Override
	protected long getEmcExtractLimit() {
		return EmcPipeBalance.EXTRACT_LIMIT_PER_TICK;
	}

	@Override
	public long extractEmc(long toExtract, EmcAction action) {
		if (toExtract < 0) {
			return insertEmc(-toExtract, action);
		}
		return 0;
	}

	@Override
	protected void storedEmcChanged() {
		super.storedEmcChanged();
		if (getStoredEmc() == 0) {
			lastSourceDir = null;
		}
	}

	public boolean isFaceDisabled(@NotNull Direction face) {
		return (disabledFaces & (1 << face.ordinal())) != 0;
	}

	public void setFaceDisabled(@NotNull Direction face, boolean disabled) {
		int bit = 1 << face.ordinal();
		if (disabled) {
			disabledFaces |= (byte) bit;
		} else {
			disabledFaces &= (byte) ~bit;
		}
	}

	public EmcPipeFaceMode getFaceMode(@NotNull Direction face) {
		return EmcPipe.getFaceMode(getBlockState(), this, face);
	}

	public IEmcStorage storageForSide(@Nullable Direction side) {
		return side == null ? this : new SideStorage(side);
	}

	public static void tickServer(Level level, BlockPos pos, BlockState state, EmcPipeBlockEntity pipe) {
		if (!pipe.healed) {
			pipe.healed = true;
			BlockState healedState = EmcPipe.refreshFaces(level, pos, state);
			if (healedState != state) {
				level.setBlock(pos, healedState, Block.UPDATE_ALL);
			}
		}
		if (!BalanceHelper.emcEnabled()) {
			return;
		}
		long stored = pipe.getStoredEmc();
		if (stored > 0) {
			pipe.sendToNeighbors(level, pos, stored);
		}
	}

	private void sendToNeighbors(Level level, BlockPos pos, long stored) {
		long toSend = Math.min(getEmcExtractLimit(), stored);
		if (toSend <= 0) {
			return;
		}
		List<IEmcStorage> targets = new ArrayList<>();
		for (Direction dir : Constants.DIRECTIONS) {
			EmcPipeFaceMode mode = getFaceMode(dir);
			if (mode != EmcPipeFaceMode.NORMAL && mode != EmcPipeFaceMode.OUTPUT) {
				continue;
			}
			if (mode == EmcPipeFaceMode.NORMAL && dir == lastSourceDir) {
				continue;
			}
			IEmcStorage neighbor = WorldHelper.getCapability(level, PECapabilities.EMC_STORAGE_CAPABILITY, pos.relative(dir), dir.getOpposite());
			if (neighbor == null || neighbor.insertEmc(1, EmcAction.SIMULATE) <= 0) {
				continue;
			}
			//The capability of a pipe is a per-side wrapper, so look at the block entity itself to apply the fill rule
			if (level.getBlockEntity(pos.relative(dir)) instanceof EmcPipeBlockEntity otherPipe && !hasLowerFill(otherPipe)) {
				continue;
			}
			targets.add(neighbor);
		}
		if (targets.isEmpty()) {
			return;
		}
		long share = toSend / targets.size();
		if (share <= 0) {
			return;
		}
		for (IEmcStorage target : targets) {
			long accepted = target.insertEmc(share, EmcAction.EXECUTE);
			if (accepted > 0) {
				forceExtractEmc(accepted, EmcAction.EXECUTE);
			}
		}
	}

	private boolean hasLowerFill(EmcPipeBlockEntity other) {
		return other.getStoredEmc() * getMaximumEmc() < getStoredEmc() * other.getMaximumEmc();
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		lastSourceDir = input.read("last_source_dir", Direction.CODEC).orElse(null);
		disabledFaces = (byte) input.getIntOr("disabled_faces", 0);
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		if (lastSourceDir != null) {
			output.store("last_source_dir", Direction.CODEC, lastSourceDir);
		}
		output.putInt("disabled_faces", disabledFaces & 0xFF);
	}

	private final class SideStorage implements IEmcStorage {

		private final Direction sourceDir;

		private SideStorage(Direction sourceDir) {
			this.sourceDir = sourceDir;
		}

		@Override
		public long getStoredEmc() {
			return EmcPipeBlockEntity.this.getStoredEmc();
		}

		@Override
		public long getMaximumEmc() {
			return EmcPipeBlockEntity.this.getMaximumEmc();
		}

		@Override
		public long insertEmc(long toAccept, EmcAction action) {
			EmcPipeFaceMode mode = getFaceMode(sourceDir);
			if (mode != EmcPipeFaceMode.NORMAL && mode != EmcPipeFaceMode.INPUT) {
				return 0;
			}
			long accepted = EmcPipeBlockEntity.this.insertEmc(toAccept, action);
			if (accepted > 0 && action.execute() && mode == EmcPipeFaceMode.NORMAL) {
				lastSourceDir = sourceDir;
			}
			return accepted;
		}

		@Override
		public long extractEmc(long toExtract, EmcAction action) {
			return EmcPipeBlockEntity.this.extractEmc(toExtract, action);
		}
	}
}
