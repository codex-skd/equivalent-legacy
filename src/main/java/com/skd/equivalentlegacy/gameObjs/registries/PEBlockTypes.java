package com.skd.equivalentlegacy.gameObjs.registries;

import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockTypeDeferredRegister;

/**
 * Block codecs were removed in Minecraft 26.3 (the block type registry no longer exists), so this class is
 * intentionally empty apart from the register holder kept for compatibility.
 */
public class PEBlockTypes {

	private PEBlockTypes() {
	}

	public static final BlockTypeDeferredRegister BLOCK_TYPES = new BlockTypeDeferredRegister("equivalent_legacy");
}
