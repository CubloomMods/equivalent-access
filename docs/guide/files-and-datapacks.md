# Config files and datapacks

Where the files are, how datapacks ship them and how the two merge.

## The config folder

Everything is plain JSON under `config/equivalent_access/`, one folder per feature, reloaded while the game runs.

- A new install gets the example files.
- A deleted file stays deleted and counts as empty.
- To get the examples again, move the whole folder away.

| File | Holds | Read |
| --- | --- | --- |
| `access.json` | The ways into the Codex | [The Codex](codex.md) |
| `economy/settings.json` | Coins and percentages | [Money and values](money-and-values.md) |
| `economy/values.json`, `economy/values/<name>.json` | Your item values | [Money and values](money-and-values.md#item-values) |
| `estate/holdings.json` | Holdings and base income | [Estate](estate.md) |
| `skills/<school>.json` | Schools of skills | [Skills](skills.md) |
| `compasses/places.json` | Places to sell compasses to | [Compasses](compasses.md) |
| `bestiary/settings.json`, `bestiary/creatures/<mod>/<creature>.json` | Creatures and sigils | [Bestiary](bestiary.md) |
| `shops/<name>.json` | Shop tabs | [Shops](shops.md) |
| `rewards/rewards.json`, `rewards/knowledge_sets.json` | Rewards and what they teach | [Rewards and items](rewards-and-items.md) |
| `chat_filters.json` | Hidden chat lines | [Chat filter](rewards-and-items.md#chat-filter) |

The `generated/` folder holds what the mod writes: value reports and `bestiary_reference.json`.

## Datapacks

A datapack can ship any file of the config folder that the server reads, at the same path under `data/<namespace>/equivalent_access/`, such as `shops/library.json` or `bestiary/creatures/minecraft/blaze.json`. The config folder is laid over them, and `/reload` reads them again.

For `chat_filters.json`, a line is hidden when the datapacks or the player's own config file say so.

- Files of the same name become one, and the config folder wins.
- Objects merge key by key.
- Entries of these lists merge field by field, so a change needs only the name and what differs:

| List | An entry is named by |
| --- | --- |
| `milestones`, `bossMilestones` | `name` |
| `tiers` | `at` |
| Any other list of objects | `id`, or `structure` for compasses |

- Other lists, such as `loot` or `commands`, are replaced as a whole. An empty list `[]` empties any list.
- `"remove": true` takes out an entry, a key or a whole file.
- A file that starts with `"remove": true` and says more drops what is below it and keeps only what it says.
