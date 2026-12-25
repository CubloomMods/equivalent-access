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
- Balances and learned items are changed only through the `account` feature.

**EA-004 — Tests run without Minecraft (MUST).**
- The game libraries are not on the test classpath.
- Run `./gradlew build` before reporting a change as done.

**EA-005 — Work and releases (MUST).**
- The owner approves scope, architecture and exceptions.
- Do not merge, tag, release or create issues without the owner's approval.
- A pull request does not change the mod version.
