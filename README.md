# Pepe's Mending

Patches for various mods and for Minecraft 1.12.2 itself.

Patches for a mod only apply when that mod is installed. Install Pepe's Mending on both the client and the server.

## Patches

| Mod | Fix |
| --- | --- |
| Ars Magica 2 | Burnout never went down at magic level 0, so a full burnout bar drained hunger forever. |
| SlashBlade | The durability gauge always looked full on the hotbar when Gnetum is installed. |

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
