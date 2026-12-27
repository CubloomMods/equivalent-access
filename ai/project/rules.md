# Project rules

Rules that only Equivalent Access has. The shared rules are in `ai/standards/`.

**EA-001 — Verified platform (MUST).**
- Target Minecraft 1.21.1 and NeoForge 21.1.x.
- Check the exact versions in `gradle.properties` and `build.gradle`, and the actual APIs, before implementing.

**EA-002 — Stable contracts (MUST).**
- Modpacks and worlds depend on item, data component, attachment and message ids, commands, config formats, translation keys and saved data.
- Change one only with the owner's approval, and say so in the changelog.
- Before version 0.2.0 compatibility is not kept: change them as the task needs and list the change in the changelog.

**EA-003 — The server owns the economy (MUST).**
- The mod owns item values, balances and learned items.
- The server decides every sale, purchase and price. A client only asks, and shows what it was told.
- Balances and learned items are changed only through `AccountEntity` and `AccountsService` of `economy`.

**EA-004 — Tests run without Minecraft (MUST).**
- The game libraries are not on the test classpath.
- Run `./gradlew build` before reporting a change as done.

**EA-005 — Work and releases (MUST).**
- The owner approves scope, architecture and exceptions.
- Do not merge, tag, release or create issues without the owner's approval.
- A pull request does not change the mod version.

**EA-006 — Accepted gains (MUST).**

The economy is built for vanilla. A review does not report these, and no code guards against them, unless the owner asks:

- Up to 1 copper gained on each item by selling one at a time.
- Gains that take play effort: farms, villager trading, mining bought ore with Fortune, flint from gravel and clay over dripstone.
- A mod or datapack recipe that makes an item for less than its set value, as some ProjectE recipes do.
- A mod or datapack recipe that duplicates an item, lowering its value toward nothing.
- A pack corrects any of these for itself in `values.json`.

A vanilla crafting, smelting, stonecutting or smithing recipe that makes money is still a bug.

**EA-007 — Accepted behaviours (MUST).**

The mod does not override these. A review does not report them, unless the owner asks:

- A summoned baby zombie that mounts a chicken already there marks that chicken as summoned, by vanilla's own jockey roll.
- Items another mod spawns from its own code never pass through the drop event, so `loot` and `keep` do not reach them and the sigil price does not count them.

**EA-008 — Defaults are examples (MUST).**

Everything a player sees as content is an example that a pack can replace or remove entirely, by config, datapack or resource pack.

- The mod writes its example config only on first install, when `config/equivalent_access/` does not exist.
- After that it never writes an example again: a deleted file stays deleted.
- A missing file means that its content is empty, and a feature with no content is not shown.
