package com.skd.equivalentlegacy.gameObjs.block_entities;

import java.util.UUID;
import com.skd.equivalentlegacy.api.capabilities.block_entity.IEmcStorage.EmcAction;
import com.skd.equivalentlegacy.gameObjs.StellarCondenserBalance;
import com.skd.equivalentlegacy.gameObjs.container.StellarCondenserContainer;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.EmcDepositHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Grants death-echo EMC (not from item drops) to the owning player when living entities die nearby.
 * Offline owners buffer EMC in this block until they return or pipes/Klein extract it.
 */
public class StellarCondenserBlockEntity extends EmcBlockEntity implements MenuProvider {

	public static final long MAX_STORAGE = 100_000;

	@Nullable
	private UUID owner;
	private long emcThisMinute;
	private long minuteWindowStartTick = -1;
	private long lastKillTick = Long.MIN_VALUE / 4;
	private long bossReadyAtTick;
	/** Fractional EMC that has not been granted yet because of {@code balance.emc.generationMultiplier}. */
	private double unprocessedGeneration;

	public StellarCondenserBlockEntity(BlockPos pos, BlockState state) {
		this(PEBlockEntityTypes.STELLAR_CONDENSER, pos, state);
	}

	protected StellarCondenserBlockEntity(BlockEntityTypeRegistryObject<? extends StellarCondenserBlockEntity> type,
			BlockPos pos, BlockState state) {
		super(type, pos, state, MAX_STORAGE);
	}

	public void setOwner(@Nullable UUID owner) {
		this.owner = owner;
		setChanged();
	}

	@Nullable
	public UUID getOwner() {
		return owner;
	}

	public long getEmcThisMinute() {
		if (level != null && !level.isClientSide()) {
			resetMinuteWindowIfNeeded(level.getGameTime());
		}
		return emcThisMinute;
	}

	@Override
	protected boolean canAcceptEmc() {
		return false;
	}

	@Override
	protected boolean canProvideEmc() {
		return true;
	}

	@Override
	protected boolean emcAffectsComparators() {
		return true;
	}

	public static void tickServer(Level level, BlockPos pos, BlockState state, StellarCondenserBlockEntity condenser) {
		if (BalanceHelper.emcEnabled()) {
			condenser.tryFlushToOwner(level);
			long stored = condenser.getStoredEmc();
			if (stored > 0) {
				condenser.sendToAllAcceptors(level, pos, stored);
			}
		}
		//EMC economy disabled: keep the buffered EMC and the block state, just stop moving it
		condenser.updateComparators(level, pos);
	}

	private void tryFlushToOwner(Level level) {
		if (owner == null || getStoredEmc() <= 0 || level.getServer() == null) {
			return;
		}
		ServerPlayer player = EmcDepositHelper.findOnlineOwner(level.getServer(), owner);
		if (player == null) {
			return;
		}
		long stored = getStoredEmc();
		long extracted = forceExtractEmc(stored, EmcAction.EXECUTE);
		long deposited = EmcDepositHelper.depositToPlayer(player, extracted);
		if (deposited < extracted) {
			forceInsertEmc(extracted - deposited, EmcAction.EXECUTE);
		}
	}

	/**
	 * Called from {@link com.skd.equivalentlegacy.events.StellarCondenserEvents} on living death.
	 *
	 * @return true if this condenser claimed the kill echo (prevents multi-condenser double-dip)
	 */
	public boolean tryGrantDeathEcho(Level level, LivingEntity dead, long gameTime) {
		if (owner == null || level.isClientSide()) {
			return false;
		}
		if (!BalanceHelper.emcEnabled()) {
			//EMC economy disabled: no death-echo EMC is generated
			return false;
		}
		if (gameTime - lastKillTick < StellarCondenserBalance.KILL_COOLDOWN_TICKS) {
			return false;
		}

		//Legacy (balance disabled) keeps the historical 2048 soft cap; when enabled the helper value is used
		long softCap = BalanceHelper.enabled() ? BalanceHelper.stellarCondenserSoftCapPerMinute() : StellarCondenserBalance.SOFT_CAP_PER_MINUTE;

		boolean boss = isBoss(dead);
		if (boss) {
			if (gameTime < bossReadyAtTick) {
				return false;
			}
		} else {
			resetMinuteWindowIfNeeded(gameTime);
			if (emcThisMinute >= softCap) {
				return false;
			}
		}

		long echo = applyGenerationMultiplier(echoEmcFor(dead));
		if (echo <= 0) {
			setChanged();
			return false;
		}
		if (!boss) {
			long remaining = softCap - emcThisMinute;
			echo = Math.min(echo, remaining);
			if (echo <= 0) {
				return false;
			}
		}

		ServerPlayer player = EmcDepositHelper.findOnlineOwner(level.getServer(), owner);
		long granted;
		if (player != null) {
			granted = EmcDepositHelper.depositToPlayer(player, echo);
		} else {
			granted = forceInsertEmc(echo, EmcAction.EXECUTE);
		}
		if (granted <= 0) {
			return false;
		}

		lastKillTick = gameTime;
		if (boss) {
			bossReadyAtTick = gameTime + StellarCondenserBalance.BOSS_COOLDOWN_TICKS;
		} else {
			emcThisMinute += granted;
		}
		setChanged();
		return true;
	}

	/**
	 * Applies {@code balance.emc.generationMultiplier} to a death echo, carrying the fractional remainder
	 * over to the next payout so whole-EMC storage stays accurate.
	 */
	private long applyGenerationMultiplier(long base) {
		double produced = base * BalanceHelper.emcGenerationMultiplier() + unprocessedGeneration;
		long granted;
		if (produced >= (double) Long.MAX_VALUE) {
			granted = Long.MAX_VALUE;
			unprocessedGeneration = 0;
		} else {
			granted = Math.max(0L, (long) Math.floor(produced));
			unprocessedGeneration = produced - granted;
		}
		return granted;
	}

	private void resetMinuteWindowIfNeeded(long gameTime) {
		if (minuteWindowStartTick < 0 || gameTime - minuteWindowStartTick >= 1_200) {
			minuteWindowStartTick = gameTime;
			emcThisMinute = 0;
		}
	}

	public static boolean isBoss(LivingEntity entity) {
		EntityType<?> type = entity.getType();
		return type == EntityTypes.WITHER || type == EntityTypes.ENDER_DRAGON;
	}

	public static long echoEmcFor(LivingEntity entity) {
		if (isBoss(entity)) {
			return StellarCondenserBalance.BOSS_EMC;
		}
		EntityType<?> type = entity.getType();
		if (type == EntityTypes.ZOMBIE || type == EntityTypes.HUSK || type == EntityTypes.DROWNED || type == EntityTypes.ZOMBIE_VILLAGER) {
			return StellarCondenserBalance.EMC_ZOMBIE;
		}
		if (type == EntityTypes.WITHER_SKELETON) {
			return StellarCondenserBalance.EMC_WITHER_SKELETON;
		}
		if (type == EntityTypes.SKELETON || type == EntityTypes.STRAY || type == EntityTypes.BOGGED || type == EntityTypes.PARCHED) {
			return StellarCondenserBalance.EMC_SKELETON;
		}
		if (type == EntityTypes.CREEPER) {
			return StellarCondenserBalance.EMC_CREEPER;
		}
		if (type == EntityTypes.ENDERMAN) {
			return StellarCondenserBalance.EMC_ENDERMAN;
		}
		if (type == EntityTypes.PIGLIN || type == EntityTypes.PIGLIN_BRUTE) {
			return StellarCondenserBalance.EMC_PIGLIN;
		}
		if (entity instanceof Animal) {
			return StellarCondenserBalance.EMC_DEFAULT_ANIMAL;
		}
		if (entity instanceof Enemy) {
			return StellarCondenserBalance.EMC_DEFAULT_MONSTER;
		}
		return StellarCondenserBalance.EMC_DEFAULT_ANIMAL;
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
		emcThisMinute = input.getLongOr("emc_this_minute", 0);
		minuteWindowStartTick = input.getLongOr("minute_window_start", -1);
		lastKillTick = input.getLongOr("last_kill_tick", Long.MIN_VALUE / 4);
		bossReadyAtTick = input.getLongOr("boss_ready_at", 0);
		unprocessedGeneration = input.getDoubleOr("unprocessed_generation", 0);
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		if (owner != null) {
			output.store("owner", UUIDUtil.CODEC, owner);
		}
		output.putLong("emc_this_minute", emcThisMinute);
		output.putLong("minute_window_start", minuteWindowStartTick);
		output.putLong("last_kill_tick", lastKillTick);
		output.putLong("boss_ready_at", bossReadyAtTick);
		output.putDouble("unprocessed_generation", unprocessedGeneration);
	}

	@NotNull
	@Override
	public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) {
		return new StellarCondenserContainer(windowId, playerInventory, this);
	}

	@NotNull
	@Override
	public Component getDisplayName() {
		return PELang.GUI_STELLAR_CONDENSER.translate();
	}
}
