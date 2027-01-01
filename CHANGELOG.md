# The Twilight Moonshine Changelog

## 1.1.0 - Minecraft 26.3 & 26.1.2 (NeoForge)

Major content update available for both **Minecraft 26.3** (NeoForge 26.3.0.100+, Twilight Forest 4.11.4066+) and **Minecraft 26.1.2** (NeoForge 26.1.2.112+, Twilight Forest 4.9.3850).

### Mushroom Castle Overhaul, Mushroom Monsters & Mushroom King Boss
- **Mushroom King Boss**: new glowing purple-and-gold hovering boss spawning at the top of each Mushroom Castle, featuring straight tiered cap, single-eye golden core, gradient glowing tendrils, spore nova & minion summoning attacks, custom sound effects/subtitles, boss loot table, and a collectible **Mushroom King Trophy** (standing & wall variants).
- **Mushroom Monsters**: new hostile mushroom mobs inhabiting the Mushroom Castle, complete with custom animations, spore attacks, Mushgloom variant, sound effects, subtitles, and loot table.
- **Revamped Mushroom Castle interiors & loot**: rebuilt room layouts with mushroom-stem detailing, corrected trapdoor states and corridor fence connections, ceiling-aligned hanging lanterns, and enriched tiered treasure/library/common chest loot.

### Twilight Village & Twilight Villagers
- **Twilight Village**: brand-new village structure generating in Twilight Clearing biomes, built with Twilight Oak, stripped Canopy Wood, cobblestone, mossy cobblestone, brick chimneys, dirt-path organic roads, plaza/well, roadside props, village livestock (Bighorn Sheep, Deer, Wild Boar), and a guaranteed **Twilight Forest Portal** pool (2 open-air variants: Mossy Stone Pool and Twilight Oak Garden Pool).
- **Blue Twilight Portal Texture**: refreshed the Twilight Forest Portal block with a moonlit sapphire-blue animated texture without affecting vanilla Nether Portals.
- **Custom Twilight Villagers & Zombie Villagers**: new Twilight Forest floral-garland & vine-embroidered villager skins (adult & baby), custom Twilight Village map icon, and working villager schedules inside the timeless Twilight Forest dimension.
- **13-Profession Specialty Trades** (Twilight villagers only; Overworld villagers unaffected):
  - **Cartographer**: sells custom explorer maps with MC 26.3-style bespoke item icons for **Large Hollow Hills**, **Lake Willow (Quest Island)** (with a new 8×8 map icon), and **Mushroom Castles**, plus Magic/Maze/Ore maps and Magic Map Focus; buys Raven Feathers (2→1 Emerald) and Firefly Jars (1→1 Emerald).
  - **Butcher**: buys Raw Venison, Porkchop, Raw Meef, and Mutton; sells Cooked Venison, Venison Jerky, Meef Jerky, Cooked Meef, and Meef Stroganoff.
  - **Other 11 Professions**: keep core vanilla trades while adding Twilight Forest & Moonshine specialties (Torchberries, Mushgloom, Maze Wafer, Experiment 115, Liveroot, Firefly Jar, Moon Stone Shards/Blocks/Gear, Transformation Powder, Charm of Life/Keeping, Secret Pages, Twilight Boats, Moonworm Queen, Ore Magnet, Peacock Feather Fan, Twilight Embrace tipped arrows, Arctic Fur & Ironwood/Steeleaf gear).

### Moon Stone Equipment & Building Sets
- **Moon Stone & Moon Stone Bricks**: separate **Moon Rock (`moon_rock`)** and **Moon Stone Bricks (`moon_stone`)** block families (full block, stairs, slab, wall) with refreshed seamless textures.
- **Moon Stone Tools & Weapons**: Sword, Pickaxe, Axe, Shovel, and Hoe crafted from Moon Stone Bricks; Sword & Axe inflict Glowing and deal bonus damage to Glowing targets or under moonlight/night.
- **Moon Stone Armor**: full 4-piece armor set granting moonlit Night Vision in darkness / Twilight Forest and Speed I under moonlight or night.
- **Moon Bell (Reworked)**: craftable with Gold Ingot, Moon Stone Bricks, and Twilight Glow Essence, featuring a redesigned 16×16 icon; right-clicking in the Twilight Forest toggles Overworld day-night cycles and weather (sun/moon phases, sky & fog transitions, rain, and thunder) through native `EnvironmentAttributeSystem` hooks, compatible with both vanilla and shader packs.

### Fixes & Compatibility
- Added **Minecraft 26.3 / NeoForge 26.3.0.100 / Twilight Forest 4.11.4066** support on the `26.3` branch while maintaining **Minecraft 26.1.2** on the `26.1.2` branch.
- Fixed missing item localization on all 8 Moon Stone / Moon Stone Bricks block items (`useBlockDescriptionPrefix()`).
- Fixed MC 26.3 worldgen hang caused by `mushroom_tower.json` spawn count schema and removed obsolete `filled_map_markings` from `secret_page.json`.
- Fixed Moon Rabbit bugs, trophy rotation clipping, and secret recipe/potion progression balance (refined Glow Essence secret recipe material pool).

## 1.0.1 - Minecraft 26.1.2 (NeoForge)

- Ported to Minecraft 26.1.2, NeoForge 26.1.2.112 and the official Twilight Forest 4.9.3850 release.
- Migrated entity persistence, registries, recipes, network payloads, rendering, item models, potion tints and client light/sky hooks to the current APIs.
- Preserved expanded mushroom tower room decorations, lighting, chests, bridge lamps and doorway alignment.
- Retained moon rabbit feeding, potion trades, trophies, moonshine effects, secret recipes, moon stone blocks, quest islands and the sunset beetle band.
- Kept the Minecraft 1.21.1 edition on its own `1.21.1` branch.
- Requires Java 25. This jar is for NeoForge / Minecraft 26.1.2 only, not 1.21.1 or Fabric.

## 1.0.0

Initial release. Requires Minecraft 1.21.1, NeoForge 21.1.x, and Twilight Forest 4.8+.

### Moon Rabbits & the Moon

- **Moon rabbits**: new friendly twilight mob with their own sounds (ambient/hurt/death/jump), a sneeze mechanic that scatters items, and a grow-on-feeding feature that powers the "Stomp Stomp!" advancement.
- **Moon rabbit trophy** (block + wall variant): a display trophy for your base.
- **Moonshine** potion: drinking grants 8 minutes of Fire Resistance + Water Breathing + Night Vision. Traded by moon rabbits in exchange for three distinct potions (Twilight, Glowing, Resistance).

### Brewing & Alchemy

- New potions: **Resistance** (3 tiers, brewing recipe removed), **Glowing** (base + long), and **Twilight** (the music-birthing embrace effect).
- **Twilight Embrace** effect: while active, twilight forest animals gather to you and hostile creatures turn friendly.
- **Secret page** system: interactive pages that unlock one of several hidden recipes (moon rabbit sneezes / luring animals / glowing trails are the item's real-world acquisition channels).
- New craftable items: **twilight plant extract**, **twilight glow essence**, **twilight alloy powder**, **moon stone shards** → **moon stone bricks** → **moon stone building family** (block, stairs, slab, wall).
- Potion-arrow crafting: turning a potion + 8 arrows into 8 effect arrows via a dedicated recipe serializer.

### Twilight Forest Adjustments

- **Mushroom Tower** and **Quest Island** re-enabled in generation (Twilight Forest still has these commented out), including a custom map decoration for the tower so it shows on the magic map / in locate results.
- Rebalanced twilight daylight color curve.
- 7 new advancements including "Embrace Day" (10 passive mobs around you with Twilight Embrace), "The Sunset Beetle Band" (three beetle species + a jukebox nearby), and a glowing-boss reward.

### Sunset Beetle Band

- The sunset beetle advancement: gather Slime Beetle + Fire Beetle + Pinch Beetle around a jukebox to unlock it.

### Notes

- The Moon Bell is still work-in-progress and is not included in this release.
- This mod embeds no Twilight Forest code; it is a NeoForge mod loading against the Twilight Forest jar.
