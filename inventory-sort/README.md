# Inventory Sort

Sort a chest or your inventory with one click or one key press. Stacks merge, similar items group together, and your hotbar never moves.

![Sorting the inventory, then a chest, then the inventory below it](docs/demo.gif)

## What it does

- **Sort button** (⇅ icon) beside each section's title. Each button sorts only its own section.
  - Survival inventory (`E`): one button, top-right of your 27 main slots.
  - Chest open: two buttons, one for the chest and one for your inventory.
- **Sort key** `R` (rebind under *Controls → Inventory Sort*): sorts the section under your mouse. Over the hotbar, armor, crafting grid, or empty space it does nothing. While you type in a search box, `R` just types. While the recipe book is open, `R` keeps Minecraft's own "repeat last recipe" action and does not sort (the buttons still work).
- **Merges** half stacks into full ones. Renamed or enchanted items never merge with plain ones.
- **Groups** items: blocks, then tools/weapons/armor, then food, then everything else. Inside a group, items follow Minecraft's item order, larger stacks first.
- **Hidden** on servers without the mod and for spectators.
- **Never touches** the hotbar (bottom 9 slots), armor, offhand, the crafting grid, or the item on your cursor.

Works with: chest, double chest, barrel, ender chest, minecart with chest, shulker box. Not with furnaces, crafting tables, or other machine screens.

| Game mode | Chests and other storage | Your inventory (`E`) |
|-----------|--------------------------|----------------------|
| Survival / Adventure | Yes | Yes |
| Creative | Yes | No (the creative tab screen has no sort button) |
| Spectator | No | No |

## How it works

The sort runs on the server, which owns the real copy of your items. In single-player that's the server built into your game, so you only install the mod once. On a multiplayer server, the server needs the mod too.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/sequence-dark.gif">
  <img alt="Sequence: you click or press R, your game sends SortPayload, the server picks the section, merges and orders the stacks, writes the slots back, and you see the sorted section." src="docs/sequence-light.gif">
</picture>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/flow-dark.png">
  <img alt="Sorter steps: section slots, merge stacks, order by group then item id then stack size, pad with empty slots." src="docs/flow-light.png">
</picture>

*Diagram sources: [`docs/diagrams/gen.py`](docs/diagrams/gen.py). Edit the labels there when the logic changes, regenerate the HTML, then export the flow to PNG and the sequence to GIF with [`gif_frames.py`](docs/diagrams/gif_frames.py) + ffmpeg.*

## Code map

| File | Role |
|------|------|
| `src/main/.../Sorter.java` | Pure merge + order logic. Never mutates its input. |
| `src/main/.../Sections.java` | Which slots of an open screen form a section; rejects non-storage screens. |
| `src/main/.../SortPayload.java` | The one-field packet the client sends. |
| `src/main/.../InventorySortMod.java` | Server side: receives the packet, sorts, sends the result back. |
| `src/client/.../InventorySortClient.java` | Buttons, `R` key, which section the mouse is over. |
| `src/client/.../mixin/ContainerScreenAccessor.java` | Reads screen position and hovered slot from Minecraft's screen class. |

## Build and test

From the repo root:

```bash
./gradlew :inventory-sort:test       # 9 unit tests (sort logic, sections, hotbar)
./gradlew :inventory-sort:runClient  # launch Minecraft with the mod
./gradlew :inventory-sort:build      # jar in inventory-sort/build/libs/
```

Install steps are in the [root README](../README.md#install-single-player).
