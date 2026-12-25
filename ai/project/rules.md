# Project rules

Rules that only Equivalent Access has. The shared rules are in `ai/standards/`.

**EA-001 — Verified platform (MUST).**
- Target Minecraft 1.21.1, NeoForge 21.1.x and ProjectE 1.1.0.
- Check the exact versions in `gradle.properties` and `build.gradle`, and the actual APIs, before implementing.

**EA-002 — Stable contracts (MUST).**
- Modpacks and worlds depend on item, data component, attachment and message ids, commands, config formats, translation keys and saved data.
- Change one only with the owner's approval, and say so in the changelog.

**EA-003 — ProjectE stays in charge (MUST).**
- ProjectE keeps the transmutation rules, syncing and EMC storage. The mod changes what is drawn.
- Player EMC and knowledge are reached only through the ProjectE adapter in `shared/platform/`.

**EA-004 — Tests run without Minecraft (MUST).**
- The game libraries are not on the test classpath.
- Run `./gradlew build` before reporting a change as done.

**EA-005 — Work and releases (MUST).**
- The owner approves scope, architecture and exceptions.
- Do not merge, tag, release or create issues without the owner's approval.
- A pull request does not change the mod version.
