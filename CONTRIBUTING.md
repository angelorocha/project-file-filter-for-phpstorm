# Contributing

Thanks for helping improve Project File Filter.

Open an issue for a bug or significant proposed change before starting. Include the IDE name, exact build, plugin version, OS, steps to reproduce and expected behavior. Use synthetic projects and sanitized logs/screenshots only.

## Pull requests

1. Fork the repository and create a focused branch from `main`.
2. Follow the existing Java style; use English identifiers, comments and UI strings.
3. Add or update tests for filtering changes and document any compatibility changes.
4. Run the tests and `buildPlugin` described in [development](docs/DEVELOPMENT.md).
5. Open a pull request explaining the change, test results and any known limitations.

Keep dependencies minimal. Do not introduce telemetry, upload project data, commit secrets or bundle third-party IDE binaries. Preserve the native Project tool window experience.

By submitting contributions, you agree that they may be distributed under the repository's MIT license. Submit only material you are authorized to share. Treat contributors respectfully; harassment and discriminatory behavior are not welcome.
