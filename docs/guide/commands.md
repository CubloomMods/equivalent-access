# Commands

Commands for players, and for reading and setting values and checking files.

`/eqa` is short for `/equivalentaccess` in every command below.

All need op level 2, except `value get`, `balance` and `pay`.

## Money

| Command | Does | Who |
| --- | --- | --- |
| `/equivalentaccess balance` | Shows your coins | Everyone |
| `/equivalentaccess pay <player> <amount>` | Sends your coins to an online player | Everyone |
| `/equivalentaccess balance <player>` | Shows another player's coins | Operators |
| `/equivalentaccess balance <player> give <amount>` | Adds coins | Operators |
| `/equivalentaccess balance <player> take <amount>` | Removes coins; refused when they have fewer | Operators |
| `/equivalentaccess balance <player> set <amount>` | Sets the balance | Operators |

Amounts are plain values, as in `value set`. Players must be online.

## Check

`/equivalentaccess check` lists everything that does not work in the config files and datapacks:

- files that cannot be read and entries that were left out;
- item ids, tags and data components in your value files that name nothing, except those of mods that are not installed;
- items listed in two value files;
- list prices that make money when two entries are joined;
- shop entries, commands and data paths that do not resolve;
- creatures and items the Bestiary files name that the game does not have;
- files and settings in the config folder that the mod does not read, such as a misspelt or renamed one.

## Values

| Command | Does |
| --- | --- |
| `/equivalentaccess value get [item]` | Shows the value, prices, source and what selling teaches. Without an item, the one in your hand |
| `/equivalentaccess value report <mod>` | Counts the mod's items, those priced only by variant apart, and writes them all to `config/equivalent_access/generated/reports/<mod>.tsv` |
| `/equivalentaccess value set <item> <value>` | Gives an item a value |
| `/equivalentaccess value set hand <value> [component]` | Prices what you hold: the item, or the one line of its table |
| `/equivalentaccess value data` | Lists the data of what you hold that can be priced; a click copies the component |
| `/equivalentaccess value remove <item>` | Sets the value to 0, so the item is not traded |
| `/equivalentaccess value learns <item> <item>` | Makes selling the first teach the second |
| `/equivalentaccess value learns <item> nothing` | Makes selling teach nothing |
| `/equivalentaccess value reset <item>` | Takes the whole entry out of your value files |

- A change goes to the file that has the entry, else to `economy/values.json`.
- `set`, `remove` and `learns` keep the rest of the entry.
- The report is a tab-separated table of item, value, source and what selling teaches. It opens in any spreadsheet.

### Pricing what you hold

- Without a table for it, the item gets the value: a diamond sword is just a diamond sword.
- With a table, such as potions by their effect, only the line for what you hold changes. A table from a tag is changed on the tag.
- To start a table, name the component: `value data` shows it, then `value set hand 40 minecraft:custom_data`.
- A list such as enchantments needs an item with exactly one entry, at level I.
- A `times` table and a second table on an entry that writes `by` beside its value are edited in the file.

## Other

- `/equivalentaccess learn <set> [players]` teaches a knowledge set.
- `/equivalentaccess bestiary edit <creature>` creates the creature's file.
- `/equivalentaccess bestiary info <creature>` shows its settings and where each comes from.
- `/equivalentaccess bestiary price <creature> <coins>` fixes its sigil's price, in plain values as `value set` takes them.
- `/equivalentaccess bestiary percent <creature> <number>` sets its `pricePercent`: `200` is twice the worked out price.
- `/equivalentaccess bestiary reset <creature>` takes both out of its file.
- `price` and `percent` replace each other, a datapack's too. The world's `sigilPrice` rule still applies on top.
