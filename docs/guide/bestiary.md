# Bestiary

Creatures, their Summoning Sigils and kill milestones, in `bestiary/settings.json`.

Every creature works without setup. What you set wins, and what you leave out is automatic.

A creature's file wins over `mods` in `bestiary/settings.json`, and that wins over the rest of `bestiary/settings.json`.

| Setting of `bestiary/settings.json` | Default | Meaning |
| --- | --- | --- |
| `sigils` | `true` | Whether sigils can be had |
| `killsToUnlock` | `10` | Kills that unlock a sigil |
| `bossKillsToUnlock` | `3` | The same for a boss |
| `profitPercent` | `25` | What farming earns over the sigil price without Looting |
| `countedChance` | `0.1` | The least chance for one kill to give a drop for the price to count it; `0` counts every drop |
| `emptyPrice` | `200` | Price when nothing it drops can be sold |
| `moddedBossMinimum` | `100000` | Least price of an unpriced modded boss |
| `loot` | `"full"` | `"none"` stops summoned creatures leaving loot; what they were given or picked up still drops |
| `notices` | `true` | Whether players are told when a sigil unlocks |
| `unseenDrops` | `"chance"` | Unseen drops: `"secret"` rarity only, `"chance"` adds the chance, `"shown"` names the item |
| `mods` | `{}` | The settings below, for every creature of one mod |

| Setting of a creature or mod | Meaning |
| --- | --- |
| `shown` | Whether the Bestiary lists it |
| `sigil` | Whether it has a sigil |
| `price` | Fixed sigil price |
| `pricePercent` | The worked out price in percent: `200` is twice as dear. It follows your item values |
| `kills` | Kills that unlock it |
| `boss` | Whether it counts as a boss |
| `loot` | `"full"` or `"none"` |
| `keep` | Chance, 0 to 1, that a summoned one keeps a drop, by item id |
| `profitPercent` | Its own margin |
| `countedChance` | Its own least chance |
| `codeDrops` | Items it drops from code, which the price counts |
| `trophy` | Item only it drops, or `"none"` |
| `portraitScale` | How large the page draws it |

The mod writes every creature's current settings to `generated/bestiary_reference.json` when the server starts. While the [`bestiaryEnabled`](codex.md#feature-switches) game rule is off it leaves out the prices and learns no loot.

The server tells each player whether the page exists.

A resource pack replaces a head on the contents page with `assets/equivalent_access/textures/gui/sprites/heads/<mod>/<creature>.png`.

A resource pack describes a creature with a language key, shown over its picture: `bestiary.equivalent_access.minecraft.blaze`. It replaces the sprite `codex/paper`, and the colours `ink`, `inkMuted`, `wax` and `paperRow` in `codex_theme.json`.

`milestones` and `bossMilestones` list what further kills of a creature earn. A mod's or creature's own `milestones` replaces the list, and `[]` turns them off.

Built in: Hunter at 50 kills pays 50 silver, Slayer at 100 pays 1 gold, and a boss's Champion at 10 pays 5 gold.

| Setting of a milestone | Meaning |
| --- | --- |
| `kills` | Kills that reach it; summoned creatures do not count |
| `name` | Required: what the page calls it, or a language key |
| `discount` | Percent off that creature's sigils, 0 to 99; the highest reached applies |
| `coins` | Money paid once; a milestone is remembered by name, so renaming it pays again |
| `commands` | Run once by the server; `{player}` and `{creature}` are filled in |
| `sound` | Sound event of its notice |

A resource pack changes the sounds `bestiary.buy`, `bestiary.refused`, `bestiary.unlock` and `bestiary.milestone`.

```json
{ "price": 500, "keep": { "minecraft:blaze_rod": 0.5 } }
```

A creature takes `price` or `pricePercent`, not both: whichever its file says replaces the one its mod says.

A sigil's price is what the creature's usual drops sell for without Looting, less `profitPercent`. It follows your item values until you set `price`.

"What they sell for" is at the world's [`sellPercent`](codex.md), and never less than at 75. So farming at 100 earns the same margin as at 75, and a lower `sellPercent` does not make sigils cheaper.

A drop rarer than `countedChance` is left out of the price and comes on top, unless the creature has no other drop to sell.

[Variant prices](money-and-values.md#variant-prices) are not counted: each drop counts at its item's plain `value`. If a creature drops a variant you priced higher, give its sigil a `price` of its own.

Items another mod spawns from its own code still appear whatever `loot` and `keep` say, and the sigil price does not count them.

Gear a summoned creature appears with never drops, except what a fox holds and a strider's saddle, which are a bonus. What it picks up or a player gives it always drops; `loot` and `keep` apply only to what its death makes.

Summoned creatures, what they split or turn into and what they shoot leave blocks alone. They also pick nothing up.

- `/gamerule summonedCreaturesDamageBlocks true` lets them damage blocks, and pick things up.
- Their attacks always hurt. With `mobGriefing` off nothing is damaged either way.
- A blaze that dies before its fireball lands can still leave fire, as in vanilla.

A summoned slime is the smallest size and a magma cube the next one, to match the price.

A boss is what the game tags `c:bosses`, plus the warden and the elder guardian. Their trophies are `equivalent_access:wardens_heart` and `equivalent_access:elder_guardian_eye`, valued in `economy/values.json` like any item. A trophy drops only where the creature would drop loot, so not with `doMobLoot` off.

The ender dragon has no sigil.
