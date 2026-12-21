# Darker Sky (Ornithe 1.8.9)

A client-side Ornithe (Fabric) mod that darkens the sky. Targets Minecraft **1.8.9** using **Ornithe** (Fabric Loader + Feather gen2 mappings).

## How it works

The sky colors are darkened in Java (via Mixins). In vanilla 1.8.9 the sky is made up of two colors:

| Target | What is darkened | Mixin |
|---|---|---|
| Sky dome (upper sky) | the `Vec3d` returned by `ClientWorld#getSkyColor` inside `WorldRenderer#renderSky` | `WorldRendererMixin` |
| Bright horizon band / distant haze | `fogRed / fogGreen / fogBlue` and `GlStateManager.clearColor` in `GameRenderer#setupClearColor` | `GameRendererMixin` |

The key insight is that the **fog color is also the framebuffer clear color** (`GameRenderer#setupClearColor` sets both the `fogRed / fogGreen / fogBlue` fields used by `setupFog` and `GlStateManager.clearColor`). Darkening them together keeps the sky uniformly darker from zenith to horizon.

- The sky dome and the fog color are darkened by the same factor, so the sky is uniformly darker from zenith to horizon.
- Nearby blocks, entities, and light sources (torches, etc.) are not affected.
- Stars, the sun, and the moon are drawn separately and are not darkened, so they become relatively more visible.
- `GameRendererMixin` only applies to natural (Overworld) dimensions outside water and lava, so underwater, lava, Nether, and End fog colors are left untouched.

## Adjusting the darkness (in-game)

Type **`/darkersky`** in chat (Tab completion supported via `ChatScreenMixin`) to open the settings screen. Use the slider (or Left/Right arrow keys, Shift for 5% steps) to set the "Sky Brightness" from 0% to 100%; changes are applied to the sky **instantly** as you drag. When you close the screen any changed value is saved to a config file and restored on the next launch.

- The command does not use OSL (Ornithe Standard Libraries); `ScreenMixin` intercepts chat submission to implement it (**OSL not required**).
- Config file: `<game directory>/config/darker-sky.properties` (a single line, `darkness=0.5`)
- Factor meaning: `1.0` = vanilla / `0.5` = half brightness / `0.0` = fully black
- The default is `DarkerSky.DEFAULT_DARKNESS` (`0.5`).

### Mod Menu (Ornithe)

If [Mod Menu Ornithe](https://modrinth.com/mod/modmenu-ornithe) is installed, click the config button on the **Darker Sky** entry in the mod list to open the same settings screen (closing it returns you to the mod list). This integration is optional (`modCompileOnly`), so the mod works fine without it.

Built against Mod Menu Ornithe **0.5.0+mc1.8.9**.

## Building

```
./gradlew build
```

Output: `build/libs/darker-sky-<version>.jar`
Drop it into the `mods` folder of an Ornithe 1.8.9 installation (with Fabric Loader). **OSL is not required.**

## Running in a dev environment

```
./gradlew runClient
```

## License

CC0-1.0
