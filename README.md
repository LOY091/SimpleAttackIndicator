# SimpleAttackIndicator

A client-side Fabric mod that shows a small weapon icon and attack cooldown indicator above the crosshair.

## Supported Minecraft versions

This repository builds one JAR per Minecraft release, from **1.20.1 through 26.3**:

| Java | Minecraft releases |
| --- | --- |
| 17 | 1.20.1, 1.20.2, 1.20.3, 1.20.4 |
| 21 | 1.20.5, 1.20.6, 1.21–1.21.11 |
| 25 | 26.1, 26.1.1, 26.1.2, 26.2, 26.3 |

Every stable release in that range has its own target. The mace indicator is only active on Minecraft 1.21 and newer.

## Runtime dependencies

- [Fabric Loader](https://fabricmc.net/use/installer/)
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Cloth Config API](https://modrinth.com/mod/cloth-config)
- [Mod Menu](https://modrinth.com/mod/modmenu) is optional and adds the in-game configuration screen.

Install the mod JAR whose `+mc...` suffix exactly matches your Minecraft version.

## Building

Use **JDK 25 to run Gradle**. In IntelliJ IDEA, set **Gradle JVM** to JDK 25 under **Settings → Build, Execution, Deployment → Build Tools → Gradle**, then reload the Gradle project. The Foojay toolchain resolver can download JDK 17 or 21 for targets that require them.

Build every supported Minecraft version and collect the release jars:

```powershell
./gradlew buildAndCollectAll
```

Release and source jars are written to `build/libs/1.1.0/`.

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
