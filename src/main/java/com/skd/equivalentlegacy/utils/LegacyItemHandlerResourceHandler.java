package com.skd.equivalentlegacy.utils;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter exposing the mod's inventory implementations through the 26.3 {@link ResourceHandler} item capability.
 * In 26.3 the legacy {@code IItemHandler} API was removed, so this now simply delegates to the resource handler.
 */
public final class LegacyItemHandlerResourceHandler implements ResourceHandler<ItemResource> {

	private final ResourceHandler<ItemResource> handler;

	private LegacyItemHandlerResourceHandler(ResourceHandler<ItemResource> handler) {
		this.handler = handler;
	}

	@Nullable
	public static ResourceHandler<ItemResource> of(@Nullable ResourceHandler<ItemResource> handler) {
		return handler == null ? null : new LegacyItemHandlerResourceHandler(handler);
	}

	@Override
	public int size() {
		return handler.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return handler.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return handler.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return handler.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return handler.isValid(index, resource);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return handler.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return handler.extract(index, resource, amount, transaction);
	}
}
