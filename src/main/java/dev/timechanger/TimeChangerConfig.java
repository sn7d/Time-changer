package dev.timechanger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

/** The mod's settings, saved to {@code config/timechanger.json}. */
public final class TimeChangerConfig {
	public static final int TICKS_PER_DAY = 24000;
	public static final int MOON_PHASES = 8;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("timechanger.json");

	private static TimeChangerConfig instance = new TimeChangerConfig();

	/** Master switch: when off, the server's time and weather are shown. */
	public boolean enabled = false;
	/** When on, the chosen time stays put; when off, it runs at normal speed. */
	public boolean frozen = true;
	/** Time of day in ticks, 0 to 23999. */
	public int timeOfDay = TimePreset.NOON.ticks();
	/** Moon phase, 0 (full moon) to 7. */
	public int moonPhase = 0;
	public String weather = WeatherMode.SERVER.id();

	public static TimeChangerConfig get() {
		return instance;
	}

	/** Total clock ticks to report: the moon phase picks the day, the time picks the moment in it. */
	public long totalTicks() {
		return (long) moonPhase * TICKS_PER_DAY + timeOfDay;
	}

	public WeatherMode weatherMode() {
		return WeatherMode.byId(weather);
	}

	public void setWeather(WeatherMode mode) {
		weather = mode.id();
	}

	public void setTimeOfDay(int ticks) {
		timeOfDay = Math.floorMod(ticks, TICKS_PER_DAY);
	}

	public void setMoonPhase(int phase) {
		moonPhase = Math.floorMod(phase, MOON_PHASES);
	}

	/** Moves time on by one tick, rolling over into the next day and moon phase. */
	public void advance() {
		timeOfDay++;
		if (timeOfDay >= TICKS_PER_DAY) {
			timeOfDay = 0;
			setMoonPhase(moonPhase + 1);
		}
	}

	private void sanitize() {
		setTimeOfDay(timeOfDay);
		setMoonPhase(moonPhase);
		weather = weatherMode().id();
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			instance = new TimeChangerConfig();
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(FILE)) {
			TimeChangerConfig loaded = GSON.fromJson(reader, TimeChangerConfig.class);
			instance = loaded != null ? loaded : new TimeChangerConfig();
		} catch (IOException | JsonParseException e) {
			TimeChangerClient.LOGGER.warn("Could not read {}, using defaults", FILE, e);
			instance = new TimeChangerConfig();
		}
		instance.sanitize();
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			TimeChangerClient.LOGGER.warn("Could not save {}", FILE, e);
		}
	}
}
