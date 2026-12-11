# The Roads More Travelled Plus

An unofficial community-maintained fork of **[The Roads More Travelled](https://github.com/milkucha/trmt)** by **milkucha**.

This repository takes a different approach to maintaining and extending the original mod: keeping its existing mechanics working on newer Minecraft versions, while exploring optional additions that build on its original idea. It is not a new, unrelated mod, and it is not an official project or release from the original author.

The original project and its creator remain the source of the mod's identity, design, and established features. This fork exists to offer an alternative development path for players who want newer-version support and are interested in further additions.

## About the original mod

The Roads More Travelled makes the landscape respond to how players and certain entities move through it. Repeated travel gradually wears eligible blocks into paths; areas that are no longer used can recover over time. Its existing systems include staged erosion, terrain recovery, path-related movement bonuses, ways to restore worn blocks, configurable behaviour, and multiplayer support.

For the original project, its releases, and its development history, visit [milkucha/trmt](https://github.com/milkucha/trmt).

## This fork

The active branch currently targets:

| Component | Version |
|---|---|
| Minecraft | 26.4 |
| Loader | Fabric |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.169.3+26.4 |

This is a compatibility and development branch, not a promise of support for other game versions or mod loaders. The fork may diverge from upstream as compatibility fixes and additional features are developed.

## Development and release paths

This repository maintains two separate development and release paths for each supported Minecraft version:

- **Vanilla TRMT port** — `<version>-<modloader>-port` (for example, `0.6-26.4-fabric-port`). This path preserves the original TRMT experience while porting it to the target version.
- **TRMTPlus** — `<version>-<modloader>` (for example, `0.6-26.4-fabric`). This path is the unofficial community fork for additional development and features.

The branches, builds, and releases are kept separate: `26.4-fabric-port` for the vanilla port and `26.4-fabric-beta` for TRMTPlus development.

## Installation

1. Install Minecraft 26.4 with Fabric Loader.
2. Install a matching Fabric API build.
3. Place the fork's JAR in your `mods` folder.
4. For multiplayer, install the same build on the server and connecting clients.
5. Launch once to generate `config/trmt.json`.

Back up important worlds before testing development builds or removing the mod. To remove the fork while keeping a world, use its conversion command to replace the fork's custom blocks with vanilla equivalents first.

## Configuration and commands

Most existing behaviour is configurable in `config/trmt.json`. The file includes erosion toggles and multipliers, thresholds, recovery timing, permanent stages, vegetation and mob lists, and path-speed settings. It is generated on first launch. Use `/trmt reload-config` after editing it.

Operator commands:

| Command | Purpose |
|---|---|
| `/trmt` | Show command help |
| `/trmt reload-config` | Reload configuration |
| `/trmt eroded-chunks` | Report chunks with saved erosion data |
| `/trmt convert-to-vanilla` | Preview conversion of custom blocks |
| `/trmt convert-to-vanilla confirm` | Confirm full conversion |
| `/trmt convert-to-vanilla quick` | Preview conversion of chunks with saved erosion data |
| `/trmt convert-to-vanilla quick confirm` | Confirm quick conversion |
| `/trmt convert-to-vanilla cancel` | Cancel a running conversion |
| `/trmt test-erosion` | Show the temporary erosion test multiplier |
| `/trmt test-erosion <1-100>` | Increase erosion accumulation for testing |
| `/trmt test-erosion off` | Restore normal erosion speed |

The test multiplier is server-wide and temporary; it resets when the server stops. It speeds up progress accumulation without skipping stages or changing thresholds.

Conversion changes world blocks and cannot be undone. Back up the world before confirming. Quick conversion only visits chunks with saved erosion data, so it may not find custom blocks placed without corresponding data.

Toggle the client-side development HUD with `/trmt-hud`.

## Development and feedback

The `26.4-fabric-beta` branch is the active branch for this Minecraft version. Automated builds check compilation and packaging; they do not replace testing in a real world or dedicated server.

When reporting an issue, include:
- Minecraft, Fabric Loader, Fabric API, and fork build versions;
- singleplayer or dedicated-server context;
- the relevant `latest.log` or crash report;
- clear reproduction steps, preferably using a copy of the world.

Ideas for additional mechanics are proposals until they are implemented and documented. Compatibility fixes and reliability of the original systems remain important priorities.

## Credit and license

**The Roads More Travelled was created by milkucha.** The original design, established mechanics, and pre-existing code belong to the original project and its creator. This repository is an unofficial fork with modifications; it is not endorsed by or affiliated with the original author.

This fork contains adapted material from the original project and follows the upstream **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)** license. See the [license in this repository](LICENSE) and the [original project](https://github.com/milkucha/trmt). Changes should be identified as modifications, and attribution to milkucha should be retained.

- Original mod: [The Roads More Travelled — milkucha/trmt](https://github.com/milkucha/trmt)
- This community fork: [P1K5UP/trmt-plus](https://github.com/P1K5UP/trmt-plus)
