package dev.timechanger.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import dev.timechanger.TimeChangerConfig;
import dev.timechanger.TimeFormat;
import dev.timechanger.TimePreset;
import dev.timechanger.WeatherMode;

/**
 * The settings screen. It doesn't pause the game or blur the world, so the sky can be
 * seen changing while the slider is dragged.
 */
public class TimeChangerScreen extends Screen {
	private static final int FULL_WIDTH = 310;
	private static final int HALF_WIDTH = 152;
	private static final int ROW = 24;
	private static final int BUTTON_HEIGHT = 20;
	private static final int PANEL_PADDING = 10;
	private static final TimePreset[] PRESET_BUTTONS = {
			TimePreset.SUNRISE, TimePreset.NOON, TimePreset.SUNSET, TimePreset.MIDNIGHT
	};

	private final @Nullable Screen parent;
	private final TimeChangerConfig config = TimeChangerConfig.get();
	/** Everything that is greyed out while the override is off. */
	private final List<AbstractWidget> overrideControls = new ArrayList<>();

	private TimeSlider timeSlider;
	private CycleButton<Integer> moonButton;
	private int top;
	private int bottom;

	public TimeChangerScreen(@Nullable Screen parent) {
		super(Component.translatable("timechanger.screen.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		overrideControls.clear();
		int left = width / 2 - FULL_WIDTH / 2;
		top = Math.max(44, height / 2 - 76);
		int y = top;

		CycleButton<Boolean> overrideButton = CycleButton.onOffBuilder(config.enabled)
				.create(left, y, FULL_WIDTH, BUTTON_HEIGHT, Component.translatable("timechanger.screen.override"),
						(button, value) -> {
							config.enabled = value;
							refreshActive();
						});
		overrideButton.setTooltip(Tooltip.create(Component.translatable("timechanger.screen.override.tooltip")));
		addRenderableWidget(overrideButton);
		y += ROW;

		timeSlider = addOverrideControl(new TimeSlider(left, y, FULL_WIDTH, BUTTON_HEIGHT));
		y += ROW;

		int presetWidth = (FULL_WIDTH - 6 * (PRESET_BUTTONS.length - 1)) / PRESET_BUTTONS.length;
		for (int i = 0; i < PRESET_BUTTONS.length; i++) {
			TimePreset preset = PRESET_BUTTONS[i];
			addOverrideControl(Button.builder(preset.displayName(), button -> {
						config.setTimeOfDay(preset.ticks());
						timeSlider.sync();
					})
					.bounds(left + i * (presetWidth + 6), y, presetWidth, BUTTON_HEIGHT)
					.tooltip(Tooltip.create(Component.literal(TimeFormat.clock(preset.ticks()))))
					.build());
		}
		y += ROW;

		moonButton = addOverrideControl(CycleButton.builder(TimeFormat::moon, config.moonPhase)
				.withValues(IntStream.range(0, TimeChangerConfig.MOON_PHASES).boxed().toList())
				.create(left, y, HALF_WIDTH, BUTTON_HEIGHT, Component.translatable("timechanger.screen.moon"),
						(button, value) -> config.setMoonPhase(value)));

		CycleButton<Boolean> freezeButton = addOverrideControl(CycleButton.onOffBuilder(config.frozen)
				.create(left + FULL_WIDTH - HALF_WIDTH, y, HALF_WIDTH, BUTTON_HEIGHT,
						Component.translatable("timechanger.screen.freeze"),
						(button, value) -> config.frozen = value));
		freezeButton.setTooltip(Tooltip.create(Component.translatable("timechanger.screen.freeze.tooltip")));
		y += ROW;

		CycleButton<WeatherMode> weatherButton = addOverrideControl(
				CycleButton.builder(WeatherMode::displayName, config.weatherMode())
						.withValues(WeatherMode.values())
						.create(left, y, FULL_WIDTH, BUTTON_HEIGHT, Component.translatable("timechanger.screen.weather"),
								(button, value) -> config.setWeather(value)));
		weatherButton.setTooltip(Tooltip.create(Component.translatable("timechanger.screen.weather.tooltip")));
		y += ROW + 8;

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
				.bounds(width / 2 - 100, y, 200, BUTTON_HEIGHT)
				.build());
		bottom = y + BUTTON_HEIGHT;

		refreshActive();
	}

	private <T extends AbstractWidget> T addOverrideControl(T widget) {
		overrideControls.add(widget);
		return addRenderableWidget(widget);
	}

	private void refreshActive() {
		for (AbstractWidget widget : overrideControls) {
			widget.active = config.enabled;
		}
	}

	@Override
	public void tick() {
		// While time is running, keep the slider and moon button in step with it.
		if (config.enabled && !config.frozen && !timeSlider.isDragging()) {
			timeSlider.sync();
			if (moonButton.getValue() != config.moonPhase) {
				moonButton.setValue(config.moonPhase);
			}
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		// A see-through panel instead of the usual blur, so the sky stays visible.
		int left = width / 2 - FULL_WIDTH / 2 - PANEL_PADDING;
		int right = width / 2 + FULL_WIDTH / 2 + PANEL_PADDING;
		graphics.fill(left, top - 36, right, bottom + PANEL_PADDING, 0x90000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, title, width / 2, top - 28, 0xFFFFFFFF);
		graphics.centeredText(font, Component.translatable("timechanger.screen.subtitle"), width / 2, top - 15, 0xFFA0A0A0);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		TimeChangerConfig.save();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	/** Slider across one whole day; the label shows a 24-hour clock and the part of the day. */
	private final class TimeSlider extends AbstractSliderButton {
		private boolean dragging;

		TimeSlider(int x, int y, int width, int height) {
			super(x, y, width, height, Component.empty(), toSliderValue(config.timeOfDay));
			updateMessage();
		}

		private static double toSliderValue(int timeOfDay) {
			return timeOfDay / (double) TimeChangerConfig.TICKS_PER_DAY;
		}

		boolean isDragging() {
			return dragging;
		}

		void sync() {
			value = toSliderValue(config.timeOfDay);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.translatable("timechanger.screen.time",
					TimeFormat.clock(config.timeOfDay), TimeFormat.period(config.timeOfDay)));
		}

		@Override
		protected void applyValue() {
			int ticks = (int) Math.round(value * TimeChangerConfig.TICKS_PER_DAY);
			config.setTimeOfDay(Math.min(ticks, TimeChangerConfig.TICKS_PER_DAY - 1));
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			dragging = true;
			super.onClick(event, doubleClick);
		}

		@Override
		public void onRelease(MouseButtonEvent event) {
			dragging = false;
			super.onRelease(event);
		}
	}
}
