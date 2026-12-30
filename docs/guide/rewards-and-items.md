# Rewards, items and chat filter

Once-a-player rewards, the items a pack can give, and hiding chat lines.

## Rewards

`rewards/rewards.json` is `{"facts": {...}, "rewards": [...]}`. A reward runs once a player, when all its conditions hold.

| Field | Meaning |
| --- | --- |
| `id` | What a reward already given is remembered by. |
| `stat` | `coins` (default), `income`, `holdings` or `earned`, checked every 2 seconds. |
| `coins` | The number `stat` must reach. |
| `requires` | Conditions as in a shop file, checked every 5 seconds, see [Requirements](shops.md#requirements-facts-and-requires). |
| `knowledge` | Optional. A knowledge set to teach. |
| `commands` | Run by the server; `%player%` is replaced. |
| `message` | Shown to the player. |
| `task` | Optional. The code of an FTB Quests custom task that the reward completes and whose bar shows its progress. |

- A reward needs `coins` or a `requires` list.
- `requires` may read the player's saved data through the file's `facts`. A path that does not exist yet reads as missing data.

## Knowledge sets

`rewards/knowledge_sets.json` holds named lists of items that a Knowledge Scroll or a reward teaches. `#tag` entries are allowed, and items without a value are skipped.

## Items

Give these with `/give` or as quest rewards.

- `equivalent_access:coin_voucher_<bronze|silver|gold|platinum|diamond>[equivalent_access:coins=5000]`
- `equivalent_access:holding_deed[equivalent_access:holding="workshop"]`
- `equivalent_access:knowledge_scroll[equivalent_access:set="starter"]`
- `equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]` (any creature with a sigil; right-click a block to summon it there, one sigil per summon, stacks to 64)

## Chat filter

`chat_filters.json` hides system chat lines on the client, such as noise another mod prints after a shop's command.

```json
{ "hide": ["^Learned spell: "] }
```

- Each entry is a regular expression, and invalid ones are skipped and logged.
- Messages above the hotbar are never touched.
- Nothing is hidden by default.
