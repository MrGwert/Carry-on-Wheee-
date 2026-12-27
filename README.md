# Carry On: Wheee!

A Forge 1.19.2 addon for Carry On 2.1.2.23.

## Development plan

The implementation is intentionally split into two independent feature branches:

- `feature/mob-launch` — charge and launch carried living entities.
- `feature/player-launch` — launch carried players with limited mid-air steering and vanilla water-bucket / elytra recovery.

Shared infrastructure lives on `main`: Forge project setup, configuration, client HUD foundation, and networking conventions.

## Target environment

- Minecraft 1.19.2
- Minecraft Forge 43.x
- Java 17
- Carry On Forge 1.19.2-2.1.2.23

## Current design

- Hold left mouse button to charge; release to launch.
- Configurable launch speed range: 2.0–10.0 blocks/second by default.
- Full charge time: 1.5 seconds; minimum hold time: 0.15 seconds.
- Five-segment, left-to-right charge HUD; fixed green → yellow → red palette.
- Vanilla gravity, collisions, and fall damage.
- No artificial flight-distance limit.
- Vanilla item-pickup sound on launch; no custom sounds or particles.

The player and mob launch paths are developed and reviewed separately before integration.
