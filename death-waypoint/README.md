# Death Waypoint

After you die and drop items, a line under the crosshair shows how far away they are, which way to go, and how long before they despawn. A red beam marks the spot.

## How to use it

Nothing to set up. Die with items in your inventory, respawn, and follow the line:

```
☠ 142 m ↗ · 4:12
```

- **142 m**: distance to the death spot.
- **↗**: which way to turn. ↑ means straight ahead. It turns as you turn.
- **4:12**: time left before the first item despawns.

A red beam rises from the death spot and shows through terrain. Within 32 blocks, a small `☠ 4:12` label floats above the spot.

| Timer | Meaning |
|-------|---------|
| `4:12` (amber) | Counting down. The items are in a loaded chunk and ageing. |
| `⏸ 4:12` (grey) | Paused. You're far away, so the items aren't ageing. Vanilla only ages items in loaded chunks. |
| `0:38 ●` (red, blinking) | Under a minute left. |
| `✔ Items recovered` | You picked everything up. Shows for 3 s, then the line and beam disappear. |
| `✖ Items lost` | The last item is gone and at least one wasn't picked up (despawned, burned, fell into the void). Shows for 3 s. |

## Dying in another dimension

If you died in the Nether and you're in the Overworld (or the other way round), the line points at the **portal spot**: the place in your current dimension that matches your death spot.

```
☠ Nether · portal spot 210 m ↗ · ⏸ 4:12
```

A purple beam marks it. A portal built there leads close to your items. Nether coordinates are multiplied by 8 for the Overworld, and Overworld coordinates are divided by 8 for the Nether. Vanilla links a new portal to an existing one within about 128 blocks, so it may not land exactly at your items.

When you enter the dimension you died in, the normal line and red beam come back.

The End has no matching coordinates, so a death there (or a death elsewhere while you're in the End) shows only the dimension and position:

```
☠ End 39, -11 · ⏸ 4:12
```

## Rules

- Only your latest death that dropped items is tracked.
- A death that drops nothing (keepInventory, empty inventory) keeps the current waypoint, so it still points at your earlier items.
- The waypoint is saved with the world. Quit and reload, and it's still there.
- If items are spread across loaded and unloaded chunks, the timer shows the smallest time left, with `⏸` only when that item is in an unloaded chunk.

## Where it works

Single-player. The mod reads the real item entities on the game's built-in server, which is why the timer is exact.

## How it works

1. When you die, a mixin around `Player.dropEquipment` collects the item entities the death drops. In 26.4 these items carry no thrower, so they can't be found afterwards.
2. The list is stored on the player as a persistent Fabric data attachment with `copyOnDeath`, so the respawned player keeps it.
3. Once a second the server looks up each tracked item, reads its age (despawn at 6000 ticks), and sends a `WaypointPayload` to the client.
4. A mixin on `ItemEntity` reports pickups and stack merges before the entity is discarded. Any other removal (despawn, fire, void) counts as lost.
5. The client draws the line on the HUD and the beam and label in the world. It counts the timer down between server updates.

## Code map

| File | Role |
|------|------|
| `Waypoint` | Tracked items, timer and outcome. Pure logic, saved with a codec. |
| `Guide` | Portal spot, arrow, distance and clock text. Pure. |
| `DeathWaypointMod` | Server: collects drops, refreshes ages, sends payloads. |
| `WaypointPayload` | Server-to-client state. |
| `mixin/PlayerMixin`, `mixin/ServerLevelMixin` | Collect the items a death drops. |
| `mixin/ItemEntityMixin` | Report pickups and merges. |
| `client/DeathWaypointClient` | HUD line. |
| `client/Beam` | Beam and close label. |

## Build and test

```
./gradlew :death-waypoint:build
./gradlew :death-waypoint:test
./gradlew :death-waypoint:runClient
```
