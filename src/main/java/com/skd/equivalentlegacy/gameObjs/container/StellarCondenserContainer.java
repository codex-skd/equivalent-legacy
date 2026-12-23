package com.skd.equivalentlegacy.gameObjs.container;

import java.util.UUID;
import com.skd.equivalentlegacy.gameObjs.StellarCondenserBalance;
import com.skd.equivalentlegacy.gameObjs.block_entities.StellarCondenserBlockEntity;
import com.skd.equivalentlegacy.gameObjs.registration.impl.ContainerTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEContainerTypes;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class StellarCondenserContainer extends PEContainer {

	public final StellarCondenserBlockEntity condenser;
	public final BoxedLong emc = new BoxedLong();
	public final BoxedLong emcThisMinute = new BoxedLong();
	public final BoxedLong softCapPerMinute = new BoxedLong();
	public final BoxedLong ownerMost = new BoxedLong();
	public final BoxedLong ownerLeast = new BoxedLong();

	public StellarCondenserContainer(int windowId, Inventory playerInv, StellarCondenserBlockEntity condenser) {
		this(PEContainerTypes.STELLAR_CONDENSER_CONTAINER, windowId, playerInv, condenser);
	}

	protected StellarCondenserContainer(ContainerTypeRegistryObject<? extends StellarCondenserContainer> type, int windowId, Inventory playerInv,
			StellarCondenserBlockEntity condenser) {
		super(type, windowId, playerInv);
		this.longFields.add(emc);
		this.longFields.add(emcThisMinute);
		this.longFields.add(softCapPerMinute);
		this.longFields.add(ownerMost);
		this.longFields.add(ownerLeast);
		this.condenser = condenser;
	}

	@Override
	protected void broadcastPE(boolean all) {
		emc.set(condenser.getStoredEmc());
		emcThisMinute.set(condenser.getEmcThisMinute());
		long softCap = BalanceHelper.enabled() ? BalanceHelper.stellarCondenserSoftCapPerMinute() : StellarCondenserBalance.SOFT_CAP_PER_MINUTE;
		softCapPerMinute.set(softCap);
		UUID owner = condenser.getOwner();
		ownerMost.set(owner == null ? 0 : owner.getMostSignificantBits());
		ownerLeast.set(owner == null ? 0 : owner.getLeastSignificantBits());
		super.broadcastPE(all);
	}

	@Override
	public boolean stillValid(@NotNull Player player) {
		return Container.stillValidBlockEntity(condenser, player);
	}
}
