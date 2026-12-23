package com.skd.equivalentlegacy.gameObjs.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import com.skd.equivalentlegacy.ELCore;
import com.skd.equivalentlegacy.gameObjs.registration.PEDeferredHolder;
import com.skd.equivalentlegacy.gameObjs.registration.PEDeferredRegister;
import com.skd.equivalentlegacy.impl.capability.AlchBagImpl.AlchemicalBagAttachment;
import com.skd.equivalentlegacy.impl.capability.KnowledgeImpl.KnowledgeAttachment;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class PEAttachmentTypes {

	private PEAttachmentTypes() {
	}

	public static final PEDeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = new PEDeferredRegister<>(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ELCore.MODID);

	public static final PEDeferredHolder<AttachmentType<?>, AttachmentType<AlchemicalBagAttachment>> ALCHEMICAL_BAGS = ATTACHMENT_TYPES.register("alchemical_bags",
			() -> AttachmentType.builder(AlchemicalBagAttachment::new)
					.serialize(AlchemicalBagAttachment.MAP_CODEC)
					.copyHandler(AlchemicalBagAttachment::copy)
					.copyOnDeath()
					.build()
	);

	public static final PEDeferredHolder<AttachmentType<?>, AttachmentType<KnowledgeAttachment>> KNOWLEDGE = ATTACHMENT_TYPES.register("knowledge",
			() -> AttachmentType.builder(KnowledgeAttachment::new)
					.serialize(KnowledgeAttachment.MAP_CODEC)
					.copyHandler(KnowledgeAttachment::copy)
					.copyOnDeath()
					.build()
	);

	public static final PEDeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> GEM_ARMOR_STATE = ATTACHMENT_TYPES.register("gem_armor_state",
			() -> AttachmentType.builder(holder -> false)
					.serialize(Codec.BOOL.fieldOf("enabled"))
					.copyHandler((attachment, holder, provider) -> attachment ? true : null)
					.copyOnDeath()
					.build()
	);

	public static <HANDLER extends ItemStacksResourceHandler> HANDLER copyHandler(ResourceHandler<ItemResource> handler, Int2ObjectFunction<HANDLER> handlerCreator) {
		int slots = handler.size();
		HANDLER handlerCopy = handlerCreator.get(slots);
		for (int i = 0; i < slots; i++) {
			ItemStack stack = ItemUtil.getStack(handler, i);
			if (!stack.isEmpty()) {
				handlerCopy.set(i, ItemResource.of(stack), stack.getCount());
			}
		}
		return handlerCopy;
	}
}