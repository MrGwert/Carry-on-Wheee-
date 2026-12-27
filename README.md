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
- HUD: five stepped vertical bars, scaled to 50% while preserving their centre and screen position.
- Physics: vanilla gravity, collisions and fall damage.
- Launch sound: vanilla `minecraft:entity.item.pickup`, played locally according to each client's sound preference.
- Mob AI and gravity are restored when flight ends.
- Mob impact damage: 4.0 damage at 50% charge or above; mob-to-mob impacts also push the struck mob away.
- Player air-control multiplier: 0.15; vanilla elytra control remains available.

## Configuration

Server/shared gameplay settings are stored in `config/carryon_wheee.toml` inside the active Minecraft instance folder.

All presentation and local sound settings are in `config/carryon_wheee-client.toml`. This client-only file now contains the complete `[visual]` section, the `[mobShake]` section, and the `[sound]` section:

```toml
[visual]
showChargeIndicator = true
indicatorSegments = 5
indicatorOffset = 10
enableEntitySway = true
entitySwayStrength = 1.0

[mobShake]
frequency = 1.0
amplitude = 1.0

[sound]
enableLaunchSound = true
```

The client controls can be changed independently by each player. In multiplayer, disabling `enableLaunchSound` silences the launch sound only for that client; other players' sound settings are unaffected. Shake multipliers accept values from `0.0` to `5.0`; `1.0` preserves the default. Edit the client file and restart the game to apply changes.

## Build

Run `gradle build` with Java 17. GitHub Actions also builds development branches and publishes the resulting JAR as a workflow artifact.
