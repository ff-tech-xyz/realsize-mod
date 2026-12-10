# Developing RealSize

[README](README.md) · [Configuration](CONFIGURATION.md) · [Architecture](ARCHITECTURE.md)

## Build and test

Use Java 25 and the Gradle wrapper. Dependency versions are in `gradle.properties`.

### Project layout

The mod is built once, against Minecraft 26.3, into **one JAR** that loads on
Fabric and NeoForge, Minecraft 26.1 to 26.4 (the same setup as 3rdVive and
Who Stopped The Music):

- `common/`: all of RealSize's real code and mixins. It only uses vanilla
  Minecraft, never a loader.
- `fabric/`, `neoforge/`: small start-up classes that pass each loader's events
  (server starting, commands, /reload, entity load) to the shared code, plus
  each loader's metadata file.
- The root `mergedJar` task combines both into `build/libs/realsize-<version>.jar`.
  Each loader only reads its own metadata and start-up class.

### Build and test

```bash
./gradlew build --console=plain
./gradlew :fabric-gametest:runGameTest --console=plain
xvfb-run -a ./gradlew :fabric-gametest:runClientGameTest --console=plain
./gradlew linkCheck -PmcJars=<folder with 26.1.jar, 26.1.1.jar, ... 26.4.jar>
./gradlew :fabric-smoke:runServer -PtestMinecraft=26.1 -PtestFabricApi=0.145.1+26.1
./gradlew :neoforge-smoke:runServer -PtestNeoForge=26.1.0.19-beta
```

- `build` makes the merged JAR and runs the unit tests (config, sizing math,
  and a check of what's inside the merged JAR).
- `fabric-gametest` runs the full in-game test suite on 26.3, loading the merged
  JAR from the `mods` folder like a player would. `runClientGameTest` covers
  single-player, a loopback dedicated connection, local option reload and
  tracking limits.
- `linkCheck` proves the JAR only uses game code (classes, methods, fields and
  mixin targets) that exists in every supported Minecraft version. Pass the
  official client JARs of each version.
- `fabric-smoke` and `neoforge-smoke` start a real dedicated server on any
  supported version with the merged JAR installed and run RealSize's built-in
  self-test (`-Drealsize.selfTest=true`): it spawns resized mobs, checks the
  spawn-space check and `/realsize reload`, makes Mixin apply every hook, then
  prints `REALSIZE SELF-TEST PASSED` and stops.
- When a game method is renamed between versions, use a version-neutral call
  (RealSize matches the player entity by ID because `EntityTypes` only exists
  from 26.2) instead of compiling against an older version.

CI builds the JAR, runs the unit and 26.3 in-game tests, and keeps the JAR and
logs as artifacts.

## Project references

- [Architecture](ARCHITECTURE.md): code ownership and implementation contracts.
- [Verification tracker](FIXES.md): test evidence and outstanding checks.
- [Legacy README](LEGACY_README.md): archived v1 documentation.
