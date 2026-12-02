# Rangers Warfare

A Minecraft mod that adds new arrows, crossbows, and traps to make ranged and strategic combat more fun.

## Requirements

- Minecraft 1.21
- NeoForge 21.0.167 or a later 21.0 version

For multiplayer, install the mod on both the server and every player's game.

## Installation

1. Install NeoForge for Minecraft 1.21.
2. Put the Rangers Warfare `.jar` file in your `mods` folder.
3. Start the game.

## What it adds

### Weapons and ammo

- **Hand Crossbow:** a fast crossbow that slows you down less while loading. Its bolts have a limited range.
- **Gale Force:** a fast crossbow that also dashes you in the direction you're moving when you fire on the ground. If you're standing still, you dash forward.
- **Testament:** an arrow that explodes on impact without breaking blocks. You can also add potion effects to it.

Both crossbows can use the same enchantments as a vanilla crossbow, except Quick Charge.

### Traps

- **Flame Trap:** burns nearby targets.
- **Bear Trap:** damages a target and holds it in place.
- **Catapult:** launches anything standing on it.
- **Tesla Trap:** shocks and stuns nearby targets.

By default, each trap breaks after 10 uses and has a 50% chance to drop an iron ingot. To pick up your own trap, sneak and right-click it with an empty hand. Traps can't be placed inside blocks.

### Ghillie set

Ghillie pieces can't be enchanted. By default:

- **2 pieces:** you don't set off traps, except catapults.
- **4 pieces:** you're also immune to trap damage, your name tag is hidden, your footsteps and other movement sounds are silent, and you're partly see-through. Catapults can still launch you.

### Sulphur

Sulphur ore drops sulphur, which you can use to make gunpowder. You need an iron pickaxe or better to mine it.

## Recipes

Recipes marked * are shapeless, so you can put the items anywhere in the crafting grid.

| Item | Ingredients |
| --- | --- |
| 4 Testament* | Arrow + gunpowder |
| 8 tipped Testament | Potion in the center, surrounded by 8 Testament |
| Hand Crossbow* | Crossbow + tripwire hook |
| Gale Force* | Hand Crossbow + feather + diamond |
| Flame Trap* | Flint and steel + iron ingot |
| Bear Trap* | Iron bars + iron ingot |
| Catapult* | Heavy weighted pressure plate + iron ingot |
| Tesla Trap* | Lightning rod + iron ingot |
| Ghillie set | Normal armor shapes, using any leaves |
| 3 gunpowder* | 2 sulphur + charcoal |
| Trap Tools* | Shears + iron bars + iron ingot |

Use Trap Tools on your own trap to change its settings, within limits the server owner sets.

If you have [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) installed, it shows every recipe, including one tipped Testament recipe per potion. JEI is optional.

## Configuration

Server owners can change gameplay settings in `config/rangerswarfare-server.toml`. To use different settings for one world, put a copy in that world's `serverconfig` folder. The server sends its settings to every player who joins.

## Development

On Windows, run these commands from the project folder:

| Command | What it does |
| --- | --- |
| `.\gradlew.bat build` | Builds the mod. The `.jar` goes in `build/libs`. |
| `.\gradlew.bat runClient` | Starts the game with the mod. |
| `.\gradlew.bat runGameTestServer` | Runs the automated game tests. |
| `.\gradlew.bat runServerAndClient` | Starts a dedicated server on this PC, then opens a client that joins it in Creative. Closing the client also stops the server. You can also run `.\test-server.ps1` directly. |

The test server allows offline logins, so it only accepts connections from this PC. Its files are in `run/test-server`. Delete that folder to start with a new world.

## License

Copyright (c) 2026 Bruhun. All rights reserved.

This project also includes files from the NeoForged MDK template. Those files use the MIT license in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).
