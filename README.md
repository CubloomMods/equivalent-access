# Equivalent Access

A small, pack-friendly **ProjectE add-on** for Minecraft 1.21.1 (NeoForge). It gives players one window, the **Codex**, for the whole EMC economy, and gives pack makers data-driven tools to hand out EMC, knowledge and rewards.

It depends only on **NeoForge** and **ProjectE (1.1.0+)**. Everything is configured with plain JSON, hot-reloaded while the game runs.

## What it adds
- **The Codex** (one key, default apostrophe): ProjectE's own Transmutation menu in a cleaner window with tabs. ProjectE keeps doing all the rules; we only change what is drawn. The Transmutation Table and tablet keep ProjectE's own screen.
  - **Transmute**: ProjectE's slots in a tidy grid: learned items, a separate fuel group, burn, forget, lock, inputs.
  - **Estate**: virtual generators bought with EMC. They exist only in your account and pay out every few ticks. The next one of a kind costs `baseCost * growth^owned`.
  - **Shop tabs**: every file in `config/equivalent_access/shops/` becomes a tab that sells item stacks (including data components) for EMC, with unlock conditions, requirements read from the player's data, purchase limits, and entries that run commands (e.g. teach a skill) instead of giving an item.
- **Items for rewards**: EMC Vouchers (five tiers, any amount), Generator Deeds, Knowledge Scrolls, one-time Summoning Sigils, Surveyor's Compasses (find the nearest structure).
- **Milestones**: when a player's EMC, income, generators or lifetime earnings reach a threshold, grant a knowledge set, run commands, show a message. Great for completing quests automatically.
- **Chat filter**: `chat_filters.json` hides chat lines other mods print that a pack does not want to see.
- **Commands**: `/equivalentaccess learn <set> [players]`, `/equivalentaccess shop check <shop>`.

## For pack makers
See [docs/PACK_MAKERS.md](docs/PACK_MAKERS.md): every config file, every item, and a worked shop example.

## Releasing
The jar is reproducible (the same sources give the same SHA-256). To release, set the number in `gradle.properties` and add a `## X.Y.Z` section to the changelog, merge that into `main`, then tag the merged commit `vX.Y.Z` and push the tag. `.github/workflows/build.yml` builds, tests, checks that the tag equals `mod_version`, and publishes a release with the jar, a `SHA256SUMS` file and that changelog section as the release notes. A pack pins that asset by its SHA-256.

Each changelog section groups its bullets under `### Added`, `### Changed`, `### Fixed` or `### Removed`, using only the headings that have entries.

## For developers
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). In short: vertical slices, each implementing `FeatureSlice`, composed by `EquivalentAccess`. The Codex window is a `CodexScreen` that hosts `CodexPanel`s registered by the slices.

### Build
Requires Java 21. The Gradle wrapper is included.
```
./gradlew build        # produces build/libs/equivalent_access-<version>.jar
./gradlew runClient    # dev client (ProjectE is compile-only: put its jar in run/mods to test)
```
ProjectE is a `compileOnly` dependency resolved from CurseMaven (`curse.maven:projecte-226410:6611984`).

## Status
Beta. Used by the *Mineshoku: Equivalent Reincarnation* modpack, which is where it is play-tested. The economy numbers in this repository's docs are examples, not defaults: income and generators ship empty/off so other packs opt in.

## License
MIT. See [LICENSE](LICENSE). Not affiliated with ProjectE or its authors.
