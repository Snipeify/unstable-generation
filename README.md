# Unstable Generation

A Fabric mod that recreates the world terrain from Unstable SMP. It adds the Farlands and a bunch of other regions to normal survival worlds, and lets you go past the world border.

Made by Tsunddere.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.16.6 or newer
- Fabric API
- Java 21

Put the jar in your `mods` folder with Fabric API and make a new world.

## Regions

| Region | Where |
| --- | --- |
| Amplified | X 62,000 to 1,000,000 |
| Flat Plains | X 2,000,000 |
| Great Sea | X -250,000 to -1,000,000 |
| The Mist | Z -100,000 to -200,000 |
| Farlands | X 12,550,000 and up |
| Spokelands | Z 12,552,000 and up |
| Furtherlands | Z -17,550,000 and below |
| Underworld | Below Y -50 in the Nether |

The Farlands and Spokelands are split into smaller regions, see the commands below. You're put in adventure mode while you're in the Underworld.

## Commands

All of these need operator permissions (or cheats in singleplayer).

Teleports:

- `/amplified`, `/flatplains`, `/mist`, `/smuggler`, `/underworld`
- `/greatsea`, `/greatsea start`, `/greatsea end`
- `/farlands <region>`: `normal`, `copied`, `negative`, `floating`, `spikes`, `repeating`, `cherry`, `grasshills`, `sandhills`, `sand`, `grasschunks`, `chunks`, `decay`, `grids`
- `/spokelands`, or `/spokelands <region>`: `normal`, `flowerfield`, `wartsfield`, `waveylands`, `darkforest`, `fibers`, `bridges`, `rainbow`, `ravenger`, `warpforest`

Other:

- `/mistconfig <1-32>` sets how many chunks you can see in The Mist. Resets to 1 on restart.
- `/unstable fun totem_stasis` saves your position while you hold a totem. The next time a totem saves you, you're teleported back there.

## Settings

Change these with `/unstable utility <setting> <true|false>`. They're saved in `config/unstable-generation.json`.

| Setting | Default | What it does |
| --- | --- | --- |
| `enderchest_wipe` | true | Ender chests show up empty in the Farlands. Your items are still there when you leave |
| `mobs_spawn_farlands` | false | Mobs in the Farlands. When off, only pets, named or leashed mobs and the ravagers in Spokelands stay |
| `ancient_debris` | false | Ancient debris generation |
| `firework_farlands` | false | Using fireworks in the Farlands |
| `netherportal_farlands` | false | Lighting nether portals at Z 12,650,000 to 12,700,000 |
| `remove_villages` | false | Stops villages from generating |
| `remove_ominousvaults` | false | Stops trial chambers from generating |

## Building

```
gradlew.bat build
```

The jar ends up in `build/libs`.

## Credits

The floating islands use Revamped Floating Islands by Klinbee (MIT license). That's everything in `src/main/resources/data/rfi`, plus the parts of `overworld.json` that use it. The license is in `data/rfi/LICENSE.txt`.

## License

Everything else is [CC0](LICENSE).
