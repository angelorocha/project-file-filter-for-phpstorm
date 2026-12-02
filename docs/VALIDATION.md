# Validation and known limitations

## Evidence and scope

- The original cloud-build baseline targeted PhpStorm 2026.1.4. Initial user-reported success applies to that baseline, not to every new target.
- The compatibility update retains the original Java implementation, test fixture, plugin ID, internal name and version. The SDK target, descriptor, workflow, documentation and distribution validation are updated.
- Source review confirmed key Project View and tree expansion methods in the IntelliJ Platform 242 source tree. This is not a full SDK compilation or binary verification.
- The SDK-independent Java test suite passed all 13 assertions. The workflow YAML and shell scripts were checked locally. The distribution validator was tested on synthetic ZIP/JAR fixtures, including invalid version and build-range cases.
- Full SDK compilation, real Plugin Verifier runs, GitHub release publication and interactive UI testing were not executed in the preparation environment because SDK downloads are unavailable. The new CI workflow must pass before a new version is published.

## Compatibility policy

The build uses PhpStorm 2024.2 (build 242), Java 21 and no fixed upper build bound. The workflow verifies the same distribution against 2024.2, 2024.3, 2025.1, 2025.2, 2025.3, 2026.1.4, 2026.2 and 2026.3.0.1. Reports are retained in GitHub Actions artifacts. Binary incompatibility, missing dependencies or an invalid plugin block the release. API usage warnings remain visible and should be reviewed; the plugin intentionally integrates with implementation-level Project View APIs. Future builds are not automatically certified.

Official references:

- [Build number ranges](https://plugins.jetbrains.com/docs/intellij/build-number-ranges.html)
- [Gradle extension and verification configuration](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-extension.html)
- [Plugin Verifier](https://plugins.jetbrains.com/docs/intellij/verifying-plugin-compatibility.html)

## Manual acceptance checklist

- [ ] Install the CI-generated plugin ZIP on the minimum target, the original 2026.1.4 target and a recent target; open the standard Project view.
- [ ] Test partial filenames, mixed case, extensions, empty queries and no results.
- [ ] Check the matching count, ancestor directories and expansion for small results.
- [ ] Clear with Escape and the clear button; verify tree restoration.
- [ ] Type rapidly, clear while scanning and switch project views.
- [ ] Create, rename and delete matching files and change project roots.
- [ ] Confirm native file opening, context menus, Git and rename actions remain functional.
- [ ] Test two open projects, light/dark themes, large projects, and project reopen.
- [ ] Inspect IDE logs for errors; review the Plugin Verifier reports.

## Known limitations

- The filter scans project content and matches filenames, not file contents or full paths. Excluded files, external libraries and scratch files are not intended targets. Some IDE structural groups may remain visible.
- The search bar depends on the standard Project pane and available space in its Swing layout; it does not replace an occupied IDE header.
- Project View implementation APIs may change across IDE releases. Only the original target has initial user-reported success.
- Tree state restoration is best effort; all layout and project configurations have not been validated.

## CI rate-limit incident

A user-provided GitHub Actions screenshot shows a successful build and seven passing verification jobs. The remaining PhpStorm 2026.2 job failed during dependency resolution because Maven Central returned HTTP 429, before compatibility verification could complete. The release was blocked. The workflow now limits parallel verification to two jobs and retries dependency-resolution HTTP 429 failures twice. Maven Central excludes the `webide:PhpStorm` module; JetBrains repositories remain enabled. The full matrix, version and release gate are unchanged. These CI changes require a new remote run; local checks do not establish remote download success or UI compatibility.
