# Feature verification status

States: Planned, In development, Implemented, Tested (automated), Verified in Minecraft,
Blocked. Implemented does not mean gameplay has been verified.

| Feature | Status | Evidence / limits |
|---|---|---|
| Module registry, lifecycle, offline restrictions, keybind edges | Tested | Core JUnit tests; live multiplayer transition still unverified |
| Eight setting types, profiles, imports, backups, recovery, world bindings | Tested | Core JUnit tests including hostile and oversized JSON |
| Custom home screen and ClickGUI | Verified in Minecraft | Wide/compact screenshots; Right Shift opens/closes, Escape returns; search/settings/profile interaction checks still partial |
| HUD/editor with 34 widgets | Tested / Implemented | Layout persistence/validation and default screen bounds tested; individual live displays still need visual checks |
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
| Windows installer and GitHub workflow | Tested locally and in Actions | Actual setup EXE installs real Fabric and four mods; backup/reinstall/corruption checks pass; Pages publishes only after required jobs pass |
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

## Expansion update 1

| Feature | Status | Evidence / limits |
|---|---|---|
| Independent menu density | Verified in Minecraft | High GUI scale keeps all seven navigation entries and two columns; transformed toggle hit target tested; settings/profile screens share the transform |
| AutoTool | Runtime check passed | Selects iron pickaxe over stick for stone in a disposable world; skips near-broken tools |
| AutoWalk | Runtime cleanup checked | Forward key activates and is released by panic; private-world scope |
| RotationLock | Runtime check passed | Captured yaw/pitch restored after manual change |
| Zoom | Implemented / lifecycle checked | FOV return hook loads in Minecraft; original options unchanged; visual magnification still needs targeted comparison |
| ArmorAlert | Implemented | Configurable threshold and 15-second warning limit; live warning still unverified |
| 13 local commands | Implemented / partial runtime checks | Bind, invalid key/angle rejection, toggle, panic and reset tested; `/vw help` lists commands |
| 21 additional optional HUD widgets | Implemented / persistence tested | 32 total; new widgets hidden by default; large lists clipped to screen; individual live data displays still need visual checks |

[Full requested expansion tracker](docs/FEATURE-ROADMAP.md): planned work is explicitly separate from shipped controls.

## Expansion update 2

| Feature | Status | Evidence / limits |
|---|---|---|
| AutoArmor, HotbarReplenish, AutoSorter | Runtime checks passed | Survival item conservation, better helmet selection, pause with inventory open, hotbar preservation and custom-name preservation; private worlds only |
| AntiHunger, AntiLevitation | Runtime checks passed | Exhaustion cleared without refilling hunger; only levitation removed, other effects preserved |
| NoJumpDelay, AutoMine | Runtime checks passed | Jump-delay accessor reset; attack input acquired/released; actual mining and jumping need further coverage |
| AutoFish | Runtime checks passed | Cast and reel verified using a simulated synchronized bite flag; natural bite timing still needs a fishing session |
| BowSpam | Runtime checks passed | Survival arrows and bow durability consumed, held Use restored on disable |
| AutoShear, AutoMount, AutoEXP | Runtime checks passed | Sheep sheared, empty boat mounted, held experience bottles consumed through vanilla interactions |
| AntiAFK, Parkour, TriggerBot | Implemented / startup checked | Idle jumping, edge jumping and crosshair mob attacks; individual behavior still needs targeted checks; no player targeting |
| ExtraTooltips, LagDetector, ServerBrand, TPS | Implemented / partial tests | TPS sampling, cap, reset and silence tested; tooltip and lag-warning visuals remain unverified; TPS is an estimate |
| Eight additional commands | Implemented / partial runtime checks | Invalid clip distances and local notifications checked; actual external connections/chat and shutdown deliberately not exercised against real sessions |
| Website catalog and interactive demo | Tested | All 53 module IDs/settings match Java source; search, category counts, toggles, settings, profiles, HUD and keyboard controls exercised in DOM tests |

`./gradlew build runClientGameTest` and `npm test` in `tools/site-tests` cover this batch. This is not a claim that all requested features or all possible defects are resolved.

## MineBot mining and quarry update

MineBot integrates the official Baritone 1.17.0 Fabric engine for Minecraft 1.21.11. The final JAR embeds the hash-pinned engine and its native dependency; a packaging test checks the actual downloadable JAR, independent of the development classpath.

Runtime checks exercise Survival navigation to coal, collection, tool selection/durability, two-corner quarry clearing with an untouched outside marker, upward block placement to reach elevated ore, full-inventory and missing-tool pauses, cancellation and world-exit cleanup. UI and Shift-right-click callback checks cover the custom MineBot panel and selection consumption. The website's text settings now support and validate target block IDs.

Limitations: private integrated worlds only; loaded/cached ore knowledge and exploration, not an instant whole-world scan. Route digging/building may change blocks outside the requested target. Quarry selection is capped at 256 per side / 1,000,000 blocks. Unbreakable or unreachable blocks may prevent completion. Broader mod compatibility and every terrain/liquid arrangement are not verified.

## Utility update (2026-11-28)

| Feature | Status | Evidence / limits |
|---|---|---|
| InventoryCleaner | Runtime checks passed | Empty-list no-op, open-inventory pause, hotbar/named-item protection, real item drops and item-count preservation; explicit item IDs only |
| AutoTool settings | Runtime checks passed | Skips a faster nearly-broken pickaxe, selects the suitable hotbar tool, returns to previous slot, swaps an inventory tool through vanilla inventory interaction without item loss |
| AutoDisconnect | Runtime checks passed | Real Absorption effect prevents early exit; removing it at low health saves and returns to the custom title; disables itself before exit |
| Gametest editor diagnostics | Tested | All three gametest classes now included in ECJ nullability check; all 57 attached diagnostics resolved without disabling the check |

The `/vw disconnect` command now uses Minecraft's complete disconnect path, also used by AutoDisconnect, rather than entering the saving-screen method directly. The browser demo includes the new modules and settings (56 modules total). These additions retain the existing private-world gameplay scope.
