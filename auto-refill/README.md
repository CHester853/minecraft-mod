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

## Other mods that add tools or weapons

The tier rules find a tool's kind from the end of its item ID: `diamond_pickaxe` is a pickaxe, `stone_axe` is an axe. All vanilla tools follow this pattern. Modded tools may not:

- **ID doesn't end in `_pickaxe`, `_axe`, `_shovel`, `_hoe`, `_sword` or `_spear`** (for example `diamond_paxel`): only the exact same item replaces it. A lower or higher tier never steps in.
- **ID ends in one of those words but isn't that tool** (for example a `battle_axe` weapon): it is grouped with that kind, so it can replace a regular axe, or a regular axe can replace it.

Neither case loses items. The worst outcome is a refill that doesn't happen, or one that picks an unexpected item.
