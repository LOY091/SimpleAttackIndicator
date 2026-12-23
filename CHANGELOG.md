## 2.0.1

### Added

- The universal JAR now supports NeoForge on Minecraft 1.20.5 through 26.4 alongside Fabric.
- Added enchantment effects for enchanted weapon icons. Under **Configurations**, set **Enchantment Effect** to **AUTO** to match the weapon (default), **ALWAYS** to show the effect on every weapon, or **NEVER** to turn it off.

## 2.0.0

### Added

- Support for Minecraft Java Edition 26.4.

### Changed

- Weapon icons now fill as the attack cooldown recovers, even when you aim away from a target. A full icon means the cooldown is complete.
- A yellow outline shows when a fully charged hit or a special attack can land on a target. The cooldown bar stays white.
- Sword and axe icons can shake and show a yellow outline for a critical hit before the cooldown finishes.
- A ready spear jab gets a steady yellow outline. When you hold right-click, the spear shakes only when the charge can deal damage. The icon tracks jab cooldown while the bar shows charge timing.

### Fixed

- The mace now shakes as soon as your fall qualifies for a smash, even during cooldown or before you aim at a target. The yellow outline still requires a hittable target.

> AI was used in implementing support for 26.4, and fixing the mace shakes, and in changes.
> Please report any issues in [here](https://github.com/LOY091/SimpleAttackIndicator/issues)
