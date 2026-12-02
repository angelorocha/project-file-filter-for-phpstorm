# Development

## Requirements

- JDK 21
- Gradle 9.3.1
- Network access to Gradle and JetBrains dependency repositories
- PhpStorm 2024.2 as the minimum SDK (resolved automatically)

The baseline uses Java and IntelliJ Platform Gradle plugin 2.20.1. The SDK can be resolved from JetBrains or supplied locally using `-PidePath=/path/to/PhpStorm`. No Gradle wrapper is included; the CI runner installs the pinned Gradle version.

## Standalone tests

From the repository root (POSIX shell):

```sh
mkdir -p build/filter-tests
javac -d build/filter-tests src/main/java/app/projectfilefilter/FilterSnapshot.java tests/FilterSnapshotTest.java
java -cp build/filter-tests app.projectfilefilter.FilterSnapshotTest
```

PowerShell:

```powershell
New-Item -ItemType Directory -Force build/filter-tests | Out-Null
javac -d build/filter-tests src/main/java/app/projectfilefilter/FilterSnapshot.java tests/FilterSnapshotTest.java
java -cp build/filter-tests app.projectfilefilter.FilterSnapshotTest
```

## Build / sandbox

```sh
gradle --no-daemon buildPlugin
gradle --no-daemon runIde
```

## Compatibility verification

Run `gradle --no-daemon verifyPlugin` to build and verify against the default PhpStorm 2024.2 SDK. To verify an existing distribution against a different IDE without rebuilding it:

```sh
gradle --no-daemon verifyPlugin -x buildPlugin -PideVersion=2026.1.4 -PverificationArchive=/absolute/path/to/plugin.zip
```

The CI matrix verifies the same minimum-SDK artifact against eight PhpStorm releases in separate jobs. The matrix is defined in `.github/workflows/build.yml`. The packaged descriptor must contain `since-build="242"` and no `until-build` attribute. Compatibility errors, missing dependencies and invalid plugin errors block publication; internal, deprecated and other API usage reports remain visible for review. The native tree integration still uses implementation-level APIs and requires interactive testing.

## Architecture

- `ProjectFilterStartup`: starts the per-project service on the UI thread.
- `ProjectFilterService`: attaches the filter field, schedules searches, listens for file/root changes and refreshes the native tree.
- `FilterSnapshot`: normalized filename matching and ancestor path lookup, independent of the SDK.
- `ProjectFilterProvider`: filters native nodes against the current snapshot.

The native tree integration uses implementation-level APIs. Review compatibility on every new platform build and extend the verification matrix as new IDE families are released.
