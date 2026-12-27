# Carry On: Wheee!

A Forge 1.19.2 addon for Carry On 2.1.2.23.

## Development branches

- `feature/mob-launch`: server-authoritative charged launch for carried living entities.
- `feature/player-launch`: independent player-launch implementation.
- `main`: shared Forge project, configuration, client charge input and networking.

## Target environment

- Minecraft 1.19.2
- Forge 43.x (development uses 43.3.0)
- Java 17
- Carry On Forge 1.19.2-2.1.2.23

## Controls

Hold left mouse button while Carry On is holding an entity; release to launch. Charge duration is measured by the server.

## Defaults

- Launch speed: 2–10 blocks per second.
- Full charge: 1.5 seconds.
- Minimum press: 0.15 seconds.
- HUD: five segments, left to right, green → yellow → red.
- Physics: vanilla gravity, collisions and fall damage.
- No artificial flight-distance cap.
- Launch sound: vanilla `minecraft:entity.item.pickup`.
