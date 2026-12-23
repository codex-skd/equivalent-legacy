package com.skd.equivalentlegacy.impl.capability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import com.skd.equivalentlegacy.ELCore;
import com.skd.equivalentlegacy.api.capabilities.IAlchBagProvider;
import com.skd.equivalentlegacy.gameObjs.registries.PEAttachmentTypes;
import com.skd.equivalentlegacy.impl.codec.PECodecHelper;
import com.skd.equivalentlegacy.network.PEStreamCodecs;
import com.skd.equivalentlegacy.network.packets.to_client.alch_bag.SyncAllBagDataPKT;
import com.skd.equivalentlegacy.network.packets.to_client.alch_bag.SyncBagsDataPKT;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AlchBagImpl implements IAlchBagProvider {

	private final Player player;

	public AlchBagImpl(Player player) {
		this.player = player;
	}

	private AlchemicalBagAttachment attachment() {
		return this.player.getData(PEAttachmentTypes.ALCHEMICAL_BAGS);
	}

	@NotNull
	@Override
	public ResourceHandler<ItemResource> getBag(@NotNull DyeColor color) {
		return attachment().getBag(color);
	}

	@Override
	public void sync(@NotNull ServerPlayer player, @NotNull Set<DyeColor> colors) {
		if (!colors.isEmpty()) {
			AlchemicalBagAttachment attachment = attachment();
			Map<DyeColor, ItemStacksResourceHandler> handlers = new EnumMap<>(DyeColor.class);
			for (DyeColor color : colors) {
				handlers.put(color, attachment.getBag(color));
			}
			PacketDistributor.sendToPlayer(player, new SyncBagsDataPKT(handlers));
		}
	}

	@Override
	public void syncAllBags(@NotNull ServerPlayer player) {
		PacketDistributor.sendToPlayer(player, new SyncAllBagDataPKT(attachment()));
	}

	public static class AlchemicalBagAttachment {

		private static final int BAG_SIZE = 104;
		public static final MapCodec<AlchemicalBagAttachment> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.unboundedMap(DyeColor.CODEC, PECodecHelper.MUTABLE_HANDLER_CODEC).fieldOf("inventories")
						.forGetter(attachment -> attachment.inventories)
		).apply(instance, map -> new AlchemicalBagAttachment(map.isEmpty() ? new EnumMap<>(DyeColor.class) : new EnumMap<>(map))));
		public static final Codec<AlchemicalBagAttachment> CODEC = MAP_CODEC.codec();
		public static final StreamCodec<RegistryFriendlyByteBuf, Map<DyeColor, ItemStacksResourceHandler>> MAP_STREAM_CODEC = ByteBufCodecs.map(
				ignored -> new EnumMap<>(DyeColor.class),
				DyeColor.STREAM_CODEC,
				PEStreamCodecs.handlerStreamCodec(BAG_SIZE)
		);
		public static final StreamCodec<RegistryFriendlyByteBuf, AlchemicalBagAttachment> STREAM_CODEC = MAP_STREAM_CODEC.map(
				AlchemicalBagAttachment::new, attachment -> attachment.inventories
		);

		private final Map<DyeColor, ItemStacksResourceHandler> inventories;

		public AlchemicalBagAttachment(@Nullable IAttachmentHolder unused) {
			this(new EnumMap<>(DyeColor.class));
		}

		private AlchemicalBagAttachment(Map<DyeColor, ItemStacksResourceHandler> inventories) {
			this.inventories = inventories;
		}

		@Nullable
		public AlchemicalBagAttachment copy(IAttachmentHolder holder, HolderLookup.Provider registries) {
			AlchemicalBagAttachment copy = new AlchemicalBagAttachment(holder);
			for (Map.Entry<DyeColor, ItemStacksResourceHandler> entry : inventories.entrySet()) {
				copy.inventories.put(entry.getKey(), PEAttachmentTypes.copyHandler(entry.getValue(), ItemStacksResourceHandler::new));
			}
			return copy;
		}

		@NotNull
		public ItemStacksResourceHandler getBag(@NotNull DyeColor color) {
			return inventories.computeIfAbsent(color, c -> new ItemStacksResourceHandler(BAG_SIZE));
		}

		public void updateBags(Map<DyeColor, ItemStacksResourceHandler> handlers) {
			for (Map.Entry<DyeColor, ItemStacksResourceHandler> entry : handlers.entrySet()) {
				DyeColor color = entry.getKey();
				ItemStacksResourceHandler handler = entry.getValue();
				if (handler.size() == BAG_SIZE) {
					inventories.put(color, handler);
				} else {
					ELCore.LOGGER.warn("Received packet for updating {}, but the handler was of the wrong size. Expected: {}, Received: {}", color, BAG_SIZE, handler.size());
				}
			}
		}
	}
}