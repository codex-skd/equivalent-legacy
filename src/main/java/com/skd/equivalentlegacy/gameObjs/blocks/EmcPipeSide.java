package com.skd.equivalentlegacy.gameObjs.blocks;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum EmcPipeSide implements StringRepresentable {
	NONE("none"),
	NORMAL("normal"),
	INPUT("input"),
	OUTPUT("output");

	private final String name;

	EmcPipeSide(String name) {
		this.name = name;
	}

	@NotNull
	@Override
	public String getSerializedName() {
		return name;
	}

	@Override
	public String toString() {
		return getSerializedName();
	}
}
