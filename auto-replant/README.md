# Auto Replant

Harvesting a fully grown crop replants it for you. Walk down a row breaking crops and the field stays planted.

| Crop | Replanted with |
|------|----------------|
| Wheat | Wheat seeds |
| Carrots | Carrot |
| Potatoes | Potato |
| Beetroot | Beetroot seeds |
| Nether wart | Nether wart |

Each break is handled on its own, so mixed rows always get the right seed.

## Where the seed comes from

1. One seed from that harvest's own drops.
2. If the drops have none, one from your inventory.
3. If you have none at all, nothing is replanted and the break works like vanilla.

## Young-crop protection

Breaking one of these crops before it is fully grown is blocked, so you can't waste it by accident.

To clear young crops on purpose, open your inventory and click the sprout button above the top-right of the main grid, just left of where [Inventory Sort](../inventory-sort/README.md) puts its sort button. Green means protection is on; grey means young crops break like vanilla. Hover the button to see the current state.

- Protection is on for new players.
- Your setting is saved on the server and kept when you die or the server restarts.
- The button only switches protection. Replanting is always on.

## Where it works

Runs on the server. The toggle button needs the mod on your computer too.

| Setup | Replanting | Protection |
|-------|------------|------------|
| Single-player | Yes | Yes, with the button |
| Server with the mod, you have it | Yes | Yes, with the button |
| Server with the mod, you don't | Yes | Off: you have no button to switch it, so young crops break normally |
| Server without the mod | No | No |

In creative mode the mod does nothing.

## Not included

Pumpkins, melons, sugar cane, cactus, cocoa, sweet berries, torchflower and pitcher plants are not replanted. Crops broken by explosions, water, pistons or mobs are not replanted either; only your own harvest counts.

## Code map

| File | Role |
|------|------|
| `src/main/.../Crops.java` | Pure logic: which crops count, when they are grown, which seed each needs. |
| `src/main/.../AutoReplantMod.java` | Block-break events: blocks young crops, takes a seed, replants. Saves each player's setting. |
| `src/main/.../ProtectPayload.java` | The setting, sent server to client on join and client to server on click. |
| `src/client/.../AutoReplantClient.java` | The sprout toggle button in the inventory screen. |

## Build and test

From the repo root:

```bash
./gradlew :auto-replant:test       # 4 unit tests (seeds, grown, protection)
./gradlew :auto-replant:runClient  # launch Minecraft with the mod
./gradlew :auto-replant:build      # jar in auto-replant/build/libs/
```

Install steps are in the [root README](../README.md#install-single-player).
