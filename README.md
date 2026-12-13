# minecraft-mod

Quality-of-life Fabric mods for Minecraft 26.4. One folder per mod.

| Mod | What it does |
|-----|--------------|
| [`inventory-sort/`](inventory-sort/README.md) | Sort a chest or your inventory with a button or the `R` key. Never touches the hotbar. |
| [`auto-replant/`](auto-replant/README.md) | Harvesting a grown crop replants it for you, and young crops are protected from accidental breaking. |

## Build

Needs Java 25.

```bash
./gradlew build                      # all mods
./gradlew :inventory-sort:runClient  # launch the game with the mod
```

The mod jar lands in `<mod>/build/libs/`.

## Install (single-player)

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1+ for Minecraft 26.4.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.4 in `.minecraft/mods/`.
3. Copy the mod jars you want (for example `inventory-sort/build/libs/inventory-sort-1.0.0.jar`) into `.minecraft/mods/`.

For a server: the server must run Fabric on 26.4; copy the same two jars into the server's `mods/` folder.

## License

MIT. See [LICENSE](LICENSE).
