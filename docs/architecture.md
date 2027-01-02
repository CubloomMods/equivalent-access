# Architecture

How the parts of the mod fit together.

## Layout

```text
com/equivalentaccess/
  EquivalentAccess   builds the shared services and composes the features
  app/               FeatureSlice and TabSlice, the contracts features register through
  core/              constants, enums and failures
  shared/            config reading, player settings, the game rules of a world, a bounded cache, platform helpers, text formatting, request throttling and the chat filter
  features/          one folder per product area
```

## Features

| Feature | What it is | Uses |
| --- | --- | --- |
| `economy` | What things are worth, balances, coins and requirements (base) | |
| `codex` | The Codex window, selling, buying and shops (base) | `economy` |
| `chronicle` | Stories and passive income | `economy`, `codex` |
| `bestiary` | Creatures and their Summoning Sigils | `economy`, `codex` |
| `surveyor` | Compasses to places | `economy`, `codex` |
| `rewards` | Once-per-player rewards and FTB Quests progress | `economy` |
| `skills` | Schools of skills and their rank seals | `economy`, `codex` |

## Inside a feature

Every feature has the same layers and no parts. Its slice sits at its root.

| Folder | Holds |
| --- | --- |
| `domain/` | Entities, logic, use cases and interfaces, without Minecraft |
| `data/` | JSON models, repositories and data sources |
| `game/` | Items, messages, event handlers and adapters that talk to the game |
| `client/` | Screens, widgets and drawing |

Inside a layer, a folder is the plural of the type its files end with, such as `domain/calculators/` (JAVA-007).

```text
chronicle/
  domain/entities/StoryEntity.java
  domain/usecases/BuyStoryUseCase.java
  data/repositories/JsonChronicleRepository.java
  game/repositories/PlayerChronicleRepository.java
  client/screens/ChronicleScreen.java
  IncomeSlice.java
```

```text
item or message  ->  use case  ->  domain interfaces  <-  game and data implementations
```

## Composition

- `EquivalentAccess` creates the value and account parts, the player statistics and then each other slice.
- A `*Slice` creates its repositories and use cases and passes them on.
- A slice with a tab in the Codex is a `TabSlice`.
- To add a feature: the owner approves its row in [Features](#features), then add its folder and slice and list it in `EquivalentAccess`.

## Mixins

They are in `bestiary/game/mixins` and listed in `equivalent_access.mixins.json`. `LivingEntityMixin` tells what a creature carried from what its death makes.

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

`GameRuleCategoryMixin` in `shared/settings/mixins`, listed in `equivalent_access.shared.mixins.json`, adds the "Equivalent Access" section of the Game Rules screen.

## Across features

| From | To | Through |
| --- | --- | --- |
| `chronicle` | `economy` | `StatGateway`: income, stories and earned; `AccountsService` |
| `codex` | `economy` | `PriceListService`, `AccountsService`, and requirements for shops |
| `rewards` | `economy` | `PlayerStatsService`, `PlayerFactGateway` and `KnowledgeTeacherService` |
| `surveyor` | `economy` | `AccountsService` |
| `surveyor` | `codex` | `HubTabsRegistry`, `CodexHostScreen`, `SearchBoxWidget`, `CodexSessionState` and `CreatureFacesGateway` |
| `bestiary` | `codex` | `CreatureFacesGateway`, which it offers for other tabs |
| `bestiary` | `economy` | `PriceListService` and `AccountsService`, for sigils and milestone coins |
| `skills` | `economy` | `AccountsService`, player facts and requirements |
| `skills` | `codex` | `HubTabsRegistry` and `CodexHostScreen`, for its tab |
| `chronicle`, `bestiary` | `codex` | `HubTabsRegistry` and `CodexHostScreen`, for their tabs |
| `bestiary` | `codex` | `CatalogViewCalculator` and `ScrollbarCalculator` for its list, and `ClientFeedbackService` for sounds |

## Config files

The mod's defaults lie in `resources/equivalent_access/config/`, in the layout of the config folder. What no pack changes lies in `built_in/`.

Each server file has three layers: the default, then the datapacks' `data/<namespace>/equivalent_access/`, then the config folder. `LowerLayersState` holds the lower two and `JsonMergeCalculator` puts all together, the config folder winning.

`check` names a file or setting of the config folder that `built_in/known_names.json` does not list, so a new setting goes there too. The Bestiary and item values report their own.

`economy/values.json` may be split into `economy/values/<name>.json`: `FileAndFolderDataSource` reads them as one, lowest first the default, the datapacks, the folder by name, then `economy/values.json`.

A `ReloadingConfigCache` looks at its source at most once a second, and at once after a datapack load. A file that cannot be read is logged and the last good value stays.

## The Codex window

The key sends `OpenCodexPayload`, or a player right-clicks the table or the tablet, and the server opens `CodexMenu`: the player's inventory and a sell slot.

- The server opens it only by a way that the game rules leave on, and closes it when that way no longer holds.
- A tab's purchase is refused unless `CodexSessionState` says the sender has the Codex open.

- The sell slot never holds an item. A click on it, or a shift-click in the inventory, offers the stack where it is.
- The client sends what it wants to buy, never a price. The server sends the catalog of learned items with their prices.
- A sale that loses something is answered with a numbered question, and the answer must carry the same number.
- A lock on an item that does not stack is a data component on that item; the client sends only the slot. A lock on a stacking item is its id in the player's account.

The other tabs are panels that features add through `HubTabsRegistry`. They hide the menu's slots.

A player's game has no datapacks, so the server tells it what it needs: whether the Bestiary is on, and the datapacks' chat filters.
A feature that a game rule switches watches it with `SwitchState`, and sends every player its state again when it moves.

The Bestiary tab gets its whole journal when it is shown and only changed lines after that.
Drops are learned in the background, so a line can arrive before its price.

The client gets the item values when it joins and when they change, to show prices on any item with the same `AppraiserCalculator` as a sale. It never decides one.

## Notes worth knowing

- Income is set per minute but paid once a second; a carry counter keeps the fraction.
- A capped story's income is not paid on ticks: it is worked out from the game time when read, and saved before the number owned changes.
- FTB Quests parses ids typed in commands as signed 64-bit numbers, so pack tooling must generate ids below 2^63.
