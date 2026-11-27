# Feature verification status

States: Planned, In development, Implemented, Tested (automated), Verified in Minecraft,
Blocked. Implemented does not mean gameplay has been verified.

| Feature | Status | Evidence / limits |
|---|---|---|
| Module registry, lifecycle, offline restrictions, keybind edges | Tested | Core JUnit tests; live multiplayer transition still unverified |
| Eight setting types, profiles, imports, backups, recovery, world bindings | Tested | Core JUnit tests including hostile and oversized JSON |
| Custom home screen and ClickGUI | Verified in Minecraft | Wide/compact screenshots; Right Shift opens/closes, Escape returns; search/settings/profile interaction checks still partial |
| HUD/editor with 11 widgets | Tested / Implemented | Layout persistence/validation tested; live drawing unverified |
| AutoClicker, Criticals, Target Assist, Attack Cooldown | Implemented | Target Assist selects mobs, never players; hold Attack |
| Speed, Step, Fly, NoFall | Runtime checks passed | Integrated-server attribute changes, flight grant/restoration, fall-damage prevention; actual movement and shutdown cases need further coverage |
| Sprint, Jesus, SafeWalk | Implemented | Jesus provides water buoyancy, not lava walking; movement behavior remains unverified |
| Freecam | Runtime lifecycle checked | Camera detaches and restores in a real world; navigation/body-interaction checks remain |
| Mod Menu navigation | Verified in Minecraft | Installed mods screen opens and Escape returns to custom home |
| AutoEat, AutoTotem, InventoryMove, AutoRespawn, FastPlace | Implemented | AutoEat uses hotbar food; totem slot conversion unit-tested |
| Nuker, VeinMiner, Scaffold, AutoBuild, FastBreak, TimeControl, WeatherControl | Implemented | Nuker/construction Creative-only; AutoBuild builds platforms, not schematics |
| EntityESP, Tracers, StorageESP | Verified in Minecraft | Screenshot shows outlined pig, tracer and chest outline; depth-tested lines |
| Fullbright, PlayerESP, MobESP, Xray | Implemented | Fullbright enabled during live test; brightness and remaining visual behavior need targeted verification |
| TimeControl, WeatherControl | Runtime checks passed | Integrated-world day time and clear weather asserted |
| Coordinates, FPS, CPS, keystrokes, direction, biome, session, armor, target, active modules, world information | Implemented | HUD widgets, not duplicate toggle-only modules |
| Windows installer and GitHub workflow | Tested locally | Actual setup EXE installs real Fabric and four mods; backup/reinstall/corruption checks pass; hosted Actions pending |
| Production release | Blocked | Inherited dependency advisories and missing in-game verification |

The initial `runClient` attempt exited with Windows process code 1073807364. A retry
on 2026-11-27 successfully initialized Minecraft 1.21.11 and all 31 modules; its logs
also record an integrated world being opened by the user. This establishes startup,
not correct behavior of individual modules. Native computer-use inspection remains
unavailable (`failed to connect native pipe`, OS error 2), including after reset.
Subsequent Fabric client gametests run in a separate directory and verify the rows
marked above. They do not establish correctness of the remaining unverified modules.

Manual verification procedure: create a disposable local Creative world; open Right
Shift; test search, scroll, settings, profile round-trip, HUD drag/scale/resize and
Escape. Exercise each module alone and check disable restores state. Repeat movement,
inventory and fall checks in Survival. Test Freecam alongside combat/world automation;
body interactions must remain blocked. Quit/rejoin with Fly enabled, then disable it;
verify abilities restored. Publish a disposable world to LAN and confirm automation
deactivates; join a test external server and confirm all local-only modules stay inactive.
Test Xray enable/disable chunk rebuilds and shader/resource-pack compatibility separately.
