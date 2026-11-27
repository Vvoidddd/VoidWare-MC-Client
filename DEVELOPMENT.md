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
