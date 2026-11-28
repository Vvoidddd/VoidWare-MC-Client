# VoidWare

[**Website & free Windows download**](https://vvoidddd.github.io/VoidWare-MC-Client/) ·
[Build checks](https://github.com/Vvoidddd/VoidWare-MC-Client/actions/workflows/build.yml)

Offline-first Minecraft Java 1.21.11 utility client, built with Fabric and Java 21.
Gameplay modules are restricted to private integrated single-player worlds; opening
the world to LAN deactivates them. This is a development build, not a verified release.

![VoidWare home screen](docs/screenshots/home.png)
![VoidWare module menu](docs/screenshots/modules.png)

## Windows installer

Download `VoidWare-Setup-windows-x64.exe` directly from the
[VoidWare website](https://vvoidddd.github.io/VoidWare-MC-Client/#download).
No GitHub sign-in is required. The site includes a SHA-256 checksum and links to the
exact source commit and build checks for that download.

[Try the interactive menu](https://vvoidddd.github.io/VoidWare-MC-Client/#menu-demo)
before installing: browse all 56 modules, change settings, arrange HUD widgets, and
save demo profiles in your browser. This previews the interface; it does not run
Minecraft or change your installed client.

Each push to `main` runs both platform builds, Minecraft integration checks, the
dependency regression gate, and the actual Windows installer test before publishing
the site and installer together to GitHub Pages. CI artifacts are also available as
**VoidWare-Windows-Installer** on the successful **Build and test** run. The separate
**Windows installer** workflow supports manual artifact builds without publishing.

The installer includes VoidWare, Fabric API, Mod Menu and Text Placeholder API. It
installs the pinned Fabric Loader using the official Fabric installer, then creates
a **VoidWare 1.21.11** installation with the purple VoidWare icon in the official
Minecraft Launcher. The dark branded wizard detects standard folders and custom
launcher shortcut locations, lets you confirm the folder and choose a display name,
and supports both desktop and Microsoft Store launcher profiles. It uses
`.minecraft/voidware` as a separate game directory, preserving existing worlds and
other installations. Existing managed files and launcher profiles are backed up.

If no launcher profiles exist, setup initializes them. Reinstalling updates the same
VoidWare profile and preserves custom launcher options such as memory settings.

Requirements: Windows x64, official Minecraft Launcher, a
licensed Minecraft Java account and Internet access. Close Minecraft and its launcher
before installing. Setup bundles its own Java 21 runtime; Minecraft Launcher supplies
the game's runtime. The installer is unsigned; no automatic GitHub Release is published.

Select **VoidWare 1.21.11** in the launcher and press Play. The custom graphite/violet VoidWare
home screen replaces Minecraft's default title screen. **Right Shift** opens and closes
the module menu, including from the home screen. **Escape** closes it or goes back.
The **Installed mods** button opens Mod Menu; VoidWare's configuration button opens
its ClickGUI. Search/category controls, per-module settings and keybinds, profiles,
import/export and a draggable HUD editor are included.

The interface includes licensed Lato typography, original vector branding, category
icons, module cards, animated switches, and a compact layout for smaller windows.

## Manual installation

Install Fabric Loader **0.20.1** for Minecraft **1.21.11** using the official Fabric
installer. Put `build/libs/voidware-0.1.0-dev.jar` and Fabric API **0.141.6+1.21.11** in
the profile's `mods` directory. Mod Menu **17.0.1** and Text Placeholder API
**2.8.2+1.21.10** (declared compatible with 1.21.11) are optional for manual installs.
Do not install the `-sources.jar`.

## Development and verification

Run `./gradlew build` with JDK 21. On Windows, run
`./installer/build.ps1 -ModJar build/libs/voidware-0.1.0-dev.jar`, then
`powershell -NoProfile -File installer/test.ps1` to build and exercise the installer
against a disposable launcher directory. Dependencies are version/hash pinned in
`installer/dependencies.json`; build tools are downloaded from their upstream projects.

The **Build and test** workflow runs Java checks and an OSV dependency regression gate.
The gate retains the 41 individually recorded inherited Minecraft findings in a dated,
exact-match baseline; new findings and expired reviews fail CI. `-Strict` still fails
on all unresolved matches. Green development CI does not mean vulnerability-free.
The Fabric client integration test also verifies title/menu key handling, Mod Menu
navigation, camera restoration and selected authoritative single-player module effects.
The Windows installer workflow creates development artifacts after its own build and
installation tests. An installer artifact does not indicate a clean vulnerability scan
or completed in-game verification. See [feature status](FEATURES.md),
[security findings](SECURITY-DEPENDENCIES.md) and [development notes](DEVELOPMENT.md).

## Expansion updates

The menu now uses its own display density, independent of Minecraft's GUI scale, with a persistent category sidebar and two-column cards on ordinary desktop windows. Right Shift toggles it; Esc goes back.

Update 2 adds AutoArmor, HotbarReplenish, AutoSorter, AutoFish, AutoMine, AntiAFK, Parkour, AntiLevitation, AntiHunger, AutoEXP, AutoShear, TriggerBot, BowSpam, NoJumpDelay, AutoMount, ExtraTooltips and LagDetector: **53 modules total**. ServerBrand and estimated TPS bring the HUD to **34 widgets**. Gameplay automation retains its private-world scope; TriggerBot targets mobs, never players.

Additional commands: `/vw connect <host[:port]>`, `deathcoords`, `disconnect`, `notify <message>`, `send <message>`, `shutdown`, `hclip <distance>`, `vclip <distance>`. Clip commands work only in private worlds, accept finite distances within ±64 blocks, and reject blocked destinations. `send` sends the requested message to the current server; `connect` changes servers; `shutdown` closes Minecraft.


Update 1 added AutoTool, AutoWalk, ArmorAlert, RotationLock and Zoom, plus 21 optional HUD widgets (32 at that point). New widgets start hidden; the editor previews only visible widgets and the selected widget.

Local commands use `/vw` (or `/voidware`): `help`, `modules`, `toggle <module>`, `bind <module_id> <key|NONE>`, `panic`, `coords`, `clear`, `credits`, `openfolder`, `reload`, `reset <module>`, `yaw <angle>`, `pitch <angle>`. For example: `/vw bind zoom C`. Commands are handled locally. AutoTool and AutoWalk retain the private-world gameplay scope.

The full requested expansion is tracked in [FEATURE-ROADMAP.md](docs/FEATURE-ROADMAP.md). Planned entries are not shipped features.

## Ore mining and quarry selection

Open **Right Shift → MineBot → Settings**. MineBot uses the bundled Baritone **1.17.0** engine for Minecraft **1.21.11**; no separate Baritone download is required. VoidWare now has **56 modules and 24 commands**.

![MineBot ore and quarry controls](docs/screenshots/minebot.png)

- **Find coal:** enter `coal` and click **Start ore mining**, or run `/vw mine coal`. Ore names such as `iron`, `gold`, `diamond`, `copper`, `redstone`, `lapis` and `emerald` include their deepslate variants. Other blocks use exact IDs, such as `/vw mine minecraft:stone`; comma-separated IDs are supported.
- **Clear an area:** click **Select quarry corners** (or `/vw quarry select`), then **Shift + right-click** two opposite block corners. An outline shows the inclusive area. Click **Start selected quarry** or run `/vw quarry start`. Selection clicks do not place blocks or open containers. Nothing is excavated until you start.
- **Control a job:** use the panel's **Pause job**, **Resume job**, and **Cancel job**, or `/vw mine pause`, `/vw mine resume`, `/vw mine cancel`. `/vw mine status` reports progress; `/vw quarry` offers the same controls. `/vw panic` also stops it.

Carry suitable tools and spare dirt, cobblestone, netherrack or stone. MineBot selects tools automatically, can move tools/blocks from your inventory to the hotbar, and consumes real durability and building blocks. **Place blocks** controls bridging and upward access; digging a route can remove blocks outside the ore/quarry target. Conflicting movement, mining and inventory automation is disabled when a job starts.

Jobs run only in private single-player worlds. Opening a screen or losing focus pauses the job; closing the screen resumes it unless you explicitly paused it. Full inventory, unsuitable/near-broken tools, low health or lava contact require attention and an explicit resume. World/dimension changes, LAN publication, disabling MineBot and panic cancel jobs. Saved profiles never restart excavation. Quarry limits are 256 blocks per side and 1,000,000 blocks total. Bedrock, protected blocks and unreachable targets cannot be cleared. Ore search uses loaded/cached world data and exploration, not an instant scan of the entire world.

Baritone is distributed unchanged as a nested LGPL-3.0 Fabric mod. [Source and build instructions](https://github.com/cabaletta/baritone/tree/v1.17.0) and license notices are included in the JAR. Use VoidWare's controls; the bundled engine's raw chat prefix is disabled so it cannot bypass the world/job controls.

## Final JAR and automatic updates

[Download the final mod JAR](https://vvoidddd.github.io/VoidWare-MC-Client/downloads/voidware.jar) � [SHA-256](https://vvoidddd.github.io/VoidWare-MC-Client/downloads/voidware.jar.sha256)

GitHub Actions publishes the remapped runtime JAR as **VoidWare-Final-JAR**, and the successful main-branch deployment publishes the same JAR and `update.json` on Pages. The JAR still requires Fabric Loader and Fabric API; use the installer for a complete setup. This remains a development build, not a stable release.

Install this updater-enabled build once. Afterward, VoidWare checks for newer tested main-branch builds on startup, downloads a compatible JAR in the background, and verifies its SHA-256 and build identity. Close Minecraft and wait a few seconds before reopening: a separate Java helper waits for the game process to exit, backs up the installed JAR as `.jar.previous`, then replaces it. It never changes worlds, profiles or other mods. Updates requiring different Minecraft/Fabric dependencies ask you to use the installer instead.

Use `/vw updates` for status, `/vw updates check` to retry, `/vw updates off` to disable, or `/vw updates on` to enable. The disabled marker is `config/voidware/updates/disabled`. Network failures leave the installed JAR intact. Development runs and nonstandard mod locations do not auto-update. Diagnostics: `config/voidware/updates/last-update.log`. To roll back, close Minecraft, disable updates using the marker, and restore the `.jar.previous` file to its original JAR filename.

### Utility update (Minecraft 1.21.11)

- **InventoryCleaner**: enter comma-separated item IDs (for example `dirt,cobblestone`) in Settings. It drops one listed stack per update. The default empty list does nothing; hotbar, named items, enchanted items and damageable tools are protected by default. Pauses while a container is open. Dropped items are world entities and can be picked up again.
- **AutoTool**: configurable minimum remaining durability, optional main-inventory tool swaps, and return to the previous hotbar slot after mining. Manual slot changes are respected. Inventory swaps exchange the tool with the selected slot; returning restores hotbar selection, not the inventory swap.
- **AutoDisconnect**: saves and leaves your private world at a configurable health threshold (2 health = one heart), counting absorption. It disables itself before disconnecting. This cannot guarantee survival from a sudden lethal hit.

Feature inspiration: [RusherHack AutoTool](https://rusherhack.org/features/modules/AutoTool.html) and [InventoryCleaner](https://rusherhack.org/features/modules/InventoryCleaner.html). Implementations are original and retain VoidWare's existing local-world scope.
