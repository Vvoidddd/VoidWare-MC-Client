VOIDWARE - WINDOWS INSTALLER (DEVELOPMENT BUILD)

Installs Fabric Loader 0.20.1 for Minecraft 1.21.11, VoidWare, Fabric API,
Mod Menu 17.0.1 and its Text Placeholder API dependency.

Requires Windows x64, the official Minecraft Launcher, a licensed Minecraft Java
account, and Internet access for Fabric libraries and Minecraft downloads.
Close both launcher and game before installing.
The installer bundles Java 21 for setup; no system Java installation is required.
Minecraft Launcher manages the game's own Java runtime.

Setup detects standard Minecraft data folders and launcher shortcuts that specify
a custom --workDir. Confirm the detected location, choose another detected folder,
or Browse if you use a different location. Both desktop and Microsoft Store
versions of the official launcher are supported. If no profile files exist yet,
setup initializes them; you still need the official launcher and a Java account.

Setup creates a separate game directory at .minecraft/voidware and a launcher
installation named "VoidWare 1.21.11" with a custom purple VoidWare icon. You can
choose another display name during setup. Reinstalling updates the same profile
and retains custom launcher options such as memory arguments. Existing
profiles, mods and worlds outside this directory are preserved. Managed files
are backed up before replacement; failed installation restores those files.
Downloaded Fabric version/library files can remain after a failed attempt.

After installation, select VoidWare 1.21.11 in Minecraft Launcher and press Play.
Press Right Shift to open or close VoidWare; Escape closes or goes back.
The custom VoidWare title screen includes an Installed mods button for Mod Menu.
Gameplay modules only activate in private integrated single-player worlds.

This installer is unsigned. Builds are development artifacts, not verified
production releases. See SECURITY-DEPENDENCIES.md for inherited Minecraft
dependency advisories and the repository's feature verification status.

Third-party components retain their licenses: Fabric Installer (Apache-2.0),
Fabric API (Apache-2.0), Mod Menu (MIT), Text Placeholder API (LGPL-3.0),
and Eclipse Temurin/OpenJDK (GPL-2.0 with Classpath Exception).
Java license notices are in runtime/legal. Upstream source:
https://github.com/FabricMC/fabric-installer
https://github.com/FabricMC/fabric
https://github.com/TerraformersMC/ModMenu
https://github.com/Patbox/TextPlaceholderAPI
https://github.com/adoptium/temurin21-binaries

Automatic updates: this build checks for newer tested VoidWare JARs at startup.
When an update is ready, close Minecraft and wait a few seconds before reopening.
The updater preserves a .jar.previous backup. Use /vw updates for status,
/vw updates off to disable, or /vw updates on to enable.
Updates requiring different Minecraft/Fabric dependencies need a new installer.
