# Project File Filter for PhpStorm

![Version](https://img.shields.io/badge/version-1.0.0-blue) ![PhpStorm](https://img.shields.io/badge/PhpStorm-2024.2%2B-blueviolet) ![Java](https://img.shields.io/badge/Java-21-orange) ![License](https://img.shields.io/badge/license-MIT-green)

**Live file search and filtering directly in the native PhpStorm Project tool window.**

Project File Filter is a free, open-source PhpStorm plugin that adds a search field above the project file tree. Type part of a filename to narrow the visible files as you type, while keeping their folder hierarchy intact. No separate search dialog or replacement file explorer is needed.

Unlike a file navigation popup, Project File Filter narrows the visible project tree itself, so matching files remain in context while you work.

[Contributing](CONTRIBUTING.md) · [Changelog](CHANGELOG.md)

## Features

- Filter project files by partial filename as you type, without opening a search dialog.
- Case-insensitive matching with the original directory hierarchy preserved.
- Native project tree integration and a matching file count.
- Automatic expansion for small result sets.
- Clear the filter with the clear button or Escape while the input is focused.
- Rescan on file and project-root changes; searches run locally in the IDE.

## Installation in PhpStorm

1. Open **Releases** in this GitHub repository and download `Project-File-Filter-<version>.zip` from the latest release assets (not the automatically generated source archive).
2. In PhpStorm, open **Settings → Plugins → gear icon → Install Plugin from Disk**.
3. Select the plugin ZIP without extracting it and restart the IDE if prompted.
4. Open the standard **Project** view and start typing into the filter field.

No separate JDK or Gradle installation is required for plugin users. The IDE must allow third-party plugins.

## Usage

Open the standard **Project** view in PhpStorm and enter a partial filename in the filter field. For example, type `Controller`, `config`, or `.php` to narrow the tree. Clear the field using the clear button or press **Escape** while the field is focused to restore the unfiltered view. The filter matches filenames, not file contents or full paths.

## PhpStorm compatibility

The minimum supported target is PhpStorm 2024.2 (IntelliJ Platform build 242). The plugin is compiled against that SDK with Java 21 and has no fixed upper IDE build limit.

| PhpStorm family | CI verification target |
| --- | --- |
| 2024.2 | 2024.2 |
| 2024.3 | 2024.3 |
| 2025.1 | 2025.1 |
| 2025.2 | 2025.2 |
| 2025.3 | 2025.3 |
| 2026.1 | 2026.1.4 |
| 2026.2 | 2026.2 |
| 2026.3 | 2026.3.0.1 |

Every new public release must pass JetBrains Plugin Verifier against all targets above using the same installable ZIP. See the corresponding GitHub Actions run for actual results. The original single-version baseline had user-reported success in PhpStorm 2026.1.4; the expanded range is subject to CI verification. Binary verification is not a substitute for interactive UI testing.

Newer IDE builds are not blocked by the descriptor, but compatibility with future platform changes is not guaranteed. Older builds and other JetBrains IDEs are outside the tested scope. See [validation and limitations](docs/VALIDATION.md).

## Building from source

Use JDK 21 and Gradle 9.3.1. The official JetBrains SDK is resolved by the IntelliJ Platform Gradle plugin.

```sh
gradle --no-daemon buildPlugin
```

The installable ZIP is generated under `build/distributions/`. GitHub Actions also runs standalone filter tests, validates the packaged descriptor and verifies the same plugin ZIP against the compatibility matrix; download the workflow artifact and extract its outer archive to obtain the installable ZIP.

See [development](docs/DEVELOPMENT.md) for test commands.

## Automated releases

GitHub Actions runs the tests and builds an installable ZIP on pushes to `main`, pull requests, and manual runs. After a successful build and all compatibility checks on `main`, the workflow publishes a GitHub release and creates its version tag at the exact built commit. Published versions are never overwritten. Pull requests cannot publish releases.

The release includes the installable plugin ZIP and `SHA256SUMS.txt`. Maintainers can publish the next version by updating the version in `build.gradle.kts`, `plugin.xml`, and the changelog, then merging or pushing to `main`. See [release process](docs/RELEASING.md) for details.

## Privacy

The plugin's search is local. The current implementation does not send project filenames or contents to a remote service, include analytics, or require an account. Build infrastructure downloads external dependencies; this is separate from runtime behavior.

## Support and contributions

Use GitHub Issues for reproducible bugs and feature requests. Please do not upload proprietary project files or sensitive screenshots. See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

MIT — see [LICENSE](LICENSE). This is an independent community project and is not affiliated with or endorsed by JetBrains. PhpStorm and JetBrains are trademarks of their respective owner and are referenced only to identify the intended IDE compatibility.
