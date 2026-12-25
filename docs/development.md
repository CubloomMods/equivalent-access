# Development

How to build, run and release Equivalent Access.

Java 21, Minecraft 1.21.1, NeoForge; exact versions are in `gradle.properties`. Use the Gradle wrapper.

| Command | Does |
| --- | --- |
| `./gradlew spotlessApply` | Formats the Java code |
| `./gradlew build` | Checks formatting, compiles with Error Prone, tests and builds `build/libs/equivalent_access-<version>.jar` |
| `./gradlew runClient` | Starts a development client |

Install the commit hook once per clone with `tooling/hooks/install.py --repo PATH`, from a clone of engineering-standards.

ProjectE is a `compileOnly` dependency from CurseMaven. To test in the development client, put its jar in `run/mods`.

Use disposable worlds for runtime checks. Check dedicated-server loading when you change common or server code.

## Releasing

1. Set the version in `gradle.properties`.
2. In `CHANGELOG.md`, name the section `## X.Y.Z - YYYY-MM-DD`, grouped under `Added`, `Changed`, `Fixed` or `Removed`.
3. Merge into `main`.
4. With the owner's approval, tag the merged commit `vX.Y.Z` and push the tag.

The workflow builds, tests and checks the tag. It publishes the reproducible jar with a `SHA256SUMS` file, using the changelog section as release notes.
