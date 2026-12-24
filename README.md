# minecraft-mod

Quality-of-life Fabric mods for Minecraft 26.4. One folder per mod.

| Mod | What it does |
|-----|--------------|
| [`inventory-sort/`](inventory-sort/README.md) | Sort a chest or your inventory with a button or the `R` key, or quick-deposit matching items into an open chest. Never touches the hotbar. |
| [`auto-refill/`](auto-refill/README.md) | When the item in your hand runs out or breaks, the next one from your inventory takes its place. |
| [`tree-felling/`](tree-felling/README.md) | Tap sneak 5 times with an axe, then break one log to bring the whole tree down. |
| [`auto-replant/`](auto-replant/README.md) | Harvesting a grown crop replants it for you, and young crops are protected from accidental breaking. |
| [`death-waypoint/`](death-waypoint/README.md) | After you die, a line under the crosshair shows how far away your dropped items are, which way to go, and how long before they despawn. A red beam marks the spot. |
| [`warp-compass/`](warp-compass/README.md) | Craft a Warp Compass, mark a spot, then hold it for 5 seconds to warp back. A hit from a mob cancels it. |
| [`warp-totem/`](warp-totem/README.md) | Place named Warp Totems and warp between them from a menu, for 1–5 drumsticks of hunger by distance. Same dimension only. |
| [`map-distance/`](map-distance/README.md) | While you hold a buried treasure or abandoned camp map, a line above the hotbar shows how many blocks away the marker is. |

## Build

Needs Java 25.

```bash
./gradlew build                      # all mods
./gradlew :inventory-sort:runClient  # launch the game with the mod
```

The mod jar lands in `<mod>/build/libs/`.

## Install (single-player)

Fabric only needs to be set up once. After that, adding a mod means copying its jar.

1. **Back up your world.** Copy its folder from `saves/` (see the table below) to somewhere safe.
2. **Install Fabric Loader.** Download the [Fabric installer](https://fabricmc.net/use/installer/) and open it. Pick Minecraft **26.4**, keep the other defaults, and click **Install**. This adds a `fabric-loader-26.4` profile to the Minecraft Launcher.
3. **Download [Fabric API](https://modrinth.com/mod/fabric-api)** for 26.4. Mods in this repo need it.
4. **Copy the jars into the `mods/` folder** (create it if it doesn't exist):
   - `fabric-api-<version>.jar`
   - the mods you want, from [Build](#build): `inventory-sort/build/libs/inventory-sort-1.1.0.jar`, `auto-refill/build/libs/auto-refill-1.0.2.jar`, `tree-felling/build/libs/tree-felling-1.1.1.jar`, `auto-replant/build/libs/auto-replant-1.0.0.jar`, `death-waypoint/build/libs/death-waypoint-1.0.0.jar`, `warp-compass/build/libs/warp-compass-1.0.0.jar`, `warp-totem/build/libs/warp-totem-1.0.0.jar`, `map-distance/build/libs/map-distance-1.0.0.jar`
5. **Play.** In the Minecraft Launcher, pick the `fabric-loader-26.4` profile, click **Play**, and open your world.

| OS | Minecraft folder (`mods/` and `saves/` live here) |
|----|---------------------------------------------------|
| macOS | `~/Library/Application Support/minecraft/` |
| Windows | `%APPDATA%\.minecraft\` |
| Linux | `~/.minecraft/` |

To play without mods, pick the normal **Latest release** profile. The same world opens in both, but items added by a mod (the Warp Compass) disappear when the world is opened without it.

For a server: the server must run Fabric on 26.4; copy the same jars into the server's `mods/` folder.

## License

MIT. See [LICENSE](LICENSE).
