# Warp Totem

Place Warp Totems in different spots, give each one a name, then warp between them from a menu, with your ride and leashed animals. Warping costs hunger, from 1 to 5 drumsticks depending on distance, plus extra for what you bring. It's made for linking a base, a mine and a farm without a long walk.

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

What you bring costs extra, on top of the distance cost. The 5-drumstick cap is for distance only, so the extras can take a trip past 5:

| Bringing | Extra |
|----------|-------|
| An animal you ride (horse, camel, pig, strider, ...) | +2 drumsticks |
| A vehicle you ride (boat, raft, minecart) | +1 drumstick |
| Each animal on a lead | +1 drumstick |

For example, 5,000 blocks on a horse with 2 sheep on leads costs 5 + 2 + 2 = 9 drumsticks (18 food). The menu row shows the full total. A full bar is 10 drumsticks, so a bigger party shows `Too hungry`.

## Bringing your ride and animals

- **Your ride:** if you're riding when you click, the ride warps with you and you arrive still riding it. The ride is the bottom of the stack you're in, and everything stacked on it comes along. A boat's other passenger, such as a villager, travels free.
- **Your leashed animals:** every animal on a lead held by you warps too, and arrives still on the lead. Animals leashed to a fence, or just following you, stay.
- **A ride you're also leading** counts once, as the ride.
- **Leashed animals on a leashed boat or mount:** an animal leashed to you that sits in a leashed boat (or on a leashed mount) is charged as a leashed animal and arrives beside the boat, not in it.
- **Room:** the ride lands on the first side of the totem where it and everyone on it fit. Each leashed animal needs its own clear spot within 3 blocks of the totem, from 1 block below to 1 block above its base. If anyone has no room, the warp doesn't happen.
- **Other players:** if another player is riding in your stack, or on an animal or boat you're leading, the warp is refused. Riding together is future work.

## What fails and when

In the menu, a row you can't use is greyed and labelled `Too hungry` or `Blocked`. Some problems only show when you click.

| What happens | Result | Hunger used |
|--------------|--------|-------------|
| Not enough food for the cost | Row greyed: `Too hungry` | No |
| All four sides of that totem are unsafe (no floor, or no room to stand), or there's no room for your ride or a leashed animal | Row greyed: `Blocked` | No |
| Another player is riding in your stack, or on something you're leading | `Another player is aboard` | No |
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
| `Warper` | Menu rows, who travels (ride and leads), safe landing and spots, the warp, checks, effects. |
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
