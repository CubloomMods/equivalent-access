# Compasses

Compasses to places, listed in `compasses/places.json`.

`compasses/places.json` lists the places a player can buy a compass for. The page shows only while it lists a place the game has.

```json
{ "searchRings": 100,
  "searchSeconds": 60,
  "places": [
    { "structure": "minecraft:village_plains", "price": 2000 },
    { "id": "mypack:portals", "structures": ["minecraft:ruined_portal", "minecraft:ruined_portal_nether"],
      "price": 2000, "name": "Ruined portal", "category": "ruins", "look": "ruined_portal" } ] }
```

| Field | Meaning |
| --- | --- |
| `searchRings` | How far a search looks, in rings of possible spots, as `/locate` counts. Default 100. |
| `searchSeconds` | When a search is given up, finding nothing. Default 60. |
| `metals` | The share of a group, in percent, that earns each coin: `{ "copper": 25, "silver": 60 }`, the default. Gold is always all of it. |
| `icons` | Item icons of the headings and pickers: `{ "categories": { "ruins": "minecraft:mossy_cobblestone" }, "sources": { "mypack": "minecraft:bell" }, "dimensions": { "mypack:moon": "minecraft:end_stone" } }`. Without one a source shows its first letter and a dimension an ender pearl. |
| `structure` | The structure the compass leads to. |
| `structures` | Several structures sold as one compass, which leads to the nearest. Needs `id`. |
| `id` | What a bought compass is remembered by. Default: the structure. |
| `price` | Paid once. Default 0. |
| `dimensions` | Where it is listed and where it can be used, such as `["minecraft:overworld"]`. See below. |
| `name` | A name or language key. Default: `place.equivalent_access.<namespace>.<path>`, else the id's words. |
| `category` | The heading it sits under. Default: from a structure tag, else `other`. |
| `look` | The art it is drawn with. Default: the id's path. |

- A player buys each compass once, then takes it out of the Codex and returns it for free.
- Two pickers narrow the page: where a place comes from, then its dimension.
- Categories start closed, one open at a time; a search opens every match.
- Each category, each source and the whole collection earns a copper, silver or gold coin as compasses are bought.
- A share is rounded up to whole compasses, so a small group may go straight to gold.
- Clicking a place's name opens its page; Alt-click marks a favourite.
- A compass that has found its place says how far it is above the hotbar while held, and in its tooltip.
- A compass never lies in the world: dropped, lost on death or left in a container, it is back in the Codex.
- A compass stays with its owner: it vanishes from anyone else's inventory.
- It can hang in an item frame, where its needle points to its place; broken out, it is back in the Codex.
- Every use searches from where the player stood, a few spots each tick, so the world keeps running.
- Where a place comes from is the first part of its id.
- Without `dimensions`, a structure's come from the biomes it spawns in.
- The game cannot tell where a command finds, so without `dimensions` such a place is under no dimension and works everywhere.
- A datapack sorts structures by adding them to `equivalent_access:compass_category/<category>` structure tags.
- A heading is named by `category.equivalent_access.<category>`.

A place's page shows what its entry says, and leaves out what it does not:

| Field | Meaning |
| --- | --- |
| `danger` | 0 to 5 marks. |
| `residents` | Up to 6 creature ids. Faces come from the Bestiary, so they show only while it is on. |
| `loot` | Up to 6 item ids. The page counts how many the player has not learned. |
| `only` | Items of `loot` found nowhere else, framed in gold. |
| `description` | A line or a language key. Default: `place.equivalent_access.<namespace>.<path>.description`. |

## A place another mod finds

A place may name a command in place of a structure. The command runs as the player with permission level 4, its chat
answer hidden, and leaves the position in a command storage, which is only read.

```json
{ "id": "steadings:church", "command": "steadings locate steadings:church", "result": "steadings:locate",
  "price": 5000, "name": "Church", "category": "strongholds" }
```

| Field | Meaning |
| --- | --- |
| `command` | What finds the place. The place is listed while the game has the command's first word. |
| `result` | The storage it writes `x` and `z` to, and optionally `found` and `dimension`. |

- The storage is used only when the command reports success.
- A command that searches over several ticks writes `pending: 1b` at once, and the answer when it has it.
- Its answer may sit under the player's UUID, `{"<uuid>": {pending: 0b, x: 1, z: 2}}`, so that two players do not collide.
- The command must write its answer every time it succeeds, or `found: 0b`, or an older position is followed.
- Any player with the compass runs it with those rights, so name only commands that are safe to repeat.
- A command that searches all at once still stops the server until it returns.

A resource pack draws a look with three square pictures of any size under
`assets/equivalent_access/textures/item/compass/<look>/`: `case.png`, `dial.png` and `needle.png`, the needle pointing up.
A look without a picture uses the one of `default`. The page's boards are the sprites under `textures/gui/sprites/compass/`.
The sounds are `compass.found` and `compass.nothing`.

To replace a whole compass, a resource pack adds `assets/equivalent_access/models/item/compass/<look>.json`, which may be
3D. It is held as the layered compass is, and draws its own needle with overrides on `equivalent_access:angle`, from 0 to 1
clockwise from up.
