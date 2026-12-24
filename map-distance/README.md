# Map Distance

While you hold a buried treasure map or an abandoned camp map, a line just above the hotbar shows how many blocks away the marker is. Use it to decide what to bring before you set off.

## How to use it

Nothing to set up. Hold the map in either hand:

```
Treasure: 342 blocks
Camp: 1,208 blocks
```

- **Treasure:** a buried treasure map (red X), from shipwreck and ocean ruin chests.
- **Camp:** an abandoned camp map (triangle), from abandoned camp chests.

Put the map away and the line goes away. The map still shows you the direction.

## Rules

- Only buried treasure and abandoned camp maps. Explorer maps for monuments, mansions, trial chambers, villages and others show nothing.
- The distance is flat ground distance to the marker. Height is ignored, because the treasure is buried and you dig down anyway.
- If both hands hold a map with a marker, the main hand wins.
- No line in a different dimension from the map, such as in the Nether.
- The red X stays on the map after you dig up the chest, so the distance keeps showing.

## Where it works

Single-player, and multiplayer servers that have the mod installed. On a server without the mod, nothing shows and nothing breaks.

## How it works

1. The game's map data on your side has no real world position. Your game treats every map as centered on 0, 0. So the server does the lookup.
2. Each tick the server checks the map in each player's hands. It reads the marker's world x and z from the map's `MAP_DECORATIONS` and checks the map's dimension.
3. When the answer changes, it sends a `TargetPayload` to the player.
4. The client draws the distance from your own position every frame. The line sits one line above the held-item name that vanilla shows when you switch items. The payload carries the map id, so the line hides as soon as that map leaves your hands.

## Code map

| File | Role |
|------|------|
| `Target` | Picks the treasure or camp marker, computes the distance and builds the text. Pure. |
| `MapDistanceMod` | Server: reads the held map and sends payloads on change. |
| `TargetPayload` | Server-to-client map id and target. An empty label means none. |
| `client/MapDistanceClient` | HUD line. |

## Build and test

```
./gradlew :map-distance:build
./gradlew :map-distance:test
./gradlew :map-distance:runClient
```

To get maps for testing: `/loot give @s loot minecraft:chests/shipwreck_map` (always has a treasure map) and `/loot give @s loot minecraft:chests/abandoned_camp_common_chest` (repeat until a camp map drops).
