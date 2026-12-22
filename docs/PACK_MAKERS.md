# Equivalent Access for pack makers

Equivalent Access is a small ProjectE add-on (NeoForge 1.21.1). It depends only on NeoForge and ProjectE. Everything below is plain JSON under `config/equivalent_access/`, hot-reloaded while the game runs, and every file is created with a harmless sample if missing.

## The Codex (one key, tabs)
Press the Codex key (default apostrophe). It opens ProjectE's Transmutation menu with our window on top: tab **Transmute** (ProjectE's slots, our layout), **Estate** (generators) and one tab per shop file. ProjectE's rules and syncing are untouched.

## Files
| File | What it does |
|---|---|
| `income.json` | `baseEmcPerMinute` for everyone, `intervalTicks` between payouts (10 = twice a second; the rate is per minute, the fraction is carried so nothing is lost). Base is 0 by default. |
| `generators.json` | The Estate: `{id, name, icon, baseCost, incomePerMinute, costGrowth}`. The next one costs `baseCost * costGrowth^owned`. |
| `milestones.json` | `{id, stat, emc (threshold), knowledge (set id, optional), commands, message}`. `stat` is `emc`, `income`, `generators` or `earned`. Runs once per player; `%player%` is replaced in commands. |
| `knowledge_sets.json` | Named lists of items a Knowledge Scroll or milestone teaches (`#tag` entries allowed; items without EMC are skipped). |
| `shops/<name>.json` | A shop tab: categories and entries, see below. |
| `summon.json`, `locator.json` | Whitelist of summonable entities for Summoning Sigils; EMC cost and radius of the Surveyor's Compass. |

## Items (give with `/give` or as quest rewards)
- `equivalent_access:emc_voucher_<bronze|silver|gold|platinum|diamond>[equivalent_access:emc=5000]`
- `equivalent_access:generator_deed[equivalent_access:generator="workshop"]`
- `equivalent_access:knowledge_scroll[equivalent_access:set="starter"]`
- `equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]` (single use, whitelisted)
- `equivalent_access:surveyor_compass[equivalent_access:locate="minecraft:ancient_city"]` (or `"#ns:tag"`)

## A shop file
```json
{ "id": "library", "title": "Library", "icon": "mod:item", "order": 20,
  "categories": [ {"id": "fire", "name": "Fire", "icon": "minecraft:blaze_powder"} ],
  "entries": [ { "id": "fire_ball", "category": "fire", "name": "Fire Ball", "note": "Elementary", "price": 15000,
                 "stack": {"id": "mod:item", "count": 1, "components": {"mod:component": "value"}},
                 "unlock": {"stat": "income", "value": 100}, "limit": 1 } ] }
```
`stack` is a full item stack with data components, so one item id can be sold as many different things (spell tomes, enchanted books...). `unlock` is optional (same stats as milestones). `limit` is optional (max purchases per player). Check a file from the console or in game: `/equivalentaccess shop check <id>` lists entries that do not resolve.

## Rules of thumb
- Never give EMC to an item that a shop also sells at a lower price (burning it would be an exploit). In the reference pack, spell tomes and treatises have no EMC for exactly this reason.
- Size prices with a simulation of an efficient player (cumulative EMC earned per hour), not by feel. A cost growth of about 1.25x per unit owned gave a calm curve in the reference pack: roughly 1.4k EMC/min after 10 hours, 16k after 50.
