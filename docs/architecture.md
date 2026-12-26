# Architecture

How the parts of the mod fit together.

## Layout

```text
com/equivalentaccess/
  EquivalentAccess   builds the shared services and composes the features
  app/               FeatureSlice and TabSlice, the contracts features register through
  core/              constants, enums and failures
  shared/            config reading, a bounded cache, platform helpers, text formatting and the chat filter
  features/          one folder per product area
```

## Features

| Feature | What it is | Uses |
| --- | --- | --- |
| `economy` | What things are worth, balances, coins and requirements (base) | |
| `codex` | The Codex window, selling, buying and shops (base) | `economy` |
| `estate` | Holdings and passive income | `economy`, `codex` |
| `bestiary` | Creatures and their Summoning Sigils | `economy`, `codex` |
| `surveyor` | The Surveyor's Compass | `economy` |
| `milestones` | Once-per-player rewards and FTB Quests progress | `economy` |

| Part | Holds |
| --- | --- |
| `economy/value` | Item values, shipped, changed by the pack and derived from recipes, and the buy and sell percentages |
| `economy/account` | Each player's balance, learned items, favourites and locked item kinds |
| `economy/money` | Coin amounts and how they are written |
| `economy/voucher` | Coin vouchers |
| `economy/knowledge` | Knowledge sets, scrolls and the learn command |
| `economy/condition` | Requirements on statistics and saved player data |
| `codex/trade` | The rules of selling and buying |
| `codex/shop` | Shop files, purchases and the shop tabs |
| `bestiary/sigil` | Summoning Sigils and their drops |

## Inside a feature

A small feature is flat. A larger one has these folders:

| Folder | Holds |
| --- | --- |
| `domain/` | Entities, rules, and interfaces to repositories and the game, without Minecraft |
| `usecases/` | One class per multi-step operation, with its params |
| `data/` | JSON models and repositories for config files |
| `integration/` | Items, registrations, messages and adapters that talk to the game |
| `client/` | Screens and client-only routing |

```text
item or message  ->  use case  ->  domain interfaces  <-  game adapters and repositories
```

## Composition

- `EquivalentAccess` creates the value and account parts, the player statistics and then each other slice.
- A `*Slice` creates its repositories and use cases and passes them on.
- A slice with a tab in the Codex is a `TabSlice`.
- To add a feature, the owner adds its row above; then add a folder with a slice and list it in `EquivalentAccess`.

## Mixins

They are in `bestiary/sigil` and listed in `equivalent_access.mixins.json`. `LivingEntityMixin` tells what a creature carried from what its death makes.

| Hook on `LivingEntity` | Notes |
| --- | --- |
| around `dropAllDeathLoot` | the gear and inventory held as the creature dies |
| around its call of `dropEquipment` | the saddles, chests and inventories dropped there |

`MobDropChanceAccessor` reads a mob's gear drop chance, to tell given gear from gear it appeared with.
`LootDropAccessor` asks whether a creature drops loot at all, so that the Bestiary's trophies follow the game.

- No NeoForge event can do this: one fires before the drops and one after, and saddles and chests are made in between.
- They only read, and act only on summoned creatures and on kills a player is credited for.
- A NeoForge update that changes a hooked method stops the game at startup, so check both when updating `neo_version`.
- Another mod that stores carried items its own way and drops them elsewhere is not covered: they count as loot.

## Across features

| From | To | Through |
| --- | --- | --- |
| `estate` | `economy` | `StatSource`: income, holdings and earned; `Accounts` |
| `codex` | `economy` | `PriceList`, `Accounts`, and requirements for shops |
| `milestones` | `economy` | `PlayerStats`, `PlayerFacts` and `KnowledgeTeacher` |
| `surveyor` | `economy` | `Accounts` |
| `bestiary` | `economy` | `PriceList` and `Accounts`, for sigils and milestone coins |
| `estate`, `bestiary` | `codex` | `HubTabs` and `CodexHost`, for their tabs |
| `bestiary` | `codex` | `CatalogView` and `Scrollbar` for its list, and `ClientFeedback` for sounds |

## Config files

A `ReloadingConfig` looks at its source at most once a second. A file that cannot be read is logged and the last good value stays.

## The Codex window

The key sends `OpenCodexPayload`, or a player right-clicks the table or the tablet, and the server opens `CodexMenu`: the player's inventory and a sell slot.

- The server opens it only by a way that `access.json` leaves on, and closes it when that way no longer holds.
- A tab's purchase is refused unless `CodexSession` says the sender has the Codex open.

- The sell slot never holds an item. A click on it, or a shift-click in the inventory, offers the stack where it is.
- The client sends what it wants to buy, never a price. The server sends the catalog of learned items with their prices.
- A sale that loses something is answered with a numbered question, and the answer must carry the same number.
- A lock on an item that does not stack is a data component on that item; the client sends only the slot. A lock on a stacking item is its id in the player's account.

The other tabs are panels that features add through `HubTabs`. They hide the menu's slots.

The Bestiary tab gets its whole journal when it is shown and only changed lines after that.
Drops are learned in the background, so a line can arrive before its price.

The client gets the item values when it joins and when they change, to show prices on any item with the same `Appraiser` as a sale. It never decides one.

## Notes worth knowing

- Income is set per minute but paid once a second; a carry counter keeps the fraction.
- A capped holding's income is not paid on ticks: it is worked out from the game time when read, and saved before the number owned changes.
- FTB Quests parses ids typed in commands as signed 64-bit numbers, so pack tooling must generate ids below 2^63.
