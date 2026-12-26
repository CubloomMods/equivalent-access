# Architecture

How the parts of the mod fit together.

## Layout

```text
com/equivalentaccess/
  EquivalentAccess   builds the shared services and composes the features
  app/               FeatureSlice, the contract every feature registers through
  core/              constants, enums and failures
  shared/            config reading, a bounded cache, Codex tabs and theme, wallet contract, coin and name formatting
  features/          one folder per capability
```

| Feature | Owns |
| --- | --- |
| `account` | Each player's balance, learned items, favourites and locked item kinds |
| `bestiary` | Creature settings, kill counts and the Bestiary tab |
| `chat` | The client-side chat filter |
| `codex` | The Codex menu, the ways into it, window, collection page, key and the lock on a single item |
| `condition` | Requirements on statistics and saved player data |
| `income` | Generators, passive income, deeds and the Estate tab |
| `knowledge` | Knowledge sets, scrolls and the learn command |
| `locator` | The Surveyor's Compass |
| `milestone` | Once-per-player rewards and FTB Quests progress |
| `shop` | Shop files, purchases and the shop tabs |
| `summon` | Summoning Sigils and their drops |
| `trade` | The rules of selling and buying |
| `value` | Item values, shipped, changed by the pack and derived from recipes, and the buy and sell percentages |
| `voucher` | Coin vouchers |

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

- `EquivalentAccess` creates the value and account features, the player statistics and then each other feature.
- A feature's `*Slice` creates its repositories and use cases and passes them on.
- To add a feature, add a folder with a `FeatureSlice` and list it in `EquivalentAccess`.

## Mixins

They are in `summon` and listed in `equivalent_access.mixins.json`. `LivingEntityMixin` tells what a creature carried from what its death makes.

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
| `income` | `condition` | `StatSource`: income, generators and earned |
| `shop`, `milestone` | `condition` | `PlayerStats` and `PlayerFacts` |
| `milestone` | `knowledge` | `KnowledgeTeacher` |
| `shop`, `milestone` | `condition` | `RequirementModel` and `FactsModel`, to read conditions from their files |
| features with a tab | `codex` | `HubTabs` and `CodexHost` in `shared/codex` |
| `codex` | `trade`, `value`, `account` | `SellUseCase`, `BuyUseCase`, `PriceList`, `Accounts` |
| `income`, `locator`, `shop`, `voucher`, `knowledge` | `account` | `Accounts` |
| `trade` | `value`, `account` | `PriceList` and `Account` |
| `knowledge` | `value` | `PriceList` |
| `bestiary` | `summon` | `SummonRules`: which sigils work and what they drop, `SummonMark` and `CarriedItems` |
| `bestiary` | `value`, `account` | `PriceList` and `Accounts`, for sigils and milestone coins |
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

- Income is set per minute but paid every `intervalTicks`; a carry counter keeps the fraction.
- A capped holding's income is not paid on ticks: it is worked out from the game time when read, and saved before the number owned changes.
- FTB Quests parses ids typed in commands as signed 64-bit numbers, so pack tooling must generate ids below 2^63.
