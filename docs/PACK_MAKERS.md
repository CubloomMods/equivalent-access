# Equivalent Access for pack makers

Every config file, item and command a pack maker uses.

Equivalent Access needs only NeoForge 21.1 for Minecraft 1.21.1. Everything below is plain JSON under `config/equivalent_access/`, hot-reloaded while the game runs. A new install gets the example files; a deleted file stays deleted and counts as empty. To get the examples again, move the whole folder away.

## Datapacks
A datapack can ship any file of the config folder that the server reads, at the same path under `data/<namespace>/equivalent_access/`, such as `shops/library.json` or `bestiary/minecraft/blaze.json`. The config folder is laid over them, and `/reload` reads them again.

For `chat_filters.json`, a line is hidden when the datapacks or the player's own config file say so.

- Files of the same name become one, and the config folder wins.
- Entries with an `id` (compasses also `structure`) merge one by one: the upper entry replaces the lower one.
- An entry that holds such a list, like a rank with its skills, is merged field by field.
- Other lists are replaced, and objects merge key by key.
- `"remove": true` takes out an entry, a key or a whole file.

## The Codex (one key, tabs)
Press the Codex key (default apostrophe), or right-click a Codex Table or a Codex Tablet.

- The table is crafted from 2 iron ingots, 1 book and 5 planks.
- A datapack recipe at `equivalent_access:codex_table` replaces that one.
- The tablet is crafted from 4 gold ingots, 1 ender pearl and 1 table, replaced by a recipe at `equivalent_access:codex_tablet`.
- Their values come from their recipes, like any crafted item.

- **Collection**: every item you have learned, favourites first and then the most expensive.
  - Click buys one onto the cursor, and shift-click buys a full stack. Items you cannot afford are greyed.
  - Shift-click an inventory item, or put it on the sell slot, to sell it. Right-click on the sell slot sells one.
  - Selling one item learns it.
  - Every item shows what it sells for, in any inventory; the collection shows what one costs. Shift adds the other prices.
  - The **?** beside the title explains locking.
  - Search by name, or by mod with `@modid`.
  - Alt-click a learned item to make it a favourite.
  - Alt-click an inventory item to lock it against selling. An item that does not stack (tools, armour, shulker boxes) is locked on its own, and the lock travels with it; a stacking item (diamonds) locks every one of its kind. A box holding a locked item cannot be sold.
- **Estate**: the pack's holdings, shown only when `estate.json` has a holding. See [Estate](#estate).
- One tab per shop file.

## Skills

One file per school in `config/equivalent_access/skills/`; the file name is the school's id. A new install gets six vanilla schools, and a deleted file stays deleted. Without a school there is no Skills page.

```json
{ "name": "Water", "icon": "minecraft:water_bucket", "color": "#3C80C8", "order": 1,
  "facts": { "know": "neoforge:attachments.\"mod:magic\".knowledge.water" },
  "ranks": [
    { "id": "elementary", "name": "Elementary", "color": "#5C9C4C",
      "seal": { "price": { "perMissing": 60, "fact": "know", "target": 10 },
                "commands": ["mod knowledge water set 10"], "verify": [{ "fact": "know", "min": 10 }] },
      "skills": [ { "id": "ball", "name": "Water Ball", "icon": "minecraft:snowball", "price": 1200,
                    "commands": ["mod spell give mod:water_ball"] } ] } ] }
```

| Field | Meaning |
|---|---|
| `name`, `icon`, `color`, `order` | How the school looks and where it sits. `icon` is an item id or a whole item stack |
| `facts` | Names for places in the player's saved data, as in a shop file |
| `ranks[].id` | Required and unique in the school; a bought seal is saved under it |
| `ranks[].name`, `color` | The rank's tab |
| `ranks[].seal` | Optional. What opens the rank; without it the rank is open |
| `seal.verify` | While it holds the rank is open, however it came to hold. Without it, the seal is open once bought |
| `seal.commands` | Run when the seal is bought. A seal with `verify` and no `commands` is not sold: it only opens by itself |
| `skills[].id` | Unique in the school; purchases are saved under it |
| `price`, `requires`, `commands`, `verify` | As in a shop file, see [A shop file](#a-shop-file) |
| `skills[].after` | Ids of skills of the same school that must be owned first |
| `skills[].reapply` | Runs the commands again after a death or a return from the End |
| `skills[].also` | The id of the skill's second school, named on the card and opened by clicking it |
| `skills[].button` | Optional. Your own button on the card: see below |
| `skills[].note` | A few words on the card |

The card shows one line for each requirement: an icon, a name and `have / need`.

| Requirement | Counts |
|---|---|
| `{"stat": "killed:minecraft:zombie", "min": 20}` | that creature defeated |
| `{"stat": "killed", "min": 100}` | any creature defeated |
| `{"stat": "mined:minecraft:diamond_ore", "min": 5}` | that block mined |
| `{"stat": "mined:#minecraft:logs", "min": 64}` | any block of a tag mined |
| `{"stat": "walked", "min": 5000}` | blocks walked, sprinted or sneaked |

- These count the player's whole history in the world, and shops and rewards can use them too.
- A block that is placed and mined again counts again.
- Any requirement of a skill or seal may set `"icon"`, an item id, for its line.
- A name that does not fit its line is cut off: keep `label` short.

A button of your own, beside **Buy**, opens a school or runs commands:

```json
"button": { "label": "Go to Blade", "school": "blade" }
"button": { "label": "Say it", "commands": ["say %player% asked"] }
```

- Its commands run on the server with full permission, each time it is pressed, whether or not the skill is owned.
- It costs nothing, and a long label is cut off.

- A skill is owned once bought, or while its `verify` holds.
- A seal without `verify` is sold only while the rank below is open.
- Attribute bonuses given by command are lost on death and on a return from the End, so give them `reapply`.
- A bonus to maximum health comes back with full health after a death, and with the health held after the End.
- A pack that removes a bought skill keeps its bonus until the player's next death.
- At most 12 schools, 7 ranks a school and 13 skills a rank; more are logged and left out.
- On the front page a school's line fills with its colour by the share of its skills owned.
- The sides of its box light by the share of ranks reached; a school without seals has none.
- A green dot marks a school or rank where something can be bought now.
- Search finds skills by name in every school.

A resource pack changes the sprites under `textures/gui/sprites/skills/` (`tier.png` is the lit box side, tinted with the school\'s colour), the colours of `codex_theme.json` and the words starting `skills.equivalent_access` in the language files.

## Money
The balance is kept in copper: 100 copper is 1 silver and 100 silver is 1 gold. Prices in every file are in the lowest coin.

A pack can set its own coins in `economy.json`, one to four, lowest first:

```json
{ "money": { "coins": [
  { "name": "Copper", "icon": "copper" },
  { "name": "Silver", "icon": "silver", "worth": 100 },
  { "name": "Gold", "icon": "gold", "worth": 100 },
  { "name": "Emerald", "icon": "emerald", "worth": 1000 } ] } }
```

A single coin written as text:

```json
{ "money": { "coins": [ { "name": "Dollar", "symbol": "$", "before": true } ] } }
```

| Field | Meaning |
| --- | --- |
| `name` | A name or language key, read out by the narrator |
| `icon` | A picture: `copper`, `silver`, `gold`, `platinum`, `emerald` or `diamond` |
| `symbol` | Text beside the number, in place of `icon` |
| `before` | `true` writes the symbol before the number |
| `worth` | How many of the coin before make one, from 2 to 10000; not on the first |

- The highest coin's number is shortened past 9999, such as `12.3k`.
- Only coins with a picture fly when money comes in.
- A balance keeps its number of lowest coins when a pack changes the coins.
- Coins that cannot be used are logged, and the mod's three stay.

## Estate

`estate.json` holds the whole Estate:

```json
{ "baseIncome": 0, "capMinutes": 120,
  "holdings": [
    { "id": "mine", "name": "Iron Mine", "icon": "minecraft:iron_pickaxe",
      "baseCost": 12000, "incomePerMinute": 900, "costGrowth": 1.15,
      "capMinutes": 240, "scene": "equivalent_access:mine",
      "tiers": [ { "at": 10, "percent": 25, "capMinutes": 300, "costGrowth": 1.10 },
                 { "at": 25, "percent": 25, "capMinutes": 360 } ] } ] }
```

| Field | Meaning |
|---|---|
| `capMinutes` (the file) | How many minutes of its income a holding stores. Default 120, `0` for no cap. |
| `bulkAmount` | How many the middle seal buys, at most `mostPerPurchase`. Default 10. |
| `mostPerPurchase` | The most one purchase buys, up to 10000. Default 1000. |
| `listedInHover` | Holdings named when hovering "Collect all", up to 20. Default 8. |
| `baseCost`, `costGrowth` | The next one costs `baseCost * costGrowth^owned`. |
| `incomePerMinute` | Copper each one yields a minute. |
| `tiers` | Optional. What changes from `at` owned: see below. |
| `tiers[].percent` | Added to the yield. Percentages of the tiers reached add up. |
| `tiers[].capMinutes` | The new storage time. It does nothing on a holding whose cap is `0`. |
| `tiers[].costGrowth` | The new growth, for later buys only, so a price never drops. |
| `capMinutes` | Optional. Overrides the file's `capMinutes` for this holding; `0` pays straight to the balance. |
| `maxOwned` | Optional. The most of this holding a player can own, at least 1. Without it there is no limit. |
| `scene` | Optional. The picture of its page; without one it shows a workshop with the icon on its sign. |

- A `name` of about 16 letters fits the page header; the index cuts a longer one.
- A holding stores coins until its owner collects them, one holding at a time or all together.
- The Estate tab shows how many holdings are full, and a notice says when one fills.
- The first of a holding is bought by clicking it on the index, and only owned holdings have a page.
- It fills while the server runs, also while its owner is offline, and stops at its cap.
- A new rate or cap also applies to the time since the holding was last collected or bought.
- Changing a cap to `0` pays what was stored to the balance, once the owner is online.
- Buying is never refused by the cap: more holdings raise it.
- At `maxOwned` nothing more can be bought, a deed is kept, and lowering it takes nothing away.
- `baseIncome` is copper a minute for everyone, paid straight to the balance.
- A scene `mod:name` is four 152x52 sprites, `assets/mod/textures/gui/sprites/estate/name_1.png` to `name_4.png`.
- To make one move, stack its frames top to bottom in the PNG and add `name_1.png.mcmeta` beside it, as below.
- It grows to the next picture at each tier, or at 10, 25 and 50 owned without tiers.
- The mod brings `equivalent_access:` `farm`, `lumber_camp`, `fishery`, `mine`, `trading_post` and `workshop`.

```json
{ "animation": { "width": 152, "height": 52, "frametime": 3 } }
```

`frametime` is how many ticks each frame stays, and a PNG without the `.mcmeta` file stays still.

## Values
- The mod sets what is dug, gathered or looted.
- A crafted item is worth what its cheapest recipe uses up, shared over how many it makes, and may be a fraction of a copper.
- Crafting, smelting, stonecutting and smithing recipes count, those of mods and datapacks included.
- Your `values.json` entries replace both, and everything made from them follows.
- `"builtInValues": false` in `values.json` drops the mod's own values: only yours count, and what recipes make of them.

## Selling rules
- A potion, a tipped arrow and an enchanted book sell as the glass bottle, the arrow and the book: the player learns that item.
- They are worth what it is, until you give them a number of their own, which changes only them.
- A price above the glass bottle's for `minecraft:potion` lets players earn by filling bottles with water.
- A price is the item's value times the buy or sell percentage. A purchase or sale is rounded **up** to a whole copper once, on its total.
- A damaged item pays by the durability left.
- A loaded crossbow pays for the arrows it used; the two extra arrows of multishot pay nothing.
- A modded item that has things inside is not sold. It is asked through NeoForge's item capability and the items named in its data, with nothing made for a particular mod.
- A modded item that carries a storage id, and reports nothing inside or cannot say, is sold only after a warning that anything inside is destroyed.
- The tablet in use cannot be moved, dropped or sold while its Codex is open.
- A locked item, or a container holding one, is not sold. A locked shulker box keeps its lock when placed and broken.
- A filled container pays for itself and its contents and teaches both. It cannot be sold while anything inside has no value.
- Filled, damaged, enchanted and renamed items are sold only after a confirmation. Buying back gives a plain new item. What a mod writes on an item merely for having it does not count as a change.

## Files
| File | What it does |
|---|---|
| `values.json` | Only your changes: `{"values": {"minecraft:diamond": 800, "minecraft:elytra": 0, "#minecraft:logs": 6}}`. A number is the price in copper, `0` means it cannot be traded, `#` names an item tag, and an item beats its tag. `{"sells_as": "minecraft:book"}` makes an item trade as another one. |
| `access.json` | `table`, `tablet` and `key`, each `true` (default) or `false`: the ways into the Codex. The server refuses one that is off, and an open Codex closes when its way is turned off. Shop and Estate purchases need an open Codex. |
| `economy.json` | `buyPercent` (default 100, at least 1) and `sellPercent` (default 75, at least 0). Selling above buying is allowed and logged as a warning, since players can then earn by trading back and forth. |
| `estate.json` | The Estate: base income, the cap and the holdings, see [Estate](#estate). |
| `rewards.json` | `{"facts": {...}, "rewards": [...]}`. A reward is `{id, stat, coins (threshold), requires, knowledge (set id, optional), commands, message}`: `stat` is `coins`, `income`, `holdings` or `earned` (checked every 2 seconds); `requires` is a list of the same conditions shops use (see Requirements below) that may read the player's saved data through the file's `facts` (checked every 5 seconds). All conditions must hold. Runs once per player; `%player%` is replaced in commands. `task` (optional) is the code of an FTB Quests custom task that this reward completes and whose bar shows its progress. A path that does not exist (yet) reads as missing data. |
| `knowledge_sets.json` | Named lists of items a Knowledge Scroll or reward teaches (`#tag` entries allowed; items without a value are skipped). |
| `shops/<name>.json` | A shop tab: categories and entries, see below. |
| `chat_filters.json` | `{"hide": ["^Learned spell: "]}`: regular expressions; any system chat line that matches is hidden on the client (messages above the hotbar are never touched). Use it for noisy lines another mod prints, e.g. a raw id after a command your shop ran. Default: nothing hidden. Invalid expressions are skipped and logged. |
| `bestiary.json`, `bestiary/<mod>/<creature>.json` | Creatures and their Summoning Sigils, see [Bestiary](#bestiary). |
| `compasses.json` | The places compasses are sold for, see [Compasses](#compasses). |

## Commands (op level 2)

- `/equivalentaccess check` lists the files and datapack files that do not work, and what values, coins, skills and `bestiary.json` leave out. Other left-out entries are in the log.
- `/equivalentaccess value set <item> <copper>` gives an item a value, written to `values.json`.
- `/equivalentaccess value reset <item>` takes that entry out again.
- `/equivalentaccess value remove <item>` stops the item being traded.
- `/equivalentaccess learn <set> [players]` teaches a knowledge set.
- `/equivalentaccess bestiary edit <creature>` creates the creature's file.
- `/equivalentaccess bestiary info <creature>` shows its settings and where each comes from.
- `/equivalentaccess bestiary check` lists what does not work in the Bestiary files.
- `/equivalentaccess shop check <shop>` lists what does not work in a shop file.

## Items (give with `/give` or as quest rewards)
- `equivalent_access:coin_voucher_<bronze|silver|gold|platinum|diamond>[equivalent_access:coins=5000]`
- `equivalent_access:holding_deed[equivalent_access:holding="workshop"]`
- `equivalent_access:knowledge_scroll[equivalent_access:set="starter"]`
- `equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]` (any creature with a sigil; right-click a block to summon it there, one sigil per summon, stacks to 64)

## Compasses

`compasses.json` lists the places a player can buy a compass for. The page shows only while it lists a place the game has.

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
| `icons.categories` | Item icons of the headings, `{ "categories": { "ruins": "minecraft:mossy_cobblestone" } }`. |
| `metals` | The share of a group, in percent, that earns each coin: `{ "copper": 25, "silver": 60 }`, the default. Gold is always all of it. |
| `icons` | Item icons of the pickers: `{ "sources": { "mypack": "minecraft:bell" }, "dimensions": { "mypack:moon": "minecraft:end_stone" } }`. Without one a source shows its first letter and a dimension an ender pearl. |
| `structure` | The structure the compass leads to. |
| `structures` | Several structures sold as one compass, which leads to the nearest. Needs `id`. |
| `id` | What a bought compass is remembered by. Default: the structure. |
| `price` | Copper, paid once. Default 0. |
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

A `compasses.json` written before these fields existed shows none of them.

### A place another mod finds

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

## Bestiary

Every creature works without setup. What you set wins, and what you leave out is automatic.

A creature's file wins over `mods` in `bestiary.json`, and that wins over the rest of `bestiary.json`.

| Setting of `bestiary.json` | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | Whether the Bestiary page exists |
| `sigils` | `true` | Whether sigils can be had |
| `killsToUnlock` | `10` | Kills that unlock a sigil |
| `bossKillsToUnlock` | `3` | The same for a boss |
| `profitPercent` | `25` | What farming earns over the sigil price without Looting |
| `emptyPrice` | `20` | Price when nothing it drops can be sold, in copper |
| `moddedBossMinimum` | `10000` | Least price of an unpriced modded boss, in copper |
| `loot` | `"full"` | `"none"` stops summoned creatures leaving loot; what they were given or picked up still drops |
| `notices` | `true` | Whether players are told when a sigil unlocks |
| `unseenDrops` | `"chance"` | Unseen drops: `"secret"` rarity only, `"chance"` adds the chance, `"shown"` names the item |
| `mods` | `{}` | The settings below, for every creature of one mod |

| Setting of a creature or mod | Meaning |
| --- | --- |
| `shown` | Whether the Bestiary lists it |
| `sigil` | Whether it has a sigil |
| `price` | Fixed sigil price in copper |
| `kills` | Kills that unlock it |
| `boss` | Whether it counts as a boss |
| `loot` | `"full"` or `"none"` |
| `keep` | Chance, 0 to 1, that a summoned one keeps a drop, by item id |
| `profitPercent` | Its own margin |
| `codeDrops` | Items it drops from code, which the price counts |
| `trophy` | Item only it drops, or `"none"` |
| `portraitScale` | How large the page draws it |

The mod writes every creature's current settings to `bestiary/reference.json` when the server starts. While `enabled` is `false` it leaves out the prices and learns no loot.

The server tells each player whether the page exists.

A resource pack replaces a head on the contents page with `assets/equivalent_access/textures/gui/sprites/heads/<mod>/<creature>.png`.

A resource pack describes a creature with a language key, shown over its picture: `bestiary.equivalent_access.minecraft.blaze`. It replaces the sprite `codex/paper`, and the colours `ink`, `inkMuted`, `wax` and `paperRow` in `codex_theme.json`.

`milestones` and `bossMilestones` list what further kills of a creature earn. A mod's or creature's own `milestones` replaces the list, and `[]` turns them off.

Built in: Hunter at 50 kills pays 5 silver, Slayer at 100 pays 10, and a boss's Champion at 10 pays 50 silver.

| Setting of a milestone | Meaning |
| --- | --- |
| `kills` | Kills that reach it; summoned creatures do not count |
| `name` | Required: what the page calls it, or a language key |
| `discount` | Percent off that creature's sigils, 0 to 99; the highest reached applies |
| `coins` | Copper paid once; a milestone is remembered by name, so renaming it pays again |
| `commands` | Run once by the server; `{player}` and `{creature}` are filled in |
| `sound` | Sound event of its notice |

A resource pack changes the sounds `bestiary.buy`, `bestiary.refused`, `bestiary.unlock` and `bestiary.milestone`.

```json
{ "price": 500, "keep": { "minecraft:blaze_rod": 0.5 } }
```

A sigil's price is what the creature's drops sell for without Looting, less `profitPercent`. It follows your item values until you set `price`.

Items another mod spawns from its own code still appear whatever `loot` and `keep` say, and the sigil price does not count them.

Gear a summoned creature appears with never drops, except what a fox holds and a strider's saddle, which are a bonus. What it picks up or a player gives it always drops; `loot` and `keep` apply only to what its death makes.

A summoned slime is the smallest size and a magma cube the next one, to match the price.

A boss is what the game tags `c:bosses`, plus the warden and the elder guardian. Their trophies are `equivalent_access:wardens_heart` and `equivalent_access:elder_guardian_eye`, valued in `values.json` like any item. A trophy drops only where the creature would drop loot, so not with `doMobLoot` off.

The ender dragon has no sigil.

## A shop file
```json
{ "id": "library", "title": "Library", "icon": "mod:item", "order": 20,
  "categories": [ {"id": "fire", "name": "Fire", "icon": "minecraft:blaze_powder"} ],
  "entries": [ { "id": "fire_ball", "category": "fire", "name": "Fire Ball", "note": "Elementary", "price": 15000,
                 "stack": {"id": "mod:item", "count": 1, "components": {"mod:component": "value"}},
                 "unlock": {"stat": "income", "value": 100}, "limit": 1 } ] }
```
`stack` is a full item stack with data components, so one item id can be sold as many different things (spell tomes, enchanted books...). `unlock` is optional (same stats as rewards). `limit` is optional (max purchases per player). Check a file from the console or in game: `/equivalentaccess shop check <id>` lists entries that do not resolve, commands that do not parse and facts with invalid data paths.

### Teaching instead of giving: `commands`
An entry with `commands` runs them as the buyer (permission level 4, `%player%` = their name) instead of handing over its stack, which then serves only as the icon. Their replies are not shown in chat, and what a command says on purpose, such as `say`, still is:
```json
{ "id": "water_ball", "category": "water", "name": "Water Ball", "note": "Elementary", "price": 3000, "limit": 1,
  "stack": {"id": "mod:tome", "count": 1},
  "commands": ["execute as %player% run mod spell give mod:water_ball"] }
```
The price is charged first and **refunded if a command fails** (an exception or a result of 0); commands after the failing one do not run, but earlier ones have already run, so keep it to one command per entry when you can.

Many commands report success even when nothing changed, so also add a `lacks` requirement (below) to stop players from paying for what they already have.

### Requirements: `facts` and `requires`
A shop may declare **facts**: names for places in the player's saved data (the same data `/data get entity @s` prints, including mod attachments). Entries then list conditions that must hold, and the Codex shows what is missing ("Needs Water proficiency 25 (you have 12.4)"):
```json
"facts": { "water": "neoforge:attachments.\"mod:magic\".proficiency.water",
           "spells": "neoforge:attachments.\"mod:magic\".spells" },
...
"requires": [
  { "stat": "income", "min": 100 },
  { "fact": "water", "min": 25, "label": "Water proficiency", "short": "Water" },
  { "known": "spells", "count": 2, "of": ["mod:a", "mod:b", "mod:c"], "label": "Elementary Water spells", "short": "Know 2 Elem." },
  { "lacks": "spells", "value": "mod:water_ball", "label": "Already learned" } ]
```
- `stat`: one of Equivalent Access's own statistics (coins, income, holdings, earned).
- `fact` + `min`: a number at the fact's path. Missing data counts as 0.
- `known` + `count` + `of`: at least `count` of the listed values are in a list at the fact's path (never more than the list has).
- `fact` + `below`: a number that must stay under the bound (missing data counts as 0). Together with `min` it makes a window, e.g. "at least 10 and under 40"; `label` is the reason shown outside it.
- `lacks` + `value`: the value must **not** be in the list yet. When it is, the row shows as owned ("Learned" for command entries).
Every reason exists in two sizes. The row under an entry's name has room for roughly sixteen characters, so it shows the **brief** form ("Water 25", "Know 2 Elem."); the full sentence ("Needs Water proficiency 25 (you have 12.4)") is in the tooltip of the row and its button. `short` sets the brief name; without it a `fact` uses the first word of its `label` and a `known` says "Know N".
An entry may also list `"details": ["Mana cost: 22"]`: extra lines added to its tooltip, so the row itself can stay short (keep `note` to a single word or two).
The server re-checks every requirement when a player buys, so a modified client cannot skip them. To find a path, run `/data get entity @s neoforge:attachments` in a world with cheats. An empty list is not saved at all, which the shop treats as "nothing yet".

### Prices that follow the player: `price` as an object
`price` is a number, or an amount **per unit still missing** from a numeric fact up to a target:
```json
"price": { "perMissing": 60, "fact": "water", "target": 40 }
```
The server computes `ceil((target - value) * perMissing)` (at least 1 while anything is missing, 0 when nothing is) from the player's own data each time it shows or sells the entry; missing data counts as 0. Pair it with `"requires": [{"fact": "water", "below": 40}]` so a finished step cannot be bought again, and with a command that sets the value to the target, e.g. `mod stat water set 40`.

### Checking that the commands worked: `verify`
`"verify": [ {"fact": "water", "min": 40, "label": "Water"} ]` lists conditions checked **after** an entry's commands, with a fresh read of the player's data. If one does not hold, the purchase is refunded ("That did not take effect").

Use it for commands that report success without doing anything. An entry with `verify` must have `commands`.

## Changing the look
The mod comes in the Minecraft look, with three more in the game's **Resource Packs** menu: Archive, Brass workshop and Tech panel. A modpack can turn one on for its players the usual way.

A resource pack replaces any of these, with no change to the mod:

| File under `assets/` | What it is |
|---|---|
| `equivalent_access/textures/gui/sprites/codex/*.png` | Window, slots, sell slot, search box, tabs, scrollbar, star, padlock and sparkle |
| `equivalent_access/codex_theme.json` | Text and line colours, as `#RRGGBB` or `#AARRGGBB`, and the Estate's fades and animations, below |
| `equivalent_access/textures/font/coins.png` | The coin pictures, 8x8 each, in a row: gold, silver, copper, platinum, emerald, diamond |
| `equivalent_access/textures/item/*.png` and `textures/block/codex_table_*.png` | Item icons and the Codex Table; each look brings its own |
| `equivalent_access/textures/gui/sprites/estate/*.png` | The Estate's scenes, see [Estate](#estate) |
| `equivalent_access/lang/*.json` | All wording |
| `equivalent_access/sounds.json` | The coin and page-turn sounds |

The Estate reads these from `codex_theme.json` too:

| Key | Meaning | Default |
|---|---|---|
| `fade` | The wash over the icon of a holding not yet owned | `#A0E9D9B0` |
| `icons` | Item icons the mod picks by itself: `{ "tab.collection": "minecraft:book" }`, see below. | none |
| `badges` | The colors of a source drawn as its first letter | six |
| `tabJoin` | How far the open tab reaches down over the window's frame, 0 to 8 | 2 |
| `lockedVeil` | The shade over a locked skill | `#99140C08` |
| `noMetal` | The coin of a group that has earned none | `#5A4636` |
| `card`, `cardOff`, `cardLine` | A row's card, one not yet yours, and its edge | parchment tones |
| `track` | The empty part of a bar | `#382808` |
| `barFill`, `barNext` | Bars toward a sigil or a full store, and toward a kill milestone | green, blue |
| `barFull`, `barSilver`, `barCopper` | A full store or a gold group, and silver and copper groups | gold, silver, copper |
| `focus` | The frame around what the keyboard is on, on the Skills page | `#FFFFFF` |
| `faint` | Writing for what is not yet yours | `#99806850` |
| `fadedScene` | A tint over a scene before it inks in; its alpha says how much shows | `#66FFFFFF` |
| `inkTicks` | Ticks a first scene takes to ink in; `0` for none | 24 |
| `stampTicks` | Ticks the ink scatters after a purchase; `0` for none | 14 |
| `coinTicks` | Ticks collected coins fly; `0` for none | 24 |
| `coinsOfAKind` | The most coins of one metal that fly, up to 20 | 5 |

The keys of `icons` are `tab.<id>` (`collection`, `bestiary`, `skills`, `estate`, `compasses` or a shop's id) and `need.<kind>` for a requirement line (`coins`, `earned`, `income`, `holdings`, `killed`, `walked`, `rank`, `mined_tag`), `seal` for a rank seal's card, and `compass.stored` and `compass.carried` for the dye that says where a compass is (grey and lime by default). `sell` is the faded item in the empty sell slot; without it the lowest coin shows there.

Buttons and the search box are Minecraft's own, so a pack restyles them the vanilla way.

Players turn the sounds or the price tooltips off, or change the volume, in the mod's settings or `config/equivalent_access-client.toml`.

## Rules of thumb
- Size prices with a simulation of an efficient player (cumulative coins earned per hour), not by feel. A cost growth of about 1.25x per unit owned gave a calm curve in the reference pack.
- Keep `sellPercent` at or below `buyPercent` unless trading for profit is the point.
