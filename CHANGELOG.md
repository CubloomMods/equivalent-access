# Changelog

## Unreleased
- Summoning Sigils stack to 64 and summon where you click, like a spawn egg: on top of the block you right-click (in place of one you can walk through). Aimed at the air a sigil does nothing and is kept. One sigil is used up per summon.
- `summon.json` gets `noLoot`: when true, a creature summoned by a sigil drops no items and no experience.
- Shops: a `price` may scale with the player (`{"perMissing", "fact", "target"}`), requirements may bound a fact from above (`below`), and a command entry may `verify` its result with a fresh read of the player's data, refunding the purchase if it did not take effect.
- Milestones can require saved player data: `milestones.json` takes `facts` and a `requires` list (the same conditions shops use) next to the older `stat`/`emc` form. Statistics are checked every 2 seconds, saved-data conditions every 5, with one lazy snapshot per player and none once everything is reached.
- A milestone may name a `task`: the code of the FTB Quests custom task it completes. That task then shows a progress bar for the milestone's first condition ("12 / 50"), updated every 5 seconds; FTB Quests is reached by reflection, so it stays optional.
- `loot cuts`: `summon.json` `lootCuts` thin out named drops of summoned creatures; the statistic `killed:<entity id>` lets a shop row require a kill.
- Fact paths that all live in mod attachments are read from the attachments alone (about six times cheaper than serialising the whole player, same values).
No version has been released yet. `mod_version` is the placeholder `0.0.0-dev` until the first release, which picks its real number.

- Codex window with tabs, opened by its own key. ProjectE's Transmutation Table and tablet keep ProjectE's screen.
- Estate: virtual generators, deeds, per-minute income paid every few ticks.
- Data-driven shops (`shops/*.json`), one tab per file, with unlocks and purchase limits.
- Shop entries can **teach** instead of give: `commands` run as the buyer, charged only if they succeed (refunded otherwise).
- Shop **requirements**: `facts` name places in the player's saved data, and `requires` entries demand a stat, a minimum value, N known values of a list, or the absence of a value ("Already learned"). The server re-checks them on purchase. The Codex shows what a locked row is missing (brief on the row, the full sentence in the tooltip), and "Learned" / "Owned" for what the player already has. Entries may add tooltip `details`.
- `chat_filters.json`: a client-side list of regular expressions for chat lines to hide (default: none).
- EMC Vouchers (five tiers), Knowledge Scrolls and knowledge sets, milestones on emc / income / generators / earned.
- One-time Summoning Sigils and the Surveyor's Compass.
- `/equivalentaccess learn` and `/equivalentaccess shop check` (also parses shop commands and validates fact paths).
- Reproducible jar (identical bytes from identical sources) and a GitHub Actions workflow that builds, tests and, on a `vX.Y.Z` tag, publishes the jar with its SHA-256.
- Unit tests (JUnit 5) for requirements, purchase rules, shop parsing and row text.
