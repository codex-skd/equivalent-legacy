package com.skd.equivalentlegacy.utils;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter exposing the mod's fluid implementations through the 26.3 {@link ResourceHandler} fluid capability.
 * In 26.3 the legacy {@code IFluidHandler} API was removed, so this now simply delegates to the resource handler.
 */
public final class LegacyFluidHandlerResourceHandler implements ResourceHandler<FluidResource> {

	private final ResourceHandler<FluidResource> handler;

	private LegacyFluidHandlerResourceHandler(ResourceHandler<FluidResource> handler) {
		this.handler = handler;
	}

	@Nullable
	public static ResourceHandler<FluidResource> of(@Nullable ResourceHandler<FluidResource> handler) {
		return handler == null ? null : new LegacyFluidHandlerResourceHandler(handler);
	}

	@Nullable
	public static ResourceHandler<FluidResource> ofItem(@Nullable ResourceHandler<FluidResource> handler) {
		return of(handler);
	}

	@Override
	public int size() {
		return handler.size();
	}

	@Override
	public FluidResource getResource(int index) {
		return handler.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return handler.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return handler.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return handler.isValid(index, resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return handler.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return handler.extract(index, resource, amount, transaction);
	}
}
