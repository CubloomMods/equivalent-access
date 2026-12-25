# Changelog

## Unreleased

### Changed

- Config changes are picked up within a second.
- A wrong generator or a repeated shop entry is skipped and logged, and the rest still load.

### Fixed

- An error from ProjectE, a modded creature or a command no longer breaks the whole action.
- The server log no longer names the player who reaches a milestone.
- A failed purchase whose refund is refused now says your EMC was not returned.

## 0.1.0 - 2026-12-22

### Added

- Codex: a tabbed window over ProjectE's Transmutation menu, opened by its own key (default apostrophe).
- Estate: buy virtual generators with EMC for passive income. Generator Deeds grant one.
- Shops: each file in `config/equivalent_access/shops/` is a tab selling items for EMC.
- Shop entries can have unlock conditions and purchase limits.
- Shop entries can run commands instead of giving an item, refunded when a command fails.
- Shop entries can require saved player data, and prices can follow the player's progress.
- Milestones grant knowledge, run commands and show a message when a player reaches a goal.
- Milestones can complete an FTB Quests custom task and show its progress.
- EMC Vouchers in five tiers, and Knowledge Scrolls that teach item sets.
- Summoning Sigils that summon whitelisted creatures where you click, with configurable drops.
- Surveyor's Compass, which finds the nearest structure.
- `chat_filters.json` hides chat lines matching your patterns.
- Commands: `/equivalentaccess learn` and `/equivalentaccess shop check`.
