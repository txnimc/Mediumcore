# Mediumcore Gamemode

A difficulty between survival and hardcore: every death costs a heart of max health, enchanted golden apples win
it back. A port of AlexModGuy's [Mediumcore](https://github.com/AlexModGuy/Mediumcore).

- Pick **Mediumcore** as the game mode when creating a world, or turn it on in any world with the game rule
  `mediumcoreMode` (1.20.1 and 1.21.1) / `mediumcore:mediumcore_mode` (26.x). Dedicated servers:
  `mediumcore=true` in `server.properties`.
- Each death lowers max health by 1 heart, down to a minimum of 3 hearts. Eating an item tagged
  `mediumcore:restores_max_health` (an enchanted golden apple) gives one back, up to 10 hearts.
- Hearts get their own texture in mediumcore worlds.
- `/mediumcore addhearts <player> <hearts>`, `/mediumcore removehearts <player> <hearts>`, `/mediumcore hearts <player>`
  (operators).
- Everything above is configurable in `config/mediumcore-common.toml`.

Requires [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric).

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Built from one source tree with [Stonecutter](https://stonecutter.kikugie.dev/). Needs JDK 25 for Gradle (other JDKs
are downloaded as needed). `dev/playtest/README.md` has the automated playtests.

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```
