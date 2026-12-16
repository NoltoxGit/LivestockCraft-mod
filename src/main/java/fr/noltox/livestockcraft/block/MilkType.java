package fr.noltox.livestockcraft.block;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Content of a Milk Can, stored in its block state. */
public enum MilkType implements StringRepresentable {
	EMPTY,
	VANILLA,
	COLD,
	WARM;

	private final String id = name().toLowerCase(Locale.ROOT);

	@Override
	public String getSerializedName() {
		return id;
	}
}
