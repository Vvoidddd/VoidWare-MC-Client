# Contributing

Use JDK 21 and the checked-in Gradle wrapper. Run `./gradlew build dependencyInventory`
and `pwsh ./tools/scan-dependencies.ps1` before submitting changes. Keep the exact
Minecraft target and one mapping set; inspect resolved game sources rather than
guessing signatures. Describe actual test results and remaining runtime gaps.

Keep modules independently named, document settings and restrictions, and clean up
temporary state when disabled, disconnected or switched to another world. Gameplay
automation must never run on external servers or a LAN-published integrated server.
Do not add bypasses, credentials, remote command execution, telemetry or updater code.

Never commit `run/`, local worlds, generated logs, authentication data or IDE state.
Use the contributor's configured Git identity; no automated force-pushes.
Release publication requires completed runtime/security checks and owner authorization.
