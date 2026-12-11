# TRMT Plus

**A living-paths mod for Minecraft 26.4 (Fabric).**

TRMT Plus brings gradual, player-shaped terrain change to your world. Repeated travel wears paths into the landscape; quieter areas recover over time. The goal is to make exploration leave a subtle, persistent mark without turning the world into a heavily modified terrain-generation experience.

This repository is a community-maintained fork and compatibility port of [The Roads More Travelled](https://github.com/milkucha/trmt) by **milkucha**. The original project created the concept, core mechanics, and existing feature set. TRMT Plus maintains that work for newer Minecraft versions and may develop additional, clearly documented features alongside it. It is not the original author's project or an official release.

## What the mod does

- **Footstep-driven erosion:** repeated steps gradually wear eligible grass, dirt, sand, snow, leaves, and vegetation.
- **Natural-looking paths:** erosion progresses through stages, with neighbouring blocks receiving a smaller share of the wear.
- **Terrain recovery:** eligible worn grass, dirt, and sand gradually recover when left alone.
- **A reason to use your paths:** sufficiently worn paths can provide a configurable movement-speed bonus.
- **Ways to restore the landscape:** bonemeal and a brush can reverse erosion on supported blocks.
- **A lighter footprint:** the Potion of Lightness temporarily prevents the player from contributing to erosion.
- **World and server support:** erosion is tracked per dimension and synchronized for multiplayer. Install the mod on both the server and connecting clients.

The exact block behaviour, thresholds, recovery timers, mob participation, and path-speed settings are configurable.

## Compatibility

| Component | Supported version |
|---|---|
| Minecraft | 26.4 |
| Mod loader | Fabric |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.169.3+26.4 |

This branch currently targets **Fabric on Minecraft 26.4**. Other game versions and mod loaders are not promised by this branch. Use the original project for its own supported builds and release information.

## Installation

1. Install Minecraft 26.4 with Fabric Loader.
2. Install a matching Fabric API build.
3. Put the TRMT Plus JAR in your `mods` folder.
4. For multiplayer, install the same TRMT Plus version on the server and every client.
5. Launch once. The mod creates `config/trmt.json` with the available settings.

Back up a world before testing unfamiliar builds or removing the mod. If you want to remove TRMT Plus while preserving the world, use the conversion command below first.

## Configuration and commands

Most tuning lives in `config/trmt.json`. It includes erosion toggles and multipliers, per-block erosion thresholds, recovery timing, permanent stages, vegetation and mob lists, and path-speed settings. The file is generated with defaults on first launch; edit it carefully and use the reload command to apply changes.

Operator commands:

| Command | Purpose |
|---|---|
| `/trmt` | Show the available command help |
| `/trmt reload-config` | Reload the configuration |
| `/trmt eroded-chunks` | Report chunks containing saved erosion data |
| `/trmt convert-to-vanilla` | Preview conversion of TRMT blocks back to vanilla blocks |
| `/trmt convert-to-vanilla confirm` | Confirm the full conversion |
| `/trmt convert-to-vanilla quick` | Preview a faster conversion using chunks with stored erosion data |
| `/trmt convert-to-vanilla quick confirm` | Confirm the quick conversion |
| `/trmt convert-to-vanilla cancel` | Cancel a running conversion |
| `/trmt test-erosion` | Show the temporary erosion test multiplier |
| `/trmt test-erosion <1-100>` | Temporarily increase erosion accumulation |
| `/trmt test-erosion off` | Restore normal erosion speed |

The erosion test multiplier is server-wide, temporary, and resets when the server stops. It speeds up progress accumulation; it does not skip stages or change thresholds. Use it in a test world or make a backup first.

The conversion command changes world blocks and cannot be undone. Make a backup before confirming it. The quick mode is faster because it only visits chunks with recorded erosion data, but it can miss blocks that have no stored entry.

The debug HUD can be toggled with `/trmt-hud`; it is a client-side development aid.

## Development status

The `26.4-fabric-beta` branch is the active compatibility and development branch. CI builds the mod on branch updates and pull requests. A successful CI build confirms compilation and packaging, not that every gameplay path has been tested in a live world.

When reporting a problem, include:
- Minecraft, Fabric Loader, Fabric API, and TRMT Plus versions;
- whether the issue occurs in singleplayer or on a dedicated server;
- the relevant `latest.log` or crash report;
- steps to reproduce it, ideally in a copy of the world.

Feature ideas are exploratory until they are explicitly moved into development. The priority is to keep the existing erosion and recovery systems reliable before expanding their scope.

## Credits and licensing

TRMT Plus is based on [The Roads More Travelled](https://github.com/milkucha/trmt), created by **milkucha**. Credit for the original design, mechanics, and pre-existing features belongs to the original author. Please visit the original project and follow its updates.

This fork's source includes original project code. The upstream project is distributed under **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)**; see the upstream [LICENSE](https://github.com/milkucha/trmt/blob/main/LICENSE) and the license notice in this repository before reusing or redistributing code. Changes made in this fork should be identified as modifications and must not be presented as the original author's work.

- Fork and current development: [P1K5UP/trmt-plus](https://github.com/P1K5UP/trmt-plus)
- Original project: [milkucha/trmt](https://github.com/milkucha/trmt)
