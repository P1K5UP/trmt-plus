# The Roads More Travelled — Minecraft 26.4 Fabric Port

This branch contains a Fabric port of **[The Roads More Travelled](https://github.com/milkucha/trmt)** by **milkucha** for Minecraft 26.4.

It is maintained as a compatibility port of the original mod. It is separate from the TRMTPlus development branch; new TRMTPlus mechanics and experimental feature work belong on `26.4-fabric-beta`.

## Credits and project identity

**The Roads More Travelled was created by milkucha.** The original design, established mechanics, and pre-existing code belong to the original project and its creator. This repository is an unofficial community-maintained port and is not an official release from, or affiliated with, the original author.

For the original project and its development history, visit [milkucha/trmt](https://github.com/milkucha/trmt).

## Target versions

| Component | Version |
|---|---|
| Minecraft | 26.4 |
| Mod loader | Fabric |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.169.3+26.4 |

This branch targets Minecraft 26.4 on Fabric. Other Minecraft versions and mod loaders are not covered by this build.

## Development and release paths

This repository maintains two separate development and release paths for each supported Minecraft version:

- **Vanilla TRMT port** — `<version>-<modloader>-port` (for example, `0.6-26.4-fabric-port`). This path preserves the original TRMT experience while porting it to the target version.
- **TRMTPlus** — `<version>-<modloader>` (for example, `0.6-26.4-fabric`). This path is the unofficial community fork for additional development and features.

The branches, builds, and releases are kept separate: `26.4-fabric-port` for the vanilla port and `26.4-fabric-beta` for TRMTPlus development.

## Installation

1. Install Minecraft 26.4 with Fabric Loader.
2. Install a matching Fabric API build.
3. Place the port JAR in your `mods` folder.
4. For multiplayer, install the same build on the server and connecting clients.
5. Launch once to generate `config/trmt.json`.

Back up important worlds before testing development builds or removing the mod. Use the in-game conversion command to replace TRMT custom blocks with vanilla equivalents before removing the mod from an existing world.

## Configuration and commands

Most behaviour is configurable in `config/trmt.json`. The file is generated on first launch. Use `/trmt reload-config` after editing it.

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

The temporary test multiplier resets when the server stops. It speeds up erosion progress accumulation without skipping stages or changing thresholds.

Conversion changes world blocks and cannot be undone. Back up the world before confirming. Quick conversion only visits chunks with saved erosion data, so it may not find custom blocks placed without corresponding data.

Toggle the client-side development HUD with `/trmt-hud`.

## Development

The vanilla port branch is `26.4-fabric-port`. The separate TRMTPlus development branch is `26.4-fabric-beta`.

Every branch update runs the automated build. A successful build artifact is provided for testing; CI compilation and packaging do not replace testing in a real world or dedicated server.

When reporting an issue, include Minecraft, Fabric Loader, Fabric API, and port build versions, whether the issue occurs in singleplayer or on a dedicated server, and the relevant `latest.log` or crash report.

## License and attribution

This port contains adapted material from the original project and follows the upstream **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)** license. See [LICENSE](LICENSE) and the [original project](https://github.com/milkucha/trmt). Changes should be identified as modifications, and attribution to milkucha must be retained.

- Original mod: [The Roads More Travelled — milkucha/trmt](https://github.com/milkucha/trmt)
- Community port and maintenance: [P1K5UP/trmt-plus, 26.4-fabric-port](https://github.com/P1K5UP/trmt-plus/tree/26.4-fabric-port)
