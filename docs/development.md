# Development

How to build, run and release Equivalent Access.

Java 21, Minecraft 1.21.1, NeoForge; exact versions are in `gradle.properties`. Use the Gradle wrapper.

| Command | Does |
| --- | --- |
| `./gradlew spotlessApply` | Formats the Java code |
| `./gradlew build` | Checks formatting, compiles with Error Prone, tests and builds `build/libs/equivalent_access-<version>.jar` |
| `./gradlew runClient` | Starts a development client |

The shipped art is drawn by scripts; run one again after changing it, from the repository root.

| Command | Draws | Needs |
| --- | --- | --- |
| `python tools/make_scenes.py` | The generator scenes | Python |
| `python tools/make_textures.py` | Items and the Codex Table, for every look | Python |
| `python tools/make_compass_textures.py` | Compasses | Python |
| `python tooling/styles/make.py` | Window sprites and `codex_theme.json` of every look | Python, Pillow |

Install the commit hook once per clone with `tooling/hooks/install.py --repo PATH`, from a clone of engineering-standards.

Use disposable worlds for runtime checks. Check dedicated-server loading when you change common or server code.

## Releasing

1. Set the version in `gradle.properties`.
2. In `CHANGELOG.md`, name the section `## X.Y.Z - YYYY-MM-DD`, grouped under `Added`, `Changed`, `Fixed` or `Removed`.
3. Merge into `main`.
4. Join a dedicated server of the merged commit as a player: sell, buy, and buy a story and a skill.
5. With the owner's approval, tag the merged commit `vX.Y.Z` and push the tag.
6. Upload the jar to CurseForge, and update its page from [curseforge.md](curseforge.md).

The workflow builds, tests and checks the tag. It publishes the reproducible jar with a `SHA256SUMS` file, using the changelog section as release notes.

## Try it in the game

Flavours in `devpack/` start a client with a chosen set of mods, through [Packwright](https://github.com/CubloomMods/Packwright).

```
packwright play          # the plus flavour
packwright play vanilla
packwright build         # only builds the jar
```

They need Python 3.15 with Packwright installed. See Packwright's `docs/devpack.md`.
