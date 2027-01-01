# The Twilight Moonshine

*中文说明见 [README_zh.md](README_zh.md)*

**The Twilight Moonshine** is a Twaddon made with [NeoForge](https://neoforged.net/) and dedicated to **Twilight Forest** lore. Visit the twilight lake, befriend Moon Rabbits, mix potions and watch the forest's little creatures play music in the moonlight.

This repository maintains NeoForge builds for **Minecraft 26.3** (branch `26.3`), **Minecraft 26.1.2** (branch `26.1.2`), and the legacy **Minecraft 1.21.1** edition (branch `1.21.1`).

## Features

### Mushroom Castle, Mushroom Monsters & Mushroom King Boss
- **Revamped Mushroom Castle (Mushroom Tower)** — re-enabled in Dense Mushroom Forest biomes with renovated mushroom-stem interiors, hanging lanterns, tiered chest loot, and a custom Magic Map icon.
- **Mushroom Monsters** — hostile mushroom mobs with custom animations, spore attacks, Mushgloom variant, and custom sound effects.
- **Mushroom King Boss** — glowing floating boss atop the Mushroom Castle with spore nova and minion-summoning attacks, custom sounds, boss loot, and a collectible **Mushroom King Trophy**.

### Twilight Village & Twilight Villagers
- **Twilight Village** — generates in Twilight Clearing biomes using Twilight Oak, stripped Canopy Wood, cobblestone, and mossy cobblestone, with organic dirt-path roads, plaza/well, roadside decor, custom map icon, and native livestock (Bighorn Sheep, Deer, Wild Boar).
- **Twilight Villagers** — custom floral-garland & vine-embroidered Twilight attire (adult/baby & zombie variants), working schedules inside the Twilight Forest, and **13-profession specialty trades** (including Cartographer explorer maps for Large Hollow Hills, Lake Willow / Quest Island, and Mushroom Castles, plus Butcher venison/meef/mutton trades).

### Moon Rabbits & the Moon
- **Moon Rabbit** — a new rabbit friend found near the Twilight Lake. Feed it food other than carrots to make it grow and sneeze; carrots attract it but make it angry when offered as food.
- **Moonlight Moonshine** — a drink that grants Fire Resistance, Water Breathing and Night Vision for 8 minutes. Hand the Moon Rabbit three distinct potions to receive one.
- **Moon Stone Blocks & Gear** — Moon Stone Shards, Shard Piles, Moon Stone Bricks, **Moon Stone** & **Moon Stone Bricks** building sets (block/stairs/slab/wall), plus **Moon Stone Sword/Pickaxe/Axe/Shovel/Hoe** (Glowing on hit + lunar/Glowing bonus damage) and **Moon Stone Armor** (moonlit Night Vision & Speed I).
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

| Branch | Minecraft | NeoForge | Twilight Forest | Java |
|--------|-----------|----------|-----------------|------|
| `26.3` | 26.3 | 26.3.0.100+ | 4.11.4066+ (for 26.3) | 25 |
| `26.1.2` | 26.1.2 | 26.1.2.112+ | 4.9.3850 to before 4.10 (for 26.1.2) | 25 |
| `1.21.1` | 1.21.1 | 21.1.x | 4.8+ (for 1.21.1) | 21 |

The Twilight Forest jar is **required** and is not bundled. Install this addon on both the client and the server.

## Installation

1. Install matching **NeoForge** and **Twilight Forest** versions for your Minecraft version (Java 25 for 26.x).
2. Drop `twilightmoonshine-26.3-1.1.0.jar` (MC 26.3) or `twilightmoonshine-26.1.2-1.1.0.jar` (MC 26.1.2) into `mods` on both client and server.
3. Launch. A new **Twilight Moonshine** creative tab is available.

## Version Branches & Building

Each version owns its code, resources and build configuration at the repository root:

- `26.3`: Minecraft 26.3 / NeoForge 26.3.0.100+ / Java 25.
- `26.1.2`: Minecraft 26.1.2 / NeoForge 26.1.2.112+ / Java 25.
- `1.21.1`: Legacy Minecraft 1.21.1 / NeoForge 21.1.x / Java 21.

```powershell
git switch 26.3   # or 26.1.2
# Set JAVA_HOME to a JDK 25 installation first.
./gradlew.bat clean build
```

Output: `build/libs/twilightmoonshine-26.3-1.1.0.jar` (or `twilightmoonshine-26.1.2-1.1.0.jar`). The official Twilight Forest dependency is downloaded through CurseMaven; no local source checkout is required.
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
