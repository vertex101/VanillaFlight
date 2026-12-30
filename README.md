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

## Development

- `gradlew runClient` starts the game with the mod and Curios.
- `gradlew runGameTestServer` runs the in-game tests.
- `gradlew runVisualCheck` wears a charm in a new world, flies, leaves and rejoins, and saves screenshots to `run/visual/screenshots`.
- `gradlew build` puts the jar in `build/libs`.
