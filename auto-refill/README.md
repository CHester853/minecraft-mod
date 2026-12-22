# Auto Refill

When the item in your main hand or offhand runs out or breaks, the next matching item from your inventory moves into that same slot.

![A stone pickaxe breaks and a wooden one takes its place, the wooden one breaks and an iron one takes its place, then the last cooked chicken is eaten and a melon slice takes its place](docs/demo.gif)

![The last torch in the hotbar is placed and the slot refills, then the last torch in the left hand is placed and the offhand refills](docs/demo-torch.gif)

| What ran out | What replaces it |
|--------------|------------------|
| Pickaxe, axe, shovel, hoe, sword, spear | Same kind of tool. Same tier first, then the closest lower tier, then the closest higher tier. |
| Other breakable items (shears, bow, fishing rod, flint and steel, ...) | The same item. |
| Food | The same food first, smallest stack first. Then the smallest stack of other food; between stacks of the same size, the least filling. |
| Anything else (torches, blocks, arrows, ...) | The exact same item. Spruce planks never replace oak planks. |

Foods that are never picked as a stand-in: rotten flesh, spider eye, pufferfish, poisonous potato, raw chicken, suspicious stew, chorus fruit, golden apple, enchanted golden apple.

Names you set with an anvil are ignored. Renamed torches, food or tools refill from plain ones and the other way round. Other differences still count: a Potion of Swiftness never replaces a Potion of Healing.

Only the main inventory is searched, never the hotbar, so your hotbar layout stays put. If the main inventory has no match, the slot stays empty.

Dropping an item (Q) or moving it by hand does not trigger a refill.

## Where it works

Runs on the server. Works in single-player and on any Fabric server with the mod installed, even for players who don't have it. Does nothing on servers without the mod.

## How it works

Every server tick the mod remembers what is in your main hand and offhand. On the next tick it checks whether that slot went empty *because the item was used up or broke*. Minecraft counts uses and breaks in your statistics; dropping or moving an item doesn't count, so those never trigger a refill.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/sequence-dark.png">
  <img alt="Sequence: you place, eat or mine, your game tells the server, and at the end of the tick the server checks the slot is empty and the item's used or broken stat went up, then picks and moves the replacement so your hand is refilled." src="docs/sequence-light.png">
</picture>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/flow-dark.png">
  <img alt="Pick order. Tiered tool: same tier, else closest lower tier, else closest higher tier. Food: same food (smallest stack), else smallest stack of safe food, ties to least filling. Anything else: same item. Anvil names ignored; nothing matches means the slot stays empty." src="docs/flow-light.png">
</picture>

*Diagram sources: [`docs/diagrams/gen.py`](docs/diagrams/gen.py). Edit the labels there when the logic changes, regenerate the HTML, then export to PNG.*

Each step searches only your main inventory, never the hotbar. The stack in your main hand is never moved into your offhand.

## Code map

| File | Role |
|------|------|
| `src/main/.../Refill.java` | Pure logic: picks the best replacement slot. Never mutates its input. |
| `src/main/.../AutoRefillMod.java` | Server tick: notices a hand slot that ran out and moves the replacement in. |

## Build and test

From the repo root:

```bash
./gradlew :auto-refill:test       # 13 unit tests (tiers, food, names, search order)
./gradlew :auto-refill:runClient  # launch Minecraft with the mod
./gradlew :auto-refill:build      # jar in auto-refill/build/libs/
```

Install steps are in the [root README](../README.md#install-single-player).

## Other mods that add tools or weapons

The tier rules find a tool's kind from the end of its item ID: `diamond_pickaxe` is a pickaxe, `stone_axe` is an axe. All vanilla tools follow this pattern. Modded tools may not:

- **ID doesn't end in `_pickaxe`, `_axe`, `_shovel`, `_hoe`, `_sword` or `_spear`** (for example `diamond_paxel`): only the exact same item replaces it. A lower or higher tier never steps in.
- **ID ends in one of those words but isn't that tool** (for example a `battle_axe` weapon): it is grouped with that kind, so it can replace a regular axe, or a regular axe can replace it.

Neither case loses items. The worst outcome is a refill that doesn't happen, or one that picks an unexpected item.
