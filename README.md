# Time Changer

A client-side Fabric mod for **Minecraft 26.2** that changes the time of day, moon phase and weather **you see**. The server's real time is never touched, so it works on any server (including ones without the mod) and other players are unaffected.

## Requirements

- Minecraft 26.2
- Fabric Loader 0.20.1 or newer
- Fabric API
- Java 25
- Optional: Mod Menu 20.0.5 or newer for 26.2, for a config button in the mod list

## Features

- **Time override**: a master on/off switch. When off you see the server's time and weather as normal.
- **Time slider**: drag across the whole day; the label shows a 24-hour clock and the part of the day.
- **Presets**: Sunrise (06:00), Noon (12:00), Sunset (18:00), Midnight (00:00).
- **Moon phase**: pick any of the 8 phases.
- **Freeze time**: on keeps the sun and moon in place; off lets time keep running at normal speed from the point you chose.
- **Weather**: Server (no change), Clear, Rain or Thunder. Visual only, so lightning bolts (sent by the server) won't appear.
- **Saved settings**: everything is stored in `config/timechanger.json` and restored on the next start.

The sky, sun, moon, stars, sky light and fog all follow the chosen time. The override applies to the clock of the dimension you're in (the overworld's day); the Nether has no day cycle, so it isn't affected.

## Opening the screen

- Press **O** (rebind it under Options → Controls → Time Changer).
- Type `/ctime`.
- Click the config button in Mod Menu.

The screen doesn't pause the game or blur the world, so you can watch the sky change as you drag the slider.

## Commands

All commands are client-side. Changing the time, moon, freeze or weather also turns the override on.

| Command | What it does |
| --- | --- |
| `/ctime` | Opens the screen |
| `/ctime on` / `/ctime off` | Turns the override on or off |
| `/ctime set <sunrise\|day\|noon\|sunset\|night\|midnight>` | Jumps to a named time |
| `/ctime set <0-23999>` | Sets the time in ticks (0 = 06:00, 6000 = 12:00, 12000 = 18:00, 18000 = 00:00) |
| `/ctime freeze [true\|false]` | Freezes or unfreezes time (no value toggles it) |
| `/ctime moon <full\|waning_gibbous\|third_quarter\|waning_crescent\|new\|waxing_crescent\|first_quarter\|waxing_gibbous>` | Sets the moon phase (or a number 0-7) |
| `/ctime weather <server\|clear\|rain\|thunder>` | Sets the weather you see |
| `/ctime status` | Shows the current settings |
| `/ctime reset` | Turns the override off and puts the weather back to the server's |

## Download

Get `time-changer-<version>.jar` from the [Releases page](https://github.com/sn7d/time-changer/releases) and put it in your `mods` folder together with Fabric API (Mod Menu is optional).

## Building

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. Building needs Java 25.

## How it works

In 26.2 the day cycle is driven by world clocks and timelines: the sun angle, moon angle and phase, sky colour and sky light are all sampled from the client's clock tick count. The mod hooks `ClientClockManager.getTotalTicks` to report the chosen time for the current dimension's clock, and `Level.getRainLevel` / `getThunderLevel` on the client world for the weather.

Mod Menu support uses Mod Menu's own API (`com.terraformersmc:modmenu`, version set in `gradle.properties`). It is a compile-only dependency, so Mod Menu stays optional: without it the mod works the same, just without the button in the mod list.

## License

[MIT](LICENSE)
