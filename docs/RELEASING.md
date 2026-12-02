# Release process

## Initial publication

Confirm that the project is yours to release and the MIT license and copyright attribution are appropriate. Check for employer-owned code, credentials, proprietary screenshots and personal paths. Create a public repository named `project-file-filter-for-phpstorm` with `main` as its default branch. Enable GitHub Actions and private vulnerability reporting if available. Push the complete repository, including hidden files.

Use **Project File Filter for PhpStorm** as the public repository title. Keep the internal plugin name and identifier unchanged for upgrade continuity and potential Marketplace publication. In the repository About section, use:

> An open-source PhpStorm plugin that adds live file search and filtering directly to the native Project tool window.

Suggested topics: `phpstorm`, `phpstorm-plugin`, `phpstorm-extensions`, `file-search`, `file-filter`, `live-search`, `project-tree`, `jetbrains`, `intellij-platform`, `developer-tools`, `productivity`, `java`.

If the repository already exists, rename it in GitHub Settings rather than creating a duplicate. Existing version tags and published release assets must not be replaced.

The first successful build and complete compatibility matrix on `main` publish version `1.0.0` automatically. Review the [manual checklist](VALIDATION.md) before pushing a version intended for public distribution. For build-only validation, use a pull request or a manual run on a non-main branch (the workflow must already exist on the default branch for manual runs).

## Automated publishing

The **Build and Release** workflow runs on pushes to `main`, pull requests targeting `main`, and manual dispatch. Only successful builds with all compatibility checks passing, triggered by a push or manual run on `main` can publish.

1. Standalone filter tests run before compilation.
2. Gradle builds the plugin against the minimum SDK, PhpStorm 2024.2.
3. The Gradle and manifest versions are compared. The effective descriptor inside the distribution is checked for the correct version, minimum build 242 and absence of an upper bound. The ZIP and SHA-256 checksum are uploaded as an artifact.
4. Eight parallelizable verification jobs download the same artifact, verify its checksum and run JetBrains Plugin Verifier against their assigned PhpStorm version. All must pass before the release job can start. Reports are uploaded per target. At most two verification jobs run simultaneously. Dependency-resolution failures with HTTP 429 are retried up to twice (30 and 60 seconds); other failures are not retried. PhpStorm installer coordinates are excluded from Maven Central lookup.
5. The release job checks for an existing release and tag. If a published release exists, it skips publication without changing any assets. If an orphan tag or draft exists, it stops rather than overwriting it.
6. GitHub CLI creates a release and its tag at the exact commit that passed the build, attaches the ZIP and checksum, and generates release notes. The release is published, not left as a draft.

The release job requests `contents: write` for the built-in `GITHUB_TOKEN`. No personal access token is required. Organization policies, disabled Actions, or protected tag rules may prevent publishing. Pull requests only receive read permissions. Concurrent publications for the same version are serialized.

## Subsequent versions

Update the version in `build.gradle.kts`, `src/main/resources/META-INF/plugin.xml`, and `CHANGELOG.md`. Use patch releases for fixes, minor releases for compatible features, and major releases for incompatible changes. Extend the compatibility matrix as new IDE versions become available. Validate UI behavior separately. Merge or push the version change to `main`. No manual tag or release command is necessary.

If the version is unchanged, subsequent successful builds still produce artifacts but skip the existing release. Never reuse a published version tag for changed binaries. If an interrupted release leaves a draft or orphan tag, inspect the GitHub release and tag before resolving it manually; do not delete published tags or overwrite public assets.
