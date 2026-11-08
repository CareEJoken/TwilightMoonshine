# The Twilight Moonshine

*中文说明见 [README_zh.md](README_zh.md)*

**The Twilight Moonshine** is a Twaddon made with [NeoForge](https://neoforged.net/) and dedicated to **Twilight Forest** lore. Visit the twilight lake, befriend Moon Rabbits, mix potions and watch the forest's little creatures play music in the moonlight.

This branch targets Minecraft **26.1.2**, NeoForge **26.1.2.112+** and **Twilight Forest 4.9.3850**. The Minecraft 1.21.1 edition is maintained on branch `1.21.1`.

## Features

### Moon Rabbits & the Moon
- **Moon Rabbit** — a new rabbit friend found near the Twilight Lake. Feed it food other than carrots to make it grow and sneeze; carrots attract it but make it angry when offered as food.
- **Moonlight Moonshine** — a drink that grants Fire Resistance, Water Breathing and Night Vision for 8 minutes. Hand the Moon Rabbit three distinct potions to receive one.
- **Moon Stone** — a new stone family: shards, full blocks, bricks, stairs, slabs, walls and shard piles.
- *Moon Bell & the "Full Moon" advancement — work in progress, not included in this release.*

### Brewing & Alchemy
- New potion effects: **Resistance**, **Faintly Glowing**, **Glow** and **Twilight**, each available in regular / extended forms, splash & lingering variants, tipped arrows and spectral arrows.
- **Secret recipes** — discover the hidden recipes for Twilight Plant Extract, Twilight Glow Essence and Twilight Alloy Powder through Secret Pages.
- **Twilight Alloy Powder** & **Secret Pages** — discover secret recipes and craft them up.

### Twilight Forest Adjustments (server-side datapack + mixins)
- **Mushroom Tower & Quest Island** re-added to world generation, with a custom map decorative.
- Twilight light: a custom dusk light curve and a tinted light map for the Twilight Forest dimension.
- New advancements: *Stomp Stomp!*, *Embrace Day*, **Sunset Beetle Band**, *River of Light*, *Twilight Sentinel*, *From Hand to Hand* and *The Coolidge Family*.

### Sunset Beetle Band (Sunset Beetle Trio)
Gather a Slime Beetle, a Fire Beetle and a Pinch Beetle near a jukebox, put a record on and the three beetles will turn to face the music, hop to the beat, and play a little **three-part round**: bass, bell and pling, each beetle with its own colour notes.

## Requirements

| Dependency | Version |
|------------|---------|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.112+ (26.1.2 builds only) |
| Twilight Forest | 4.9.3850 to before 4.10, for 26.1.2 |
| Java | 25 |

The Twilight Forest jar is **required** and is not bundled. Install this addon on both the client and the server.

## Installation

1. Install **NeoForge 26.1.2.112+** for Minecraft 26.1.2 and use Java 25.
2. Install **Twilight Forest 4.9.3850** for 26.1.2 in the same `mods` folder.
3. Drop `twilightmoonshine-26.1.2-1.0.1.jar` into `mods`.
4. Launch. A new **Twilight Moonshine** creative tab is available.

## Version Branches & Building

Each version owns its code, resources and build configuration at the repository root:

- `1.21.1`: Minecraft 1.21.1 / NeoForge 21.1.x / Java 21, including the preserved mushroom tower decoration changes.
- `26.1.2`: Minecraft 26.1.2 / NeoForge 26.1.2.112+ / Java 25.

```powershell
git switch 26.1.2
# Set JAVA_HOME to a JDK 25 installation first.
./gradlew.bat clean build
```

Output: `build/libs/twilightmoonshine-26.1.2-1.0.1.jar`. The official Twilight Forest dependency is downloaded through CurseMaven; no local source checkout is required.
Use `clean build` after switching version branches to avoid stale output. See `CURSEFORGE_MATERIALS.md` for upload metadata and test coverage.
Developer smoke-test commands and the manual acceptance checklist are in `VERIFYING.md`.

## Screenshots

<!-- TODO: add screenshots here -->

## License

MIT.
> **Third-party notice:** Twilight Moonshine links against and extends the **Twilight Forest** mod ([GitHub](https://github.com/TeamTwilight/twilightforest), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest)), licensed under **LGPLv3**. No part of Twilight Forest is repackaged within this jar; it is designed to be used together with the original Twilight Forest jar.

## Credits

- Team Twilight — for Twilight Forest itself.
- [Mojang](https://www.minecraft.net/) — Minecraft.
