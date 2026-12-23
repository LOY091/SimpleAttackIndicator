# SimpleAttackIndicator [<img src="https://cdn.simpleicons.org/curseforge/F16436" width="20" height="20" alt="CurseForge">][curseforge] [<img src="https://cdn.simpleicons.org/modrinth/1BD96A" width="20" height="20" alt="Modrinth">][modrinth]

[curseforge]: https://www.curseforge.com/minecraft/mc-mods/simpleattackindicator
[modrinth]: https://modrinth.com/mod/simpleattackindicator

A client-side Fabric and NeoForge mod that shows a small weapon icon and attack cooldown indicator above the crosshair.

## Supported Minecraft versions

Fabric supports all versions below. NeoForge support starts at **1.20.5** and uses a separate JAR for each Minecraft version.

| Java | Minecraft releases |
| --- | --- |
| 17 | 1.20.1, 1.20.2, 1.20.3, 1.20.4 |
| 21 | 1.20.5, 1.20.6, 1.21–1.21.11 |
| 25 | 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 |

The mace indicator is available on Minecraft 1.21 and newer. The icon shakes when your fall qualifies for a smash.

Weapon icons fill as the attack cooldown recovers. A yellow outline shows when a fully charged hit or a special attack can land on a target.

The spear indicator is available on Minecraft 1.21.11 and newer. The bar fills until a jab can be used. During a held charge, it fills through windup and drains through the damage window. Both jabs and held charges show a yellow outline when ready to hit. Only held charges shake the spear icon.

## Enchantment effect

Open the mod's settings through Fabric Mod Menu or the NeoForge Mods screen. Under **Configurations**, **Enchantment Effect** controls the animated violet shimmer on swords, axes, maces and spears.

- **AUTO** follows the displayed weapon's enchantments (default).
- **ALWAYS** shows the shimmer on every weapon.
- **NEVER** hides the shimmer.

## Installation

### NeoForge

Install [NeoForge](https://neoforged.net/) and the NeoForge build of [Cloth Config API](https://modrinth.com/mod/cloth-config) for your Minecraft version. Place the matching mod JAR in your client’s `mods` folder. For example, Minecraft 1.21.1 uses `attackindicator-2.0.1+mc1.21.1-neoforge.jar`.

### Fabric

- [Fabric Loader](https://fabricmc.net/use/installer/)
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Cloth Config API](https://modrinth.com/mod/cloth-config)
- [Mod Menu](https://modrinth.com/mod/modmenu) is optional and adds the in-game configuration screen.

Place `attackindicator-2.0.1-universal.jar` in your `mods` folder. Use the Fabric API and Cloth Config releases for your Minecraft version.

For Lunar Client, use a Fabric profile. If the launcher offers only older releases, add the JAR through that profile's Mods tab. Lunar's download browser uses the selected storefront's release listing. When uploading the universal JAR to Modrinth or CurseForge, select Fabric and include every supported Minecraft version listed above, including 26.2.

## Building

Use **JDK 25 to run Gradle**. In IntelliJ IDEA, set **Gradle JVM** to JDK 25 under **Settings → Build, Execution, Deployment → Build Tools → Gradle**, then reload the Gradle project. The Foojay toolchain resolver can download JDK 17 or 21 for targets that require them.

Build the universal Fabric JAR and all NeoForge JARs.

```powershell
./gradlew buildUniversalJar buildNeoForgeAll
```

Fabric Loader selects the matching build from `build/libs/attackindicator-2.0.1-universal.jar`. The NeoForge JARs are in `build/libs/2.0.1/neoforge/`. To build a single NeoForge version, run `./gradlew :1.21.1:neoForgeJar` with the desired Minecraft version.

Use `./gradlew buildAndCollectAll` to collect the individual mod and source JARs in `build/libs/2.0.1/`.

Build one specific version:

```powershell
./gradlew :1.21.1:buildAndCollect
./gradlew :1.20.1:buildAndCollect
./gradlew :26.3:buildAndCollect
```

For day-to-day development, select the version whose APIs IntelliJ should show in `src/`, then build that version:

```powershell
./gradlew "Set active project to 1.21.1"
./gradlew :1.21.1:build
```

The source uses Stonecutter's `//?` conditions and replacements for compatibility code. The commented branches are intentional; do not remove them. Generated version-specific sources and build outputs are not source files.

## Project layout

- `src/` — the shared source tree, with version-gated compatibility sections.
- `settings.gradle.kts` — the complete Minecraft version matrix.
- `stonecutter.properties.toml` — shared mod properties and per-version dependency pins.
- `stonecutter.gradle.kts` — active version, preprocessing replacements, and aggregate build tasks.
- `build.gradle.kts` — one build definition used by every version.

## License

MIT. See [LICENSE](LICENSE).

Note : AI was used in help of implementing the universal .jar and writing READ.md
