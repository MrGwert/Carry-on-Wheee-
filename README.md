# Carry On: Wheee!

A Forge 1.19.2 addon for Carry On 2.1.2.23.

## Target environment

- Minecraft 1.19.2
- Minecraft Forge 43.x
- Java 17
- Carry On Forge 1.19.2-2.1.2.23

## Controls

Hold left mouse button while Carry On is holding a mob or player; release to launch. Charge duration and launch speed are calculated by the server. Normal block mining is suppressed while this charge input is active.

The mob's initial velocity follows the full three-dimensional view direction, including looking up or down.

## Default gameplay settings

- Launch speed: 2–100 blocks per second.
- Full charge: 0.6 seconds.
- Minimum press: 0.15 seconds.
- Mob impact damage: 3.0 at 50% charge or above; mob-to-mob impacts also push the struck mob away.
- Player air-control multiplier: 0.15.
- Item use and elytra remain available while flying.
- Vanilla gravity, collisions and fall damage remain active.

## Default client settings

New client config files are generated automatically by Forge using these defaults.

### Charge indicator

```toml
[chargeIndicator]
enabled = true
segments = 5
xOffset = 0
yOffsetFromBottom = 50
width = 31
height = 14
```

Position uses GUI-scaled pixels:
- `xOffset = 0` centres the indicator horizontally. Positive values move it right; negative values move it left.
- `yOffsetFromBottom = 50` places its centre 50 GUI pixels above the bottom edge.
- `width = 31` and `height = 14` set the indicator dimensions in GUI pixels.

### Mob shake

```toml
[mobShake]
enabled = true
strength = 1.0
frequency = 3.0
amplitude = 1.0
```

### Launch sound

```toml
[sound]
enableLaunchSound = true
```

Launch sound is controlled locally by each client.

## Configuration files

Gameplay and physics settings are in `config/carryon_wheee.toml` inside the active Minecraft instance folder.

Display, mob shake and sound settings are in `config/carryon_wheee-client.toml`.

These values are the defaults for new installations. Existing config files are intentionally preserved: installing an update does not overwrite settings a player has already customized.

## Build

Run `gradle build` with Java 17. GitHub Actions also builds development branches and publishes the resulting JAR as a workflow artifact.
