# Contributing

## Requirements

- IntelliJ IDEA 2024.3 or later
- [GitHub CLI](https://cli.github.com/) on your PATH
- `gh extension install github/gh-stack`
- `gh auth login`

## Run from source

Open this repository in IntelliJ (or Cursor) and run:

```bash
./gradlew runIde
```

or with `pkgx`

```bash
JAVA_HOME="$HOME/.pkgx/openjdk.org/v21.0.8.7" ./gradlew runIde
```

That starts a sandbox IDE with the plugin installed.

## Install a local build

```bash
./gradlew buildPlugin
```

Then in IntelliJ: **Settings → Plugins → gear → Install Plugin from Disk…** and pick the zip under `build/distributions/`.
