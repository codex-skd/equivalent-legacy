package com.skd.equivalentlegacy.gameObjs.container;

import java.util.UUID;
import com.skd.equivalentlegacy.gameObjs.block_entities.EntropySinkBlockEntity;
import com.skd.equivalentlegacy.gameObjs.container.slots.ValidatedSlot;
import com.skd.equivalentlegacy.gameObjs.registration.impl.ContainerTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEContainerTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class EntropySinkContainer extends PEContainer {

	public final EntropySinkBlockEntity sink;
	public final BoxedLong emc = new BoxedLong();
	public final BoxedLong burnRate = new BoxedLong();
	public final BoxedLong ownerMost = new BoxedLong();
	public final BoxedLong ownerLeast = new BoxedLong();

	public EntropySinkContainer(int windowId, Inventory playerInv, EntropySinkBlockEntity sink) {
		this(PEContainerTypes.ENTROPY_SINK_CONTAINER, windowId, playerInv, sink);
	}

	protected EntropySinkContainer(ContainerTypeRegistryObject<? extends EntropySinkContainer> type, int windowId, Inventory playerInv, EntropySinkBlockEntity sink) {
		super(type, windowId, playerInv);
		this.longFields.add(emc);
		this.longFields.add(burnRate);
		this.longFields.add(ownerMost);
		this.longFields.add(ownerLeast);
		this.sink = sink;
		initSlots();
	}

	void initSlots() {
		ResourceHandler<ItemResource> inventory = sink.getInventory();
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				this.addSlot(new ValidatedSlot(inventory, row * 3 + col, 26 + col * 18, 20 + row * 18, EntropySinkBlockEntity::canBurn));
			}
		}
		addPlayerInventory(8, 95);
	}

	@Override
	protected void broadcastPE(boolean all) {
		emc.set(sink.getStoredEmc());
		burnRate.set(sink.getRecentBurnRate());
		UUID owner = sink.getOwner();
		ownerMost.set(owner == null ? 0 : owner.getMostSignificantBits());
		ownerLeast.set(owner == null ? 0 : owner.getLeastSignificantBits());
		super.broadcastPE(all);
	}

	@Override
	public boolean stillValid(@NotNull Player player) {
		return Container.stillValidBlockEntity(sink, player);
	}
}
