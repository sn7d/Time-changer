package dev.timechanger;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** Named times of day, in ticks (0 = 06:00, 6000 = 12:00, 12000 = 18:00, 18000 = 00:00). */
public enum TimePreset {
	SUNRISE(0),
	DAY(1000),
	NOON(6000),
	SUNSET(12000),
	NIGHT(13000),
	MIDNIGHT(18000);

	private final int ticks;

	TimePreset(int ticks) {
		this.ticks = ticks;
	}

	public int ticks() {
		return ticks;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public Component displayName() {
		return Component.translatable("timechanger.preset." + id());
	}
}
