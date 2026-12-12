# Auto Refill

When the item in your main hand or offhand runs out or breaks, the next matching item from your inventory moves into that same slot.

| What ran out | What replaces it |
|--------------|------------------|
| Pickaxe, axe, shovel, hoe, sword, spear | Same kind of tool. Same tier first, then the closest lower tier, then the closest higher tier. |
| Other breakable items (shears, bow, fishing rod, flint and steel, ...) | The same item. |
| Food | The same food first. Then the least filling other food. |
| Anything else (torches, blocks, arrows, ...) | The exact same item. Spruce planks never replace oak planks. |

Foods that are never picked as a stand-in: rotten flesh, spider eye, pufferfish, poisonous potato, raw chicken, suspicious stew, chorus fruit, golden apple, enchanted golden apple.

Names you set with an anvil are ignored. Renamed torches, food or tools refill from plain ones and the other way round. Other differences still count: a Potion of Swiftness never replaces a Potion of Healing.

The main inventory is searched before the hotbar, so your hotbar layout stays put.

Dropping an item (Q) or moving it by hand does not trigger a refill.

## Where it works

Runs on the server. Works in single-player and on any Fabric server with the mod installed, even for players who don't have it. Does nothing on servers without the mod.

## How it works

Every server tick the mod remembers what is in your main hand and offhand. On the next tick it checks whether that slot went empty *because the item was used up or broke*. Minecraft counts uses and breaks in your statistics; dropping or moving an item doesn't count, so those never trigger a refill.

```mermaid
sequenceDiagram
    actor You
    participant Server as Server (built-in in single-player)

    You->>Server: Place last torch / eat last bread / tool breaks
    Server->>Server: Slot is now empty
    Note over Server: End of tick (AutoRefillMod)
    Server->>Server: Was this slot holding an item last tick?<br/>Did its "used" or "broken" stat go up?
    Server->>Server: Refill.pick: best replacement in inventory
    Server->>Server: Move that stack into the empty slot
    Server-->>You: Hand is full again
```

```mermaid
flowchart TD
    A[Item ran out or broke] --> B{Tool with tiers?<br/>pickaxe, axe, shovel, hoe, sword, spear}
    B -- yes --> C[Same kind, same tier]
    C -- none --> D[Same kind, closest lower tier]
    D -- none --> E[Same kind, closest higher tier]
    B -- no --> F{Other breakable item?<br/>shears, bow, fishing rod, ...}
    F -- yes --> G[Same item]
    F -- no --> H[Same item, same components<br/>anvil name ignored]
    H -- none --> I{Was it food?}
    I -- yes --> J[Least filling other food<br/>skip harmful foods and golden apples]
    I -- no --> K[Leave slot empty]
    E -- none --> K
    G -- none --> K
    J -- none --> K
```

Each step searches your main inventory first, then the hotbar. The stack in your main hand is never moved into your offhand.

## Code map

| File | Role |
|------|------|
| `src/main/.../Refill.java` | Pure logic: picks the best replacement slot. Never mutates its input. |
| `src/main/.../AutoRefillMod.java` | Server tick: notices a hand slot that ran out and moves the replacement in. |

## Build and test

From the repo root:

```bash
./gradlew :auto-refill:test       # 11 unit tests (tiers, food, names, search order)
./gradlew :auto-refill:runClient  # launch Minecraft with the mod
./gradlew :auto-refill:build      # jar in auto-refill/build/libs/
```

Install steps are in the [root README](../README.md#install-single-player).

## Other mods that add tools or weapons

The tier rules find a tool's kind from the end of its item ID: `diamond_pickaxe` is a pickaxe, `stone_axe` is an axe. All vanilla tools follow this pattern. Modded tools may not:

- **ID doesn't end in `_pickaxe`, `_axe`, `_shovel`, `_hoe`, `_sword` or `_spear`** (for example `diamond_paxel`): only the exact same item replaces it. A lower or higher tier never steps in.
- **ID ends in one of those words but isn't that tool** (for example a `battle_axe` weapon): it is grouped with that kind, so it can replace a regular axe, or a regular axe can replace it.

Neither case loses items. The worst outcome is a refill that doesn't happen, or one that picks an unexpected item.
