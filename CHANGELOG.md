# Changelog

## [1.3.2] - Unreleased

- Verified and updated for Minecraft 26.4.1 (single JAR covers 26.1 through 26.4.1) with Fabric Loader 0.20.1, Fabric API 0.170.0+26.4.1, and NeoForge 26.4.1.3-beta.

## 1.3.1 — Unreleased

- The same JAR now also runs on Minecraft 26.4 (26.1 to 26.4).

## 1.3.0 — One JAR for Fabric and NeoForge, Minecraft 26.1 to 26.3

- The same JAR now runs on Minecraft 26.1, 26.1.1, 26.1.2, 26.2 and 26.3.
- The same JAR also works on NeoForge (26.1.0.19-beta or newer) as well as Fabric.
  On NeoForge nothing else is needed; on Fabric, Fabric API is still required.
- Gameplay, config and commands are unchanged from 1.2.0. The existing
  `config/realsize.json` keeps working.

## 1.2.0 — RealSize v2 rebuild

RealSize gives familiar mobs different proportions, with real hitbox changes.
The rebuild keeps the original default size choices while improving configuration,
world upgrades and the optional client experience.

- Change sizes in existing worlds with `/realsize reload`. Loaded mobs update
  immediately; mobs in unloaded chunks update when those chunks load. Invalid
  reloads keep the previous working settings.
- Add rules for registered vanilla or modded mobs, or select them with entity-type
  tags. Exact mob rules take priority. Unlisted mobs stay unchanged, and deleted
  default rules are not silently added back.
- Current size and step-height adjustments are temporary rather than saved into
  mobs. Older RealSize modifiers are cleaned as affected mobs load, without
  removing other mods' modifiers. Back up your world and config before upgrading;
  untouched legacy chunks still need migration before uninstalling.
- Active resizing respects baby growth and configurable size limits. Enlarged
  land mobs get proportional step height below a 1.5-block fence or wall, without
  lowering higher existing step heights. Aquatic mobs do not get that boost.
- Natural spawning uses the configured adult dimensions in Minecraft's existing
  early space checks. It does not guarantee clearance for every finalized baby,
  variant or rider, and does not relocate existing mobs.
- With RealSize installed on the client, tiny mobs use their unscaled dimensions
  for rendering-distance checks. Walking animations also cycle faster for smaller
  mobs and slower for larger mobs without changing movement speed. Both options
  can be disabled independently and reloaded with `/realsize-client reload`.
- Shrunk mobs using Minecraft's standard movement controller turn more gradually.
  Specialized movement controllers are not covered.

### Requirements and upgrading

This build targets **Minecraft 26.3, Fabric and Java 25**. It requires Fabric
Loader **0.19.5+** and Fabric API **0.162.0+26.3**, or a later compatible API for
Minecraft 26.3. It does not support earlier Minecraft releases, Forge or NeoForge.
The artifact version is **1.2.0**; “v2” names the rebuild, not version 2.0.0.

Install RealSize and Fabric API on the server for multiplayer sizing; players can
join without either. The client installation is optional for the rendering and
walking-animation improvements. In single-player, install both in the Fabric
client's `mods` folder.

Read the [player guide](README.md), [configuration and migration reference](CONFIGURATION.md),
and [screenshot gallery](GALLERY.md) before changing an existing world.
