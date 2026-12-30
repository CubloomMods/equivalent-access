# Config files and datapacks

Where the files are, how datapacks ship them and how the two merge.

## The config folder

Everything is plain JSON under `config/equivalent_access/`, reloaded while the game runs.

- A new install gets the example files.
- A deleted file stays deleted and counts as empty.
- To get the examples again, move the whole folder away.

| File | Holds | Read |
| --- | --- | --- |
| `access.json` | The ways into the Codex | [The Codex](codex.md) |
| `economy.json` | Coins and percentages | [Money and values](money-and-values.md) |
| `values.json`, `values/<name>.json` | Your item values | [Money and values](money-and-values.md#item-values) |
| `estate.json` | Holdings and base income | [Estate](estate.md) |
| `skills/<school>.json` | Schools of skills | [Skills](skills.md) |
| `compasses.json` | Places to sell compasses to | [Compasses](compasses.md) |
| `bestiary.json`, `bestiary/<mod>/<creature>.json` | Creatures and sigils | [Bestiary](bestiary.md) |
| `shops/<name>.json` | Shop tabs | [Shops](shops.md) |
| `rewards.json`, `knowledge_sets.json` | Rewards and what they teach | [Rewards and items](rewards-and-items.md) |
| `chat_filters.json` | Hidden chat lines | [Chat filter](rewards-and-items.md#chat-filter) |

## Datapacks

A datapack can ship any file of the config folder that the server reads, at the same path under `data/<namespace>/equivalent_access/`, such as `shops/library.json` or `bestiary/minecraft/blaze.json`. The config folder is laid over them, and `/reload` reads them again.

For `chat_filters.json`, a line is hidden when the datapacks or the player's own config file say so.

- Files of the same name become one, and the config folder wins.
- Entries with an `id` (compasses also `structure`) merge one by one: the upper entry replaces the lower one.
- An entry that holds such a list, like a rank with its skills, is merged field by field.
- Other lists are replaced, and objects merge key by key.
- `"remove": true` takes out an entry, a key or a whole file.
