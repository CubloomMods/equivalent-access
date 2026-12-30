# Money and values

The coins, what each item is worth and what selling it pays.

## Coins

Every value and price in every file is a plain number. Coins only decide how that number is shown.

With the mod's own coins, 100 copper is 1 silver and 100 silver is 1 gold, so `25000` shows as 2 gold 50 silver.

A pack can set its own coins in `economy/settings.json`, one to four, lowest first:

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

## Buying and selling

`economy/settings.json` also sets the percentages of an item's value.

| Field | Meaning |
| --- | --- |
| `buyPercent` | What buying costs. Default 100, at least 1. |
| `sellPercent` | What selling pays. Default 75, at least 0. |

A `sellPercent` above `buyPercent` is logged as a warning and sells at `buyPercent`. The world's [sale income](codex.md) scales what selling pays.

## Item values

- The mod sets the value of what is dug, gathered or looted.
- A crafted item is worth what its cheapest recipe uses up, shared over how many it makes, and may have a fraction.
- Crafting, smelting, stonecutting and smithing recipes count, those of mods and datapacks included.
- Your `economy/values.json` entries replace both, and everything made from them follows.
- `"builtInValues": false` in `economy/values.json` drops the mod's own values: only yours count, and what recipes make of them.

`economy/values.json` holds your changes. The mod's own file holds rules that price enchantments:

- Each enchantment adds to a book or to gear that wears, and each further level doubles its price.
- Curses add nothing. Take the rules out with `"remove": true` and enchantments are worth nothing extra.

A change looks like this:

```json
{ "values": { "minecraft:diamond": 800, "minecraft:elytra": 0, "#minecraft:logs": 6 } }
```

- A number is the item's value, and `0` means the item cannot be traded.
- `#` names an item tag, and an item beats its tag.
- An item can instead have an object with `value`, `learns` or both.

### Files in `economy/values/`

A large pack can keep its entries in more files, such as `economy/values/ores.json`, each written as `economy/values.json` is.

- Lowest first: datapacks, then `economy/values/` by file name, then `economy/values.json`.
- `check` names an item listed in two of your files.
- A broken file in `economy/values/` is left out, and `check` names it.

### Value and learns

`learns` is what selling the item teaches. Leave it out for the item itself, name another item, or use `false` for nothing.

```json
{ "values": {
  "minecraft:enchanted_book": { "value": 200, "learns": "minecraft:book" },
  "minecraft:nether_star": { "value": 5000, "learns": false } } }
```

| Entry | Value comes from | Selling teaches |
| --- | --- | --- |
| `200` | 200 | Itself |
| `{ "learns": "minecraft:book" }` | The book | The book |
| `{ "value": 200, "learns": "minecraft:book" }` | 200 | The book |
| `{ "value": 5000, "learns": false }` | 5000 | Nothing |
| `{ "learns": false }` | Its normal value | Nothing |

- `value` still takes the sell percentage: 200 at 75% pays 150.
- An item that teaches nothing cannot be bought, even if a player learned it before. Knowledge sets and rewards skip it.
- An item that names one that teaches nothing teaches nothing too.
- A tag takes a number, or an object with `value` and rules.

### Variant prices

One item id can be many things, such as each potion. A rule prices them by the data on the stack.

```json
{ "values": {
  "minecraft:potion": {
    "by": "minecraft:potion_contents", "field": "potion",
    "prices": { "20": ["swiftness", "healing"], "50": ["strong_healing"] } },
  "minecraft:ominous_bottle": {
    "value": 100,
    "by": "minecraft:ominous_bottle_amplifier",
    "times": { "1": 2, "4": 10 } } } }
```

| Word | Meaning |
| --- | --- |
| `by` | The data component read, as `/data get entity @s SelectedItem` shows it |
| `field` | The part inside it, with dots for deeper parts; left out when the component is one value |
| `prices` | The value of a variant, as `"name": price` or `"price": ["name"]` |
| `times` | What the value is multiplied by at each level |

- A short name such as `swiftness` belongs to the item's mod, here `minecraft:swiftness`. Write other mods in full.
- A stack that matches nothing keeps the item's `value`. Without one it cannot be sold.
- Rules change only the value. Use `learns` to say what a sale teaches: a spell tome needs `"learns": false`.
- Buying gives the plain item at its `value`.
- A player who can turn a plain item into a dearer variant earns the difference, so price variants with that in mind.

Several rules go in a list and apply in order:

```json
"mymod:sword": { "value": 100, "rules": [
  { "by": "mymod:material", "prices": { "steel": 400 } },
  { "by": "mymod:quality", "times": { "3": 2 } } ] }
```

`/equivalentaccess value get` with the item in your hand shows what each rule reads and what that stack is worth.

### List prices

Some data is a list, such as enchantments. An `each` rule adds a price for every entry to the value.

```json
{ "values": {
  "minecraft:enchanted_book": {
    "value": 200, "learns": "minecraft:book",
    "each": "minecraft:stored_enchantments", "field": "levels",
    "prices": { "sharpness": 100, "mending": 1500 }, "per_level": 2 },
  "#minecraft:enchantable/durability": {
    "each": "minecraft:enchantments", "field": "levels",
    "prices": { "sharpness": [100, 250, 600], "mending": 1500 } } } }
```

| Word | Meaning |
| --- | --- |
| `each` | The data component that holds the list |
| `field` | The path to the list. `*` goes through every entry, as in `spells.*.recipe` |
| `prices` | `"name": price`, `"name": [level 1, level 2]` or `"price": ["name"]` |
| `per_level` | What each level above 1 multiplies the price by. Without it, price times level |
| `name`, `level` | For a list of objects, the words they use. Default `id` and `level` |

- The book above with Sharpness III and Mending is worth 200 + 400 + 1500 = 2100.
- A short name belongs to the data component's mod, such as `minecraft:sharpness`.
- A level with decimals is that share of the level 1 price.
- Without a `value`, the item sells for the sum of its entries, and not at all without any.
- A rule cannot read `minecraft:container`, `bundle_contents` or `charged_projectiles`: what they hold is already paid for, item by item.
- A key that starts with `#` gives its rules to every item of the tag, after the item's own. Its items are not taught or changed otherwise.
- `check` warns when one level is worth more than two of the level below, as joining them at an anvil then makes money.

## Selling rules

- A potion, a tipped arrow and an enchanted book sell as the glass bottle, the arrow and the book: the player learns that item.
- They are worth what it is, until you give them a `value` of their own, which changes only them.
- A price above the glass bottle's for `minecraft:potion` lets players earn by filling bottles with water.
- A price is the item's value times the buy or sell percentage. A purchase or sale is rounded **up** to a whole number once, on its total.
- A damaged item pays by the durability left.
- A loaded crossbow pays for the arrows it used; the two extra arrows of multishot pay nothing.
- A modded item that has things inside is not sold. It is asked through NeoForge's item capability and the items named in its data, with nothing made for a particular mod.
- A modded item that carries a storage id, and reports nothing inside or cannot say, is sold only after a warning that anything inside is destroyed.
- The tablet in use cannot be moved, dropped or sold while its Codex is open.
- A locked item, or a container holding one, is not sold. A locked shulker box keeps its lock when placed and broken.
- A filled container pays for itself and its contents and teaches both. It cannot be sold while anything inside has no value.
- Filled, damaged, enchanted and renamed items are sold only after a confirmation. Buying back gives a plain new item. What a mod writes on an item merely for having it does not count as a change.

## Pricing tips

- Size prices with a simulation of an efficient player (cumulative coins earned per hour), not by feel. A cost growth of about 1.25x per unit owned gave a calm curve in the reference pack.
- Keep `sellPercent` at or below `buyPercent`; a higher one is held there.
