package dev.timechanger;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** The weather the player sees while the override is on. */
public enum WeatherMode {
	/** Leave the weather as the server sends it. */
	SERVER(-1F, -1F),
	CLEAR(0F, 0F),
	RAIN(1F, 0F),
	THUNDER(1F, 1F);

	private final float rainLevel;
	private final float thunderLevel;

	WeatherMode(float rainLevel, float thunderLevel) {
		this.rainLevel = rainLevel;
		this.thunderLevel = thunderLevel;
	}

	public float rainLevel() {
		return rainLevel;
	}

	public float thunderLevel() {
		return thunderLevel;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public Component displayName() {
		return Component.translatable("timechanger.weather." + id());
	}

	public static WeatherMode byId(String id) {
		for (WeatherMode mode : values()) {
			if (mode.id().equalsIgnoreCase(id)) {
				return mode;
			}
		}
		return SERVER;
	}
}
