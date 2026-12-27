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

## Defaults

- Launch speed: 2–10 blocks per second.
- Full charge: 1.5 seconds.
- Minimum press: 0.15 seconds.
- HUD: five stepped vertical bars. Default dimensions are 50 × 21 GUI pixels.
- Physics: vanilla gravity, collisions and fall damage.
- Launch sound: vanilla `minecraft:entity.item.pickup`, played locally according to each client's sound preference.
- Mob shake becomes faster and stronger while charging, with independent client multipliers.
- Mob impact damage: 4.0 damage at 50% charge or above; mob-to-mob impacts also push the struck mob away.
- Player air-control multiplier: 0.15; vanilla elytra control remains available.

## Client configuration

All local display, shake and sound settings are in `config/carryon_wheee-client.toml`.

### Charge indicator

```toml
[chargeIndicator]
enabled = true
segments = 5
xOffset = 0
yOffsetFromBottom = 64
width = 50
height = 21
```

Position uses GUI-scaled pixels:
- `xOffset = 0` centres the indicator horizontally. Positive values move it right; negative values move it left.
- `yOffsetFromBottom = 64` places its centre 64 GUI pixels above the bottom edge. Increase it to move the indicator higher.
- `width` and `height` independently set its displayed dimensions in GUI pixels.
- `segments` selects 1 to 5 bars.

### Mob shake

```toml
[mobShake]
enabled = true
strength = 1.0
frequency = 1.0
amplitude = 1.0
```

All four settings controlling the carried mob's charge shake are grouped together. `strength`, `frequency`, and `amplitude` accept values from `0.0` to `5.0`.

### Launch sound

```toml
[sound]
enableLaunchSound = true
```

The sound preference is local to each client. Disabling it silences the launch sound only for that player.

## Server/shared configuration

Gameplay and physics settings are in `config/carryon_wheee.toml` inside the active Minecraft instance folder.

## Build

Run `gradle build` with Java 17. GitHub Actions also builds development branches and publishes the resulting JAR as a workflow artifact.
