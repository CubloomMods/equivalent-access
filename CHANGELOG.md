# Changelog

## Unreleased

### Added
- Codex: a window with tabs over ProjectE's Transmutation menu, opened by its own key (default apostrophe). The Transmutation Table and tablet keep ProjectE's screen.
- Estate: virtual generators bought with EMC that pay an income every few ticks. Generator Deeds grant one.
- Shops: every file in `config/equivalent_access/shops/` is a tab that sells items for EMC, with unlock conditions and purchase limits.
- Shop entries can run `commands` instead of giving an item. A failed command refunds the purchase, and `verify` can also check that the command took effect.
- Shop `requires` conditions read the player's saved data, the Codex shows what a locked entry is missing, and a `price` can scale with how far the player is from a target.
- Milestones: reaching a threshold or meeting saved-data conditions grants a knowledge set, runs commands and shows a message. A milestone can also complete an FTB Quests custom task and show its progress.
- EMC Vouchers (five tiers) and Knowledge Scrolls, which teach the item sets in `knowledge_sets.json`.
- Summoning Sigils: whitelisted creatures, summoned where you click, one sigil per summon, stacking to 64. `summon.json` can remove their drops (`noLoot`) or thin out named ones (`lootCuts`), and shops can require a kill (`killed:<entity id>`).
- Surveyor's Compass, which finds the nearest structure.
- `chat_filters.json` hides chat lines matching your patterns.
- Commands: `/equivalentaccess learn` and `/equivalentaccess shop check`.
