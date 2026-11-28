# Development

Target: Minecraft 1.21.11, official Mojang mappings, JDK 21, Fabric Loader 0.20.1,
Fabric API 0.141.6+1.21.11, Loom 1.14.10, Gradle 9.2.1.

Initial inspection (2026-11-26): the local directory and authorized upstream repository
were empty. There was no source, history, wrapper, or test suite to preserve.
Git identity matched the connected owner account. GitHub CLI was not installed;
Git Credential Manager and the authorized GitHub connector are available.

Install JDK 21 from https://adoptium.net/temurin/releases/?version=21 and set JAVA_HOME
to its extracted directory. For this workstation the official Adoptium API archive
was downloaded under `~/.codex/tools/voidware` and SHA-256 checked before extraction.
No system Java or Git identity settings are changed.

Run `./gradlew build` (Windows: `./gradlew.bat build`) and `./gradlew runClient`.
The wrapper JAR and Gradle distribution are checked against Gradle's published SHA-256.

Milestones: build and settings/module/configuration tests; offline gameplay modules;
ClickGUI and HUD; integration/security review; real Minecraft verification; distribution.
Compilation and unit tests do not establish in-game correctness.

The Linux client-test step applies Fabric's documented
[`disableNetworkSynchronizer` CI workaround](https://github.com/FabricMC/fabric-docs/blob/main/versions/1.21.11/develop/automatic-testing.md#run-game-tests-on-github-actions).
The stock synchronizer repeatedly timed out during world loading on GitHub runners.
This flag is confined to the test process; gameplay assertions remain enabled.

The website menu preview is buildless JavaScript in `site/menu.mjs`. Its catalog in
`site/menu-data.mjs` mirrors the Java modules. To run its DOM interaction and catalog
checks, use Node 24: `cd tools/site-tests`, `npm ci --ignore-scripts`, then `npm test`.
Both CI platforms run these checks. The DOM tests exercise controls and state;
they do not replace visual browser checks. Demo profiles use a separate browser
storage key and never modify Minecraft configuration.

`./gradlew nullabilityCheck` checks main, unit-test and Minecraft-test sources using Eclipse ECJ 3.46.100 with the editor's JSpecify
annotation analysis and fails on warnings. It is also part of `check` / `build`, so
both CI platforms enforce it. Reports are under `build/reports/nullability`.
Package defaults declare non-null contracts; optional Minecraft/lifecycle state uses
`@Nullable` and checked local snapshots. Library boundaries without annotations use
explicit validation. Do not disable IDE null analysis to hide a diagnostic.

VS Code imports dependencies from Gradle, including Loom's remapped Baritone and
Mod Menu JARs. Workspace settings enable automatic build-configuration updates.
If an already-open editor still reports unresolved imports after a build-file change,
run **Java: Reload Projects** from the command palette and let the Gradle import finish.
Do not add raw release JARs to `java.project.referencedLibraries`: they use production
Minecraft mappings, while development sources use Mojang mappings. The regular
`build` task checks imports and test nullability without suppressing diagnostics.

Run `./gradlew runClientGameTest` for the Fabric client integration test. It launches
an isolated game under `build/run/clientGameTest`, exercises the custom title screen,
Right Shift and Escape handling, and creates a disposable local world. Screenshots
are written under that run's `screenshots` directory. It does not touch `run/saves`
or an installed launcher profile. Linux CI runs this using Xvfb and software OpenGL.

Windows setup: `./installer/build.ps1 -ModJar build/libs/voidware-0.1.0-dev.jar` builds
the Inno Setup executable. `powershell -NoProfile -File installer/test.ps1` exercises
the actual EXE in a disposable launcher directory, then checks reinstall, backups
and corrupt-payload rejection, plus automatic directory detection, fresh profiles,
Store/desktop profiles, custom names/icons, and retained launcher options on upgrade.
The build downloads a SHA-256-pinned Inno Setup 7.1.1
compiler from its official release and verifies pinned Modrinth/Fabric artifacts.
`jlink --bind-services` retains Java security providers required for HTTPS.

The build workflow calls the installer workflow only after both operating-system
checks pass. Main-branch pushes then package `site/`, the checked-in game screenshots,
and that run's tested installer with `python tools/build-site.py`, and deploy to
GitHub Pages. The packager verifies every local HTML asset link and the installer's
SHA-256 before upload. No frontend build framework or JavaScript runtime is required.

Run `tools/scan-dependencies.ps1 -SelfTest` for the exact-match dependency regression
gate checks, then `tools/scan-dependencies.ps1` for the live OSV query. The dated
Minecraft 1.21.11 baseline is development-only; `-Strict` is the release assessment.

## Expansion regression checks

`./gradlew build runClientGameTest` checks independent menu scaling, two-column navigation at high Minecraft GUI scale, transformed toggle clicks, AutoTool selection, command validation, AutoWalk cleanup and RotationLock in a disposable world. `npm test` in `tools/site-tests` checks the matching browser catalog and controls. The full staged feature list is in `docs/FEATURE-ROADMAP.md`; only present features belong in the interactive catalog.

## Automatic update publication

`processResources` stamps the GitHub run ID, commit and pinned dependencies into `voidware-build.properties`. `tools/build-site.py` publishes the installer bundle's actual mod JAR, a content-addressed copy, SHA-256 files and `update.json`; a mismatched run/commit aborts publication. `python tools/test-build-site.py` tests this gate with disposable payloads.

`UpdateFilesTest` launches the updater helper from the final remapped JAR without Minecraft/Fabric on its subprocess classpath, waits for a disposable parent process, and verifies replacement, backup preservation and rejection of altered content. Updater source uses only the fixed HTTPS Pages origin; development runs never contact it. A changed dependency set requires the installer. Logs and staged updates live under `config/voidware/updates`.

The ECJ check includes `src/gametest/java` and its Gradle classpath. Test fixtures validate nullable player, world, screen and module lookups explicitly. The named-item fixture uses an explicit `Component` type argument at a `@NullUnmarked` Mojang generic boundary; it does not suppress null warnings.
