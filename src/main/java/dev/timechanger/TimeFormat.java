package dev.timechanger;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** Turns a time of day in ticks into text for the screen and commands. */
public final class TimeFormat {
	private TimeFormat() {
	}

	/** 24-hour clock, e.g. {@code 12:00} for 6000 ticks. */
	public static String clock(int timeOfDay) {
		int hours = (timeOfDay / 1000 + 6) % 24;
		int minutes = (timeOfDay % 1000) * 60 / 1000;
		return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
	}

	/** The name of the part of the day this time falls in. */
	public static Component period(int timeOfDay) {
		TimePreset preset;
		if (timeOfDay < 1000 || timeOfDay >= 22500) {
			preset = TimePreset.SUNRISE;
		} else if (timeOfDay >= 5000 && timeOfDay < 7000) {
			preset = TimePreset.NOON;
		} else if (timeOfDay < 11500) {
			preset = TimePreset.DAY;
		} else if (timeOfDay < 13500) {
			preset = TimePreset.SUNSET;
		} else if (timeOfDay >= 17000 && timeOfDay < 19000) {
			preset = TimePreset.MIDNIGHT;
		} else {
			preset = TimePreset.NIGHT;
		}
		return preset.displayName();
	}

	public static Component moon(int phase) {
		return Component.translatable("timechanger.moon." + phase);
	}

	public static Component onOff(boolean value) {
		return Component.translatable(value ? "timechanger.on" : "timechanger.off");
	}
}
