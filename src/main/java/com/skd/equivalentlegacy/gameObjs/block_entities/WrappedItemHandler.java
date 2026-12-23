package com.skd.equivalentlegacy.gameObjs.block_entities;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * ResourceHandler implementation for exposure to the public. Useful when you want the resource handler itself to have full in/out access internally but restricted
 * access in public
 */
public class WrappedItemHandler implements ResourceHandler<ItemResource> {

	private final ResourceHandler<ItemResource> compose;
	private final WriteMode mode;

	public WrappedItemHandler(ResourceHandler<ItemResource> compose, WriteMode mode) {
		this.compose = compose;
		this.mode = mode;
	}

	@Override
	public int size() {
		return compose.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return compose.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return compose.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return compose.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return compose.isValid(index, resource);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (mode == WriteMode.IN || mode == WriteMode.IN_OUT) {
			return compose.insert(index, resource, amount, transaction);
		}
		return 0;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (mode == WriteMode.OUT || mode == WriteMode.IN_OUT) {
			return compose.extract(index, resource, amount, transaction);
		}
		return 0;
	}

	public enum WriteMode {
		IN,
		OUT,
		IN_OUT,
		NONE
	}
}
