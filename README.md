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

Hold left mouse button while Carry On is holding a mob or player; release to launch. Charge duration and launch speed are calculated by the server.

## Defaults

- Launch speed: 2–10 blocks per second.
- Full charge: 1.5 seconds.
- Minimum press: 0.15 seconds.
- HUD: five segments, left to right, green → yellow → red.
- Physics: vanilla gravity, collisions and fall damage.
- No artificial flight-distance cap.
- Launch sound: vanilla `minecraft:entity.item.pickup`.
- Mob AI is temporarily paused during flight and restored on landing.
- Player air-control multiplier: 0.15; vanilla elytra control remains available.

## Build

Run `gradle build` with Java 17. GitHub Actions also builds each development branch and publishes the resulting JAR as a workflow artifact.
