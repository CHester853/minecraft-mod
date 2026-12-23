# Warp Compass

Craft a Warp Compass, mark a spot, then hold it for 5 seconds to warp back there from anywhere in the same dimension. It's made for getting home from a deep mine or a long trip out.

## Crafting

```
I I I
I E I
I K I
```

I = iron ingot, E = ender pearl, K = compass. The recipe shows up in your recipe book once you pick up an ender pearl. You'll find it in the Tools & Utilities creative tab, after the recovery compass.

## How to use it

1. **Mark a spot:** stand where you want to come back to and **sneak + use**. You hear a lodestone click, the action bar shows `Warp spot marked`, and the compass starts to glint. The spot is the block you're standing on. Marking again moves the spot, for free.
2. **Warp back:** **hold use for 5 seconds**. Teal sparkles spiral up around you, a ring on the ground shrinks to your feet, and an amethyst chime rings once a second, rising in pitch. A ring around the crosshair fills as you hold. At 5 seconds you land standing on the marked block, facing the same way.

The tooltip shows the marked spot (`Spot: x, y, z` and the dimension), or `Not marked`.

Each compass remembers its own spot, so two compasses can lead to two places.

## What stops a warp

| What happens | Result | Durability used |
|--------------|--------|-----------------|
| You let go before 5 s | Nothing | No |
| A mob or player hits you, including arrows and explosions they cause | The charge stops | No |
| Poison, wither, fire, lava, hunger, drowning, suffocation, a fall | The charge keeps going | — |
| A hit fully blocked by your shield | The charge keeps going | — |
| The compass isn't marked | `No spot marked` | No |
| The spot is in another dimension | `Spot is in another dimension` | No |
| The spot has nothing to stand on, or no clear space for you above it (blocks, water, lava or fire in the way) | `Spot is blocked` | No |

There's no range limit.

## Durability and repair

A compass lasts **10 warps**. Each warp that lands uses 1. On the last one, you still land before it breaks.

Repair it at an anvil with iron ingots. It can't be enchanted, so Mending and Unbreaking don't work on it.

## Where it works

This mod adds an item, so it has to be installed on **both** the game and the server. In single-player, the game's built-in server counts, so installing it once is enough.

If you open a world without this mod, any Warp Compasses in it disappear.

## How it works

1. Sneak + use stores the block you stand on (`getOnPos`, so slabs and paths count) on the stack as a data component (`warp-compass:spot`, a block position plus dimension), and turns on the enchant glint.
2. Plain use starts a 100-tick use, like drawing a bow. Each tick on the server, `onUseTick` plays the chime and sends the particles as world events, so nearby players see and hear them.
3. When the 100 ticks finish, the server checks the dimension and the landing spot, teleports the player onto the top of the floor block (a slab lands you half a block lower), resets fall distance and motion, plays the arrival sound, then uses 1 durability.
4. `ServerLivingEntityEvents.AFTER_DAMAGE` stops the use when the damage has an attacker, wasn't blocked, and did more than 0 damage. The client's own charge stops with it.
5. The client draws the crosshair ring from the player's use ticks.

## Code map

| File | Role |
|------|------|
| `Warp` | Rules: can start, what cancels, chime timing and pitch, ring size. Pure. |
| `WarpCompassItem` | Mark, hold, effects, safe landing, teleport, tooltip. |
| `WarpCompassMod` | Registers the item and the spot component, the creative tab entry, and the hit cancel. |
| `client/WarpCompassClient` | Crosshair charge ring. |

The 32×32 texture is drawn to sit next to Faithful 32x items.

## Build and test

```
./gradlew :warp-compass:build
./gradlew :warp-compass:test
./gradlew :warp-compass:runClient
```
