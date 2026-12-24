# Pepe's Mending

Patches for various mods and for Minecraft 1.12.2 itself.

Patches for a mod only apply when that mod is installed. Install Pepe's Mending on both the client and the server.

## Patches

| Mod | Fix |
| --- | --- |
| AgriCraft | The seeds and crops of Ars Magica 2's plants had no texture. |
| Ars Magica 2 | Burnout never went down at magic level 0, so a full burnout bar drained hunger forever. |
| Botanic Additions | The mana tesseract recipe froze JEI/HEI, because one ingredient listed every item in the game. It now shows a few examples and still accepts any item. |
| Dynamic Raw Ores | Startup loaded every texture and model a second time, which takes about 20 seconds in a large pack. The first start, and the first one after a mod adds a new late ore, still do this. |
| Expanded Events | On Cleanroom, enchanting asked for 32767 lapis and did nothing. |
| JourneyMap | Mapping blocks with CodeChickenLib models, such as Thermal Expansion machines, filled the log with errors. |
| MekanismCEu AE Upgrade | Only the owner could change recipe settings. Now anyone the machine's security mode lets in can. |
| Ocean API | The game crashed when something asked for the water color of an unregistered biome, such as JEI/HEI showing Extra Utilities 2 biome markers for Galacticraft's space biomes. |
| SlashBlade | The durability gauge always looked full on the hotbar when Gnetum is installed. |
| Techguns | The client crashed when a chunk with a turret, dungeon scanner, dungeon generator or armor bench was sent again, for example after a respawn. |
| Wandering Traders Backport | A trader that could not reach its target searched for a path every tick and slowed the server down. It now waits 2 seconds between searches. |

## Dependencies

- [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html) for Minecraft 1.12.2
- [MixinBooter](https://github.com/CleanroomMC/MixinBooter) 11.18 or newer

## Building

Run Gradle with Java 25. The jar goes to `build/libs`.

```
./gradlew build
```

## License

[MIT License](LICENSE)
