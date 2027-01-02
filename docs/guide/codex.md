# The Codex

How players open the Codex and use its Collection, and how to turn ways in off.

## Opening it

Press the Codex key (default apostrophe), or right-click a Codex Table or a Codex Tablet.

- The table is crafted from 2 iron ingots, 1 book and 5 planks.
- A datapack recipe at `equivalent_access:codex_table` replaces that one.
- With the table off, the tablet is crafted from 4 gold ingots, 1 ender pearl, 2 iron ingots and 1 book: `equivalent_access:codex_tablet_alone`.
- To keep the switches on your own recipe, use `"type": "equivalent_access:codex_shaped"` with `"when"`: `table`, `tablet_from_table` or `tablet_alone`.
- The tablet is crafted from 4 gold ingots, 1 ender pearl and 1 table, replaced by a recipe at `equivalent_access:codex_tablet`.
- Their values come from their recipes, like any crafted item.


Each world holds these settings in its game rules, under "Equivalent Access".
Set them on the Game Rules screen when creating the world, or change them with `/gamerule`.

Each way in can be turned off:

| Setting | Default | Off means |
| --- | --- | --- |
| `codexTable` | on | The table cannot be crafted or used |
| `codexTablet` | on | The tablet cannot be crafted or used |
| `codexKey` | on | The key does nothing |

With all three off, the key still works.

Three percentages sit beside them:

| Setting | Default | Range | What it does |
| --- | --- | --- | --- |
| `sellPercent` | 75 | 0 to 100 | What selling pays, in percent of the buy price |
| `estateIncome` | 100 | 0 to 1000 | Scales what stories earn, not the base income. Also applies to income waiting to be collected |
| `sigilPrice` | 100 | 0 to 1000 | Scales what sigils cost, never below 1. Selling pays does not change it |

- `config/equivalent_access-common.toml` holds the values a new world starts with. A change to it needs a game restart.
- The Mods screen edits that file under Config, New worlds. It does not change a world that exists.
- The server refuses a way that is off, and an open Codex closes when its way is turned off.
- Shop and Chronicle purchases need an open Codex.
- Each shop file adds a tab, see [Shops](shops.md). The other tabs show only when they have content.

## Feature switches

Each part of the Codex has its own game rule, on by default. A switched-off part keeps what players own.

| Rule | Off means |
| --- | --- |
| `estateEnabled` | No tab and no income, base income too. Holdings stay, and stores that fill over time keep filling up to their cap |
| `bestiaryEnabled` | No tab, sigil sales or milestone rewards. Kills still count |
| `skillsEnabled` | No tab or buying. Bought skills keep working |
| `compassesEnabled` | No tab or buying. Compasses already held keep working |

## Your own settings

Each player sets their own looks and sounds under Config, You:

| Setting | Default |
| --- | --- |
| `sounds`, `soundVolume` | on, 60 |
| `notices` | on; for a sigil unlocked, a milestone reached and a story filled |
| `flyingCoins` | on |
| `priceTooltips` | `ALWAYS`; `SHIFT` shows them while Shift is held, `OFF` only inside the Codex |

## Collection

- Click buys one onto the cursor, and shift-click buys a full stack. Items you cannot afford are greyed.
- Shift-click an inventory item, or put it on the sell slot, to sell it. Right-click on the sell slot sells one.
- Selling one item learns it.
- Clicking the grid with an item from the inventory sells it; right-click sells one.
- A just-bought item does not sell on the grid until it has been in the inventory.
- Selling something that cannot be bought back asks first, and its tooltip says so in red.
- Every item shows what it sells for, in any inventory; the collection shows what one costs. Shift adds the other prices.
- The **?** beside the title explains locking.
- Search by name, or by mod with `@modid`.
- Alt-click a learned item to make it a favourite.
- Alt-click an inventory item to lock it against selling. An item that does not stack (tools, armour, shulker boxes) is locked on its own, and the lock travels with it; a stacking item (diamonds) locks every one of its kind. A box holding a locked item cannot be sold.
