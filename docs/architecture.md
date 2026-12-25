# Architecture

How the parts of the mod fit together.

## Layout

```text
com/equivalentaccess/
  EquivalentAccess   builds the shared services and composes the features
  app/               FeatureSlice, the contract every feature registers through
  core/              constants, enums and failures
  shared/            config reading, a bounded cache, Codex tabs, EMC wallet, ProjectE adapter, number and name formatting
  features/          one folder per capability
```

| Feature | Owns |
| --- | --- |
| `chat` | The client-side chat filter |
| `condition` | Requirements on statistics and saved player data |
| `income` | Generators, passive income, deeds and the Estate tab |
| `knowledge` | Knowledge sets, scrolls and the learn command |
| `locator` | The Surveyor's Compass |
| `milestone` | Once-per-player rewards and FTB Quests progress |
| `shop` | Shop files, purchases and the shop tabs |
| `summon` | Summoning Sigils and their drops |
| `transmutation` | The Codex window and its key |
| `voucher` | EMC vouchers |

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

- `EquivalentAccess` creates the ProjectE adapter and the player statistics, then each feature.
- A feature's `*Slice` creates its repositories and use cases and passes them on.
- To add a feature, add a folder with a `FeatureSlice` and list it in `EquivalentAccess`.

## Across features

| From | To | Through |
| --- | --- | --- |
| `income` | `condition` | `StatSource`: income, generators and earned |
| `shop`, `milestone` | `condition` | `PlayerStats` and `PlayerFacts` |
| `milestone` | `knowledge` | `KnowledgeTeacher` |
| `shop`, `milestone` | `condition` | `RequirementModel` and `FactsModel`, to read conditions from their files |
| features with a tab | `transmutation` | `HubTabs` |

## Config files

A `ReloadingConfig` looks at its source at most once a second. A file that cannot be read is logged and the last good value stays.

## The Codex window

The server opens ProjectE's Transmutation menu as usual. On the client, `ScreenEvent.Opening` swaps ProjectE's screen for `CodexScreen`, built on the same menu.

The swap happens only for the screen the Codex key asked for, within 5 seconds. The Transmutation Table and tablet keep ProjectE's own screen.

Only the screen is replaced, because slot positions are `final` and the server decides the menu type. Burning, learning, EMC rules and syncing stay ProjectE's.

ProjectE exposes 16 output slots per page: 12 regular and 4 fuel. A larger scrollable catalog would need the mod's own engine.

## Notes worth knowing

- ProjectE's output slots are indexed inside one combined inventory, so the first output slot is not index 0.
- Income is set per minute but paid every `intervalTicks`; a carry counter keeps the fraction.
- FTB Quests parses ids typed in commands as signed 64-bit numbers, so pack tooling must generate ids below 2^63.
