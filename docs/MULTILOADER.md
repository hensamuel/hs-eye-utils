# Multi-loader development — 1.1.0-dev

Status: **experimental / not a NeoForge release**. Fabric remains the supported distribution. Minecraft 26.3 and Java 25 remain the target.

## First migration
- PlatformAccess provides configuration directory, mod presence and mod display name.
- PlatformServices selects one implementation packaged by the loader. Fabric registers its provider through META-INF/services.
- ConfigManager, ModCompat, EyeSettingsScreen, SettingsRouter, InspectClient and TargetInspector no longer directly depend on Fabric Loader.
- The NeoForge compile-only adapter lives under neoforge/. It uses NeoForge 26.3.0.118 and ModDevGradle 2.0.148, matching the official 26.3 MDK at the time of this change.
- No NeoForge mod metadata or installable JAR is provided yet. The adapter probe does not establish gameplay compatibility.

## Validation
Run from the repository root with Java 25:
```sh
python3 tests/verify_source.py
./gradlew clean build
./gradlew -p neoforge compileJava
```
GitHub Actions builds Fabric and separately compiles the NeoForge probe on the development branch.

## Remaining work
1. Extract client initialization, key registration and end-of-tick dispatch from HsEyeUtilsClient; bind equivalent NeoForge events.
2. Extract HUD render callbacks from EyeHud and TargetInspector; bind the matching NeoForge GUI layers.
3. Separate Eye Inspect client/server networking registration and transport from shared packet codecs and authorization; preserve bounds, optional server support and no arbitrary NBT.
4. Configure NeoForge metadata, side-safe entrypoints, mixins, access transformations if needed, shared resources and independent loader JARs.
5. Validate vanilla clients/servers and optional Sodium/Jade/AppleSkin/Zoomify integrations independently per loader; never assume the Fabric Sodium API is identical.
6. Add real client and dedicated-server smoke tests, then require both distributable builds for stable release.

Keep the existing Fabric behavior and shared config schema intact. No duplicate feature implementations. Main remains stable; development changes belong on dev. No release tag until both loader targets pass manual testing.

Reference: https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle
