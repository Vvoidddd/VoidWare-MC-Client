# Security

Gameplay changes require an integrated server that is not published to LAN. Modules
do not implement authentication bypasses, remote exploitation, credential access,
telemetry or external command execution. The installer invokes only bundled Java and
the official Fabric installer, with fixed version identifiers.

Profiles and HUD files have size/nesting limits, validation, recovery backups and
symlink rejection. Installer downloads use HTTPS and pinned hashes. Launcher changes
preserve other profiles, use a separate game directory and are backed up before write.
Checksums detect corruption; unsigned installers do not establish publisher identity.

`./gradlew build dependencyInventory` runs unit tests and PMD and records resolved
runtime dependencies. `pwsh ./tools/scan-dependencies.ps1` queries OSV and fails on
new/unreviewed exact package-version-advisory matches or an expired review baseline.
`-Strict` fails on every match and remains the production-release assessment.
The initial scan found 41 package/advisory matches (40 distinct advisories)
in Minecraft's inherited libraries; see SECURITY-DEPENDENCIES.md. No clean security
scan is claimed. Runtime reachability and installed-profile remediation are unresolved.

PMD excludes naming/literal/null-assignment style rules and object-equality checks
where this code intentionally uses world/entity identity. Resource checks explicitly
recognize game-owned Minecraft/server singletons; owned file streams remain checked.
Compiler warnings are not suppressed. GitHub CodeQL and secret scanning have not been
claimed as completed checks.

Do not publish a production release until documented runtime checks and security
release gates pass. Installer artifacts remain development builds. Report security
issues privately through the repository owner's available GitHub contact/security
reporting channel; do not include credentials or private world data in public issues.
