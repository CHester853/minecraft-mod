# Warp Totem

Place Warp Totems in different spots, give each one a name, then warp between them from a menu. Warping costs hunger, from 1 to 5 drumsticks depending on distance. It's made for linking a base, a mine and a farm without a long walk.

## Crafting

```
C E C
G O G
O O O
```

C = compass, E = ender pearl, G = gold ingot, O = obsidian. Makes 1. The recipe shows up in your recipe book once you pick up an ender pearl. You'll find it in the Functional Blocks creative tab, after the lodestone. It stacks to 64.

## Placing and naming

A totem is two blocks tall: a pedestal with a floating ender pearl above it. It needs two free blocks of space.

1. **Place it.** A screen opens: `Name this totem`. Type a name and click `Done`.
2. **Names** are 1 to 32 characters, trimmed. They have to be unique in the dimension, ignoring case. If you try one that's taken, the screen shows `Name already used`. If you leave it alone, the totem is called `Warp Totem`, then `Warp Totem 2`, `Warp Totem 3`, and so on, taking the first free one.
3. **Rename later:** **sneak + right-click with an empty hand**. Vanilla skips block use when you sneak with an item, so the hand has to be empty.

## Using the menu

**Right-click** a totem. An amethyst chime plays and the menu opens. Its title is the totem's name. It lists every other totem in the same dimension, nearest first:

```
<name>    <distance> m    <n> 🍗
```

Click a row to warp to that totem. You land beside it, facing away. Teal sparkles burst where you left, and a respawn-anchor sound plays where you arrive. The first side that's safe is used, in the order north, east, south, west. If no totem is there, the menu says `No other totems in this dimension`.

You have to be within 6 blocks of the totem when you click.

## Cost

Distance is the straight-line distance between the two totems (up and down counts). Every drumstick is 2 food points.

| Distance | Cost |
|----------|------|
| Under 1,500 | 1 drumstick (2 food) |
| 1,500 to 2,499 | 2 drumsticks (4 food) |
| 2,500 to 3,499 | 3 drumsticks (6 food) |
| 3,500 to 4,499 | 4 drumsticks (8 food) |
| 4,500 and up | 5 drumsticks (10 food), the most |

Halves round up, so 2,400 m costs 2 and 2,550 m costs 3. Creative and spectator players warp for free and are never too hungry.

## What fails and when

In the menu, a row you can't use is greyed and labelled `Too hungry` or `Blocked`. Some problems only show when you click.

| What happens | Result | Hunger used |
|--------------|--------|-------------|
| Not enough food for the cost | Row greyed: `Too hungry` | No |
| All four sides of that totem are unsafe (no floor, or no room to stand) | Row greyed: `Blocked` | No |
| The totem was broken or replaced | `That totem is gone` | No |
| You click a far-away totem whose area isn't loaded, and it turns out to be blocked | `That totem is blocked` | No |
| You walked more than 6 blocks from the totem before clicking | `Too far from the totem` | No |
| Rename to a name already used | `Name already used` | No |

Opening the menu never loads chunks, so a far-away totem can look fine in the list and still fail with `That totem is gone` or `That totem is blocked` when you click it. Clicking does load the chunk. No hunger is taken when it fails.

Warps only work inside one dimension. Each dimension has its own list of totems.

## Mining

Any pickaxe works, with the same hardness as an iron block. It drops itself, and breaking either half drops exactly one totem. It's blast-proof (as strong as obsidian), so creepers and TNT can't break it. The name isn't kept on the item, so a placed totem gets a fresh name.

## Where it works

This mod adds a block, so it has to be installed on **both** the server and the client. In single-player, the game's built-in server counts, so installing it once is enough.

If you open a world without this mod, Warp Totems in it disappear.

The list of totems and their names is saved in the world. Each dimension keeps its own `data/warp-totem/network.dat` inside that dimension's save folder (for the overworld, the world's `data/` folder).

## Code map

| File | Role |
|------|------|
| `Route` | Rules: cost, names, safe side order, facing. Pure. |
| `TotemNetwork` | Saved data: every totem's position and name, per dimension. |
| `WarpTotemBlock` | The two-block block: place, break, rename, open menu, particles. |
| `WarpTotemBlockEntity` | Marker for the lower half. |
| `Warper` | Menu rows, safe landing, the warp, checks, effects. |
| `WarpTotemMod` | Registers the block, item, payloads, creative tab entry. |
| `OpenNamePayload`, `NamePayload`, `OpenMenuPayload`, `WarpPayload` | Messages between client and server. |
| `client/NameScreen`, `client/MenuScreen` | The two screens. |
| `client/WarpTotemRenderer`, `client/WarpTotemClient` | The floating pearl look and client setup. |

## Build and test

```
./gradlew :warp-totem:build
./gradlew :warp-totem:test
./gradlew :warp-totem:runClient
```
