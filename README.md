# minecraft-mod

Quality-of-life Fabric mods for Minecraft 26.4. One folder per mod.

| Mod | What it does |
|-----|--------------|
| `inventory-sort/` | Sort a chest or your inventory with a button or the `R` key. Never touches the hotbar. |

## Build

Needs Java 25.

```bash
./gradlew build                      # all mods
./gradlew :inventory-sort:runClient  # launch the game with the mod
```

The mod jar lands in `<mod>/build/libs/`.
