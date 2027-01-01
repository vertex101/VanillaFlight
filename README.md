# Vanilla Flight

Early-game creative flight for Minecraft 26.3 (NeoForge). Craft a Flight Charm, wear it in its own slot, and double-tap jump to fly. It has no fuel, durability or other upkeep. Upgrade the charm to fly faster.

Requires [Curios API](https://modrinth.com/mod/curios).

| Charm | Flight speed (creative = 100%) | How to make it |
|---|---|---|
| Copper | 40% | 4 feathers, 1 string, 4 copper ingots |
| Gold | 60% | Copper charm surrounded by 4 gold ingots |
| Diamond | 80% | Gold charm surrounded by 4 diamonds |
| Netherite | 100% | Diamond charm, netherite ingot and netherite upgrade in a smithing table |

Copper charm recipe:

```
feather  string  feather
copper   copper  copper
feather  copper  feather
```

Right-click a charm to wear it. Taking it off in mid-air makes you fall. Players in creative mode keep their normal speed.

While you wear a charm you have wings in its color. They spread in the air and fold on the ground. To hide them, use the small button on the charm's slot. They are also hidden while you wear an elytra.

## Settings

Open them in a world with Mods > Vanilla Flight > Config, or edit `config/vanillaflight-synced.toml`. On a server, the server's file counts.

| Setting | Default |
|---|---|
| Speed of each charm, in percent of creative mode | 40, 60, 80, 100 |
| Fly in the Nether | on |
| Fly in the End | on |

## Development

- `gradlew runClient` starts the game with the mod and Curios.
- `gradlew runGameTestServer` runs the in-game tests.
- `gradlew runVisualCheck` wears a charm in a new world, flies, shows the wings and settings, leaves and rejoins, and saves screenshots to `run/visual/screenshots`.
- `gradlew build` puts the jar in `build/libs`.
