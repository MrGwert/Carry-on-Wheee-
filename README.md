# Carry On: Wheee!

A Forge 1.19.2 addon for Carry On 2.1.2.23.

## Development branches

- `feature/mob-launch`: charged launch for carried living entities.
- `feature/player-launch`: launch carried players with limited air control, water-bucket recovery and elytra.
- `feature/integrated-launch`: combined implementation for integration testing.
- `main`: shared Forge project, configuration and networking foundation.

## Target environment

- Minecraft 1.19.2
- Minecraft Forge 43.x (development uses 43.3.0)
- Java 17
- Carry On Forge 1.19.2-2.1.2.23

## Controls

Hold left mouse button while Carry On is holding a mob or player; release to launch. Charge duration and launch speed are calculated by the server. Normal block mining is suppressed while this charge input is active.

## Defaults

- Launch speed: 2–10 blocks per second.
- Full charge: 1.5 seconds.
- Minimum press: 0.15 seconds.
- HUD: five segments, left to right, green → yellow → red; raised 5 pixels with a red right-pointing tip.
- Physics: vanilla gravity, collisions and fall damage.
- No artificial flight-distance cap.
- Launch sound: vanilla `minecraft:entity.item.pickup`.
- Mob AI is temporarily paused during flight and restored on landing, collision or a short no-motion timeout.
- Mob impact damage: 4.0 damage; mob-to-mob impacts also push the struck mob away.
- Player air-control multiplier: 0.15; vanilla elytra control remains available.

## Configuration

The generated file is `config/carryon_wheee.toml` inside the active Minecraft instance folder. Edit it directly and restart the game to change values without rebuilding the mod. In a default Windows installation this is usually `%AppData%\\.minecraft\\config\\carryon_wheee.toml`.

The `physics` section includes `mobImpactDamage` (default `4.0`) and `mobImpactKnockback` (default `1.0`).

## Build

Run `gradle build` with Java 17. GitHub Actions also builds each development branch and publishes the resulting JAR as a workflow artifact.
