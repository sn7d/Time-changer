package dev.timechanger;

import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.Level;

import dev.timechanger.gui.TimeChangerScreen;

public final class TimeChangerClient implements ClientModInitializer {
	public static final String MOD_ID = "timechanger";
	public static final Logger LOGGER = LoggerFactory.getLogger("Time Changer");

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	private static KeyMapping openKey;
	private static boolean openScreenNextTick;

	@Override
	public void onInitializeClient() {
		TimeChangerConfig.load();

		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.timechanger.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, CATEGORY));

		ClientCommandRegistrationCallback.EVENT.register(
				(dispatcher, buildContext) -> TimeChangerCommands.register(dispatcher));

		ClientTickEvents.END_CLIENT_TICK.register(TimeChangerClient::onEndTick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> TimeChangerConfig.save());
	}

	private static void onEndTick(Minecraft client) {
		if (openScreenNextTick) {
			// Opened from a command: wait a tick so closing the chat box doesn't close this screen too.
			openScreenNextTick = false;
			client.gui.setScreen(new TimeChangerScreen(null));
		}

		while (openKey.consumeClick()) {
			if (client.gui.screen() == null) {
				client.gui.setScreen(new TimeChangerScreen(null));
			}
		}

		TimeChangerConfig config = TimeChangerConfig.get();
		if (config.enabled && !config.frozen && client.level != null && !client.isPaused()) {
			config.advance();
		}
	}

	public static void openScreenNextTick() {
		openScreenNextTick = true;
	}

	/**
	 * Whether the given clock's time should be replaced. Only the clock that drives the
	 * current dimension's day (the overworld clock in the overworld) is changed.
	 */
	public static boolean overridesClock(Holder<WorldClock> clock) {
		if (!TimeChangerConfig.get().enabled) {
			return false;
		}
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return false;
		}
		return level.dimensionType().defaultClock()
				.flatMap(Holder::unwrapKey)
				.map(key -> clock.is(key))
				.orElse(false);
	}

	/** The weather override for this level, or {@code null} to leave it alone. */
	public static WeatherMode weatherOverride(Level level) {
		TimeChangerConfig config = TimeChangerConfig.get();
		if (!config.enabled || !(level instanceof ClientLevel)) {
			return null;
		}
		WeatherMode mode = config.weatherMode();
		return mode == WeatherMode.SERVER ? null : mode;
	}
}
