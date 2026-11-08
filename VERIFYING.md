# Verification on branch 26.1.2

Use JDK 25. Normal `./gradlew.bat build` includes only the main mod; test sources
under `src/verification` never enter the release jar.

## Dedicated-server checks

Create an isolated test world, accept the Minecraft EULA if you agree to it,
and run the fixture from the repository root:

```powershell
New-Item -ItemType Directory -Force build/verification-run | Out-Null
Set-Content build/verification-run/eula.txt 'eula=true'
Set-Content build/verification-run/server.properties @(
    'online-mode=false', 'server-ip=127.0.0.1', 'server-port=25586',
    'level-type=minecraft:flat',
    'generator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}',
    'level-name=moonshine-verification', 'generate-structures=false',
    'view-distance=2', 'simulation-distance=2', 'max-tick-time=-1'
)
./gradlew.bat runServer -Pverify --console=plain
```

The fixture runs after 40 server ticks and stops the server. Require both
`MOONSHINE_VERIFICATION_PASSED` in the current log and
`build/verification-run/verification-passed.txt`. A Minecraft crash can still
leave Gradle reporting a successful process exit, so do not rely on that alone.
Worldgen is exercised through chunk-clipped `postProcess` calls in a flat test
world, not by exploring a complete naturally generated Twilight Forest world.
Warnings about postprocessing already-generated chunks are expected in this fixture.

## Client startup checks

```powershell
./gradlew.bat runClient -Pverify --console=plain
```

This opens a temporary client in `build/verification-client`, checks model
baking and rabbit model initialization, and exits automatically. Require
`MOONSHINE_CLIENT_VERIFICATION_PASSED` and
`build/verification-client/verification-client-passed.txt`.
The missing-model warning for `twilightmoonshine_verification:missing` is an
intentional fallback-model probe; other missing models/textures need attention.

## Manual checks before Release

- Moon rabbit walking/jumping, food reactions, inflation, sneezing and save/reload.
- Potion trades, first-only trophy, moonshine drinking, secret pages and crafting.
- Trophy GUI rotation, placement, wall mounting, head equipment and beetle icon.
- Potion colors, dusk light, moon sky and beetle music/advancements.
- New-world mushroom towers, quest islands, map icons, locate and door alignment.
- Multiplayer synchronization with matching mod versions on both sides.

For Java/Gradle loopback failures on Windows with long temporary paths, use a
short existing temp directory (for example `C:/tmp`) and set
`JDK_JAVA_OPTIONS=-Djdk.net.unixdomain.tmpdir=C:/tmp -Djava.io.tmpdir=C:/tmp`.
