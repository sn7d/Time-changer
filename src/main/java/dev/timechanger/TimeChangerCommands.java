package dev.timechanger;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/**
 * {@code /ctime}: opens the screen, or changes the settings from chat.
 * Any change to time, moon, freeze or weather also turns the override on.
 */
final class TimeChangerCommands {
	private static final String[] MOON_IDS = {
			"full", "waning_gibbous", "third_quarter", "waning_crescent",
			"new", "waxing_crescent", "first_quarter", "waxing_gibbous"
	};

	private TimeChangerCommands() {
	}

	static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		LiteralArgumentBuilder<FabricClientCommandSource> root = literal("ctime")
				.executes(context -> {
					TimeChangerClient.openScreenNextTick();
					return Command.SINGLE_SUCCESS;
				})
				.then(literal("on").executes(context -> setEnabled(context, true)))
				.then(literal("off").executes(context -> setEnabled(context, false)))
				.then(literal("status").executes(TimeChangerCommands::status))
				.then(literal("reset").executes(TimeChangerCommands::reset))
				.then(literal("freeze")
						.executes(context -> setFrozen(context, !TimeChangerConfig.get().frozen))
						.then(argument("frozen", BoolArgumentType.bool())
								.executes(context -> setFrozen(context, BoolArgumentType.getBool(context, "frozen")))));

		LiteralArgumentBuilder<FabricClientCommandSource> set = literal("set");
		for (TimePreset preset : TimePreset.values()) {
			set.then(literal(preset.id()).executes(context -> setTime(context, preset.ticks())));
		}
		set.then(argument("ticks", IntegerArgumentType.integer(0, TimeChangerConfig.TICKS_PER_DAY - 1))
				.executes(context -> setTime(context, IntegerArgumentType.getInteger(context, "ticks"))));
		root.then(set);

		LiteralArgumentBuilder<FabricClientCommandSource> moon = literal("moon");
		for (int phase = 0; phase < MOON_IDS.length; phase++) {
			int chosen = phase;
			moon.then(literal(MOON_IDS[phase]).executes(context -> setMoon(context, chosen)));
		}
		moon.then(argument("phase", IntegerArgumentType.integer(0, TimeChangerConfig.MOON_PHASES - 1))
				.executes(context -> setMoon(context, IntegerArgumentType.getInteger(context, "phase"))));
		root.then(moon);

		LiteralArgumentBuilder<FabricClientCommandSource> weather = literal("weather");
		for (WeatherMode mode : WeatherMode.values()) {
			weather.then(literal(mode.id()).executes(context -> setWeather(context, mode)));
		}
		root.then(weather);

		dispatcher.register(root);
	}

	private static int setEnabled(CommandContext<FabricClientCommandSource> context, boolean enabled) {
		TimeChangerConfig.get().enabled = enabled;
		return saveAndReply(context, Component.translatable(enabled ? "timechanger.command.on" : "timechanger.command.off"));
	}

	private static int setTime(CommandContext<FabricClientCommandSource> context, int ticks) {
		TimeChangerConfig config = TimeChangerConfig.get();
		config.enabled = true;
		config.setTimeOfDay(ticks);
		return saveAndReply(context, Component.translatable("timechanger.command.time",
				TimeFormat.clock(config.timeOfDay), TimeFormat.period(config.timeOfDay)));
	}

	private static int setFrozen(CommandContext<FabricClientCommandSource> context, boolean frozen) {
		TimeChangerConfig config = TimeChangerConfig.get();
		config.enabled = true;
		config.frozen = frozen;
		return saveAndReply(context, Component.translatable("timechanger.command.freeze", TimeFormat.onOff(frozen)));
	}

	private static int setMoon(CommandContext<FabricClientCommandSource> context, int phase) {
		TimeChangerConfig config = TimeChangerConfig.get();
		config.enabled = true;
		config.setMoonPhase(phase);
		return saveAndReply(context, Component.translatable("timechanger.command.moon", TimeFormat.moon(config.moonPhase)));
	}

	private static int setWeather(CommandContext<FabricClientCommandSource> context, WeatherMode mode) {
		TimeChangerConfig config = TimeChangerConfig.get();
		if (mode != WeatherMode.SERVER) {
			config.enabled = true;
		}
		config.setWeather(mode);
		return saveAndReply(context, Component.translatable("timechanger.command.weather", mode.displayName()));
	}

	private static int reset(CommandContext<FabricClientCommandSource> context) {
		TimeChangerConfig config = TimeChangerConfig.get();
		config.enabled = false;
		config.setWeather(WeatherMode.SERVER);
		return saveAndReply(context, Component.translatable("timechanger.command.reset"));
	}

	private static int status(CommandContext<FabricClientCommandSource> context) {
		TimeChangerConfig config = TimeChangerConfig.get();
		context.getSource().sendFeedback(Component.translatable("timechanger.command.status",
				TimeFormat.onOff(config.enabled),
				TimeFormat.clock(config.timeOfDay), TimeFormat.period(config.timeOfDay),
				TimeFormat.onOff(config.frozen),
				TimeFormat.moon(config.moonPhase),
				config.weatherMode().displayName()));
		return Command.SINGLE_SUCCESS;
	}

	private static int saveAndReply(CommandContext<FabricClientCommandSource> context, Component message) {
		TimeChangerConfig.save();
		context.getSource().sendFeedback(message);
		return Command.SINGLE_SUCCESS;
	}
}
