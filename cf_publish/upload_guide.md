# CurseForge Upload Guide — The Twilight Moonshine 1.1.0

- **Project**: The Twilight Moonshine
- **Project ID**: `1673219`
- **URL**: https://www.curseforge.com/minecraft/mc-mods/the-twilight-moonshine
- **Required Dependency**: `the-twilight-forest` (mark as **Required**)

## Files to Upload (2 separate files)

1. **Minecraft 26.3**
   - Jar: `build/libs/twilightmoonshine-26.3-1.1.0.jar`
   - Display Name: `The Twilight Moonshine 1.1.0 - MC 26.3 (NeoForge)`
   - Game Version: `26.3` only
   - Mod Loader: `NeoForge` only
   - Changelog: `cf_publish/changelog_1.1.0.md`

2. **Minecraft 26.1.2**
   - Jar: `build/libs/twilightmoonshine-26.1.2-1.1.0.jar`
   - Display Name: `The Twilight Moonshine 1.1.0 - MC 26.1.2 (NeoForge)`
   - Game Version: `26.1.2` only
   - Mod Loader: `NeoForge` only
   - Changelog: `cf_publish/changelog_1.1.0.md`

## Optional: Automated Upload via CurseForge Upload API

If you have a CurseForge API Token (from https://authors.curseforge.com/#/api-tokens), set `$env:CURSEFORGE_TOKEN` and upload directly without opening a browser:

1. Query game version IDs:
   `Invoke-RestMethod -Headers @{"X-Api-Token"=$env:CURSEFORGE_TOKEN} "https://minecraft.curseforge.com/api/game/versions"`
2. POST each jar + metadata JSON (`changelog`, `changelogType: "markdown"`, `displayName`, `gameVersions: [<mc_ver_id>, <neoforge_id>]`, `releaseType: "release"`, `relations: { projects: [{ slug: "the-twilight-forest", type: "requiredDependency" }] }`) to:
   `https://minecraft.curseforge.com/api/projects/1673219/upload-file`
