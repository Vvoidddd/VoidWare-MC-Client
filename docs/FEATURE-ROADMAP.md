# Feature expansion tracker

Requested 2026-11-27. Delivery is in successive tested updates; unchecked entries are not implemented or advertised as working. Existing gameplay retains its private integrated-world scope. “Present” identifies the current VoidWare implementation, not parity with every setting or exploit in another client.

## Update 1

- Independent menu density; category sidebar, two-column cards, wrapped descriptions, correct scaled hit targets.
- Five new modules: AutoTool, AutoWalk, ArmorAlert, RotationLock, Zoom.
- Thirteen local commands under `/vw` and `/voidware`.
- 21 optional HUD widgets added; 32 total including existing widgets and alternate labels. All new widgets default hidden.

## Next update groups

1. Inventory and survival automation: armor, replenishment, fishing, sorting, alerts; verify item conservation and interrupted actions.
2. Navigation and world tools: waypoints, pathfinding integration, building/mining workflows, movement; test restoration and world transitions.
3. Combat and network features: specify each behavior and supported environment before implementation; do not treat historical exploits as available on 1.21.11.
4. Chat, rendering, integrations, remaining commands and HUD: distinguish local displays from external services and server-provided data.

## Requested modules and interface features

| Feature | State |
|---|---|
| AirPlace | Planned |
| Anchor | Planned |
| Announcer | Planned |
| AntiAFK | Planned |
| AntiAim | Planned |
| AntiHunger | Planned |
| AntiLevitation | Planned |
| AntiPacket | Planned |
| AntiQuit | Planned |
| AntiSpam | Planned |
| ArmorAlert | Present — [source](../src/main/java/dev/voidware/modules/player/ArmorAlert.java) |
| Aura | Planned |
| AutoAccept | Planned |
| AutoArmor | Planned |
| AutoCrystal | Planned |
| AutoDisconnect | Planned |
| AutoEXP | Planned |
| AutoEat | Present — [source](../src/main/java/dev/voidware/modules/player/AutoEat.java) |
| AutoFish | Planned |
| AutoHole | Planned |
| AutoMine | Planned |
| AutoMount | Planned |
| AutoNametag | Planned |
| AutoReconnect | Planned |
| AutoReply | Planned |
| AutoRespawn | Present — [source](../src/main/java/dev/voidware/modules/player/AutoRespawn.java) |
| AutoShear | Planned |
| AutoSorter | Planned |
| AutoSurround | Planned |
| AutoTool | Present — [source](../src/main/java/dev/voidware/modules/player/AutoTool.java) |
| AutoTotem | Present — [source](../src/main/java/dev/voidware/modules/player/AutoTotem.java) |
| AutoTrader | Planned |
| AutoTrap | Planned |
| AutoTunnel | Planned |
| AutoWalk | Present — [source](../src/main/java/dev/voidware/modules/movement/AutoWalk.java) |
| AutoWeb | Planned |
| AutoWither | Planned |
| Avoid | Planned |
| Background | Planned |
| Baritone | Planned |
| BaseFinder | Planned |
| Blink | Planned |
| BlockOutline | Planned |
| BlockTweaks | Planned |
| BoatFly | Planned |
| Borders | Planned |
| BossStack | Planned |
| BowAimbot | Planned |
| BowSpam | Planned |
| BreadCrumbs | Planned |
| BreakESP | Planned |
| Capes | Planned |
| Chams | Planned |
| ChatAppend | Planned |
| ChatColors | Planned |
| ChorusControl | Planned |
| ClickGUI | Present — existing UI; further settings pending |
| ClientSideTime | Partial — TimeControl changes private-world time |
| Colors | Planned |
| Config | Present — existing UI; further settings pending |
| Criticals | Present — [source](../src/main/java/dev/voidware/modules/combat/Criticals.java) |
| Crosshair | Planned |
| CustomFont | Present — existing UI; further settings pending |
| Debug | Planned |
| ESP | Partial — EntityESP, PlayerESP, MobESP, StorageESP |
| ElytraFly | Planned |
| ElytraTweaks | Planned |
| Entities | Planned |
| EntityControl | Planned |
| EntitySpeed | Planned |
| Environment | Planned |
| ExtraChat | Planned |
| ExtraChest | Planned |
| ExtraCraft | Planned |
| ExtraScreenshot | Planned |
| ExtraSign | Planned |
| ExtraTab | Planned |
| ExtraTooltips | Planned |
| FancyChat | Planned |
| FastBreak | Present — [source](../src/main/java/dev/voidware/modules/world/FastBreak.java) |
| FastPlace | Present — [source](../src/main/java/dev/voidware/modules/player/FastPlace.java) |
| FastUse | Planned |
| Flight | Partial — existing Fly (private worlds) |
| ForcePlace | Planned |
| FreeLook | Planned |
| Freecam | Present — [source](../src/main/java/dev/voidware/modules/movement/Freecam.java) |
| FullBright | Present — [source](../src/main/java/dev/voidware/modules/render/Fullbright.java) |
| Gamemode | Planned |
| GhostHand | Planned |
| GreenText | Planned |
| Greeter | Planned |
| HUD | Present — existing UI; further settings pending |
| HitboxIgnore | Planned |
| Hitmarkers | Planned |
| HoleESP | Planned |
| HoleFiller | Planned |
| HotbarReplenish | Planned |
| IceSpeed | Planned |
| Ignite | Planned |
| InventoryCleaner | Planned |
| InventoryMove | Present — [source](../src/main/java/dev/voidware/modules/player/InventoryMove.java) |
| Jesus | Present — [source](../src/main/java/dev/voidware/modules/movement/Jesus.java) |
| LagDetector | Planned |
| LagReducer | Planned |
| Language | Planned |
| LiquidInteract | Planned |
| LogoutSpots | Planned |
| MainMenu | Present — existing UI; further settings pending |
| MiddleClick | Planned |
| MobOwner | Planned |
| MultiTask | Planned |
| Nametags | Planned |
| NewChunks | Planned |
| NoFall | Present — [source](../src/main/java/dev/voidware/modules/movement/NoFall.java) |
| NoForceRotate | Planned |
| NoGlitchBlocks | Planned |
| NoJumpDelay | Planned |
| NoMineAnimation | Planned |
| NoRender | Planned |
| NoSlow | Planned |
| Notifier | Planned |
| Nuker | Present — [source](../src/main/java/dev/voidware/modules/world/Nuker.java) |
| PacketLogger | Planned |
| Parkour | Planned |
| Phase | Planned |
| PingSpoof | Planned |
| PortalGodMode | Planned |
| PortalGui | Planned |
| PvpInfo | Planned |
| Quiver | Planned |
| RainbowEnchant | Planned |
| RangeCircle | Planned |
| Reach | Planned |
| RichPresence | Planned |
| RotationLock | Present — [source](../src/main/java/dev/voidware/modules/movement/RotationLock.java) |
| Rotations | Planned |
| RusherCrypt | Planned |
| Safewalk | Present — [source](../src/main/java/dev/voidware/modules/movement/SafeWalk.java) |
| Scaffold | Present — [source](../src/main/java/dev/voidware/modules/world/Scaffold.java) |
| Search | Planned |
| SelfBlock | Planned |
| SkinBlink | Planned |
| SourceRemover | Planned |
| Spammer | Planned |
| Speed | Present — [source](../src/main/java/dev/voidware/modules/movement/Speed.java) |
| Sprint | Present — [source](../src/main/java/dev/voidware/modules/movement/Sprint.java) |
| Step | Present — [source](../src/main/java/dev/voidware/modules/movement/Step.java) |
| Swing | Planned |
| Theme | Present — existing UI; further settings pending |
| TickShift | Planned |
| Timer | Planned |
| Timestamps | Planned |
| Tracers | Present — [source](../src/main/java/dev/voidware/modules/render/Tracers.java) |
| Trajectories | Planned |
| Translate | Planned |
| TridentTweaks | Planned |
| TriggerBot | Planned |
| Velocity | Planned |
| ViewClip | Planned |
| ViewModel | Planned |
| WaterSpeed | Planned |
| Waypoints | Planned |
| Windows | Planned |
| XCarry | Planned |
| Xray | Present — [source](../src/main/java/dev/voidware/modules/render/Xray.java) |
| Zoom | Present — [source](../src/main/java/dev/voidware/modules/render/Zoom.java) |

## Requested commands

| Command | State |
|---|---|
| baritone | Planned |
| bind | Present — `/vw bind` |
| breed | Planned |
| clear | Present — `/vw clear` |
| connect | Planned |
| coords | Present — `/vw coords` |
| credits | Present — `/vw credits` |
| deathcoords | Planned |
| disconnect | Planned |
| drawn | Planned |
| enemy | Planned |
| fakeplayer | Planned |
| findstronghold | Planned |
| friend | Planned |
| hclip | Planned |
| help | Present — `/vw help` |
| macro | Planned |
| modules | Present — `/vw modules` |
| namemc | Planned |
| notify | Planned |
| openfolder | Present — `/vw openfolder` |
| panic | Present — `/vw panic` |
| peek | Planned |
| pitch | Present — `/vw pitch` |
| plugin | Planned |
| prefix | Planned |
| reload | Present — `/vw reload` |
| reset | Present — `/vw reset` |
| send | Planned |
| shutdown | Planned |
| test | Planned |
| toggle | Present — `/vw toggle` |
| travel | Planned |
| vclip | Planned |
| yaw | Present — `/vw yaw` |

## Requested HUD elements

| Widget | State |
|---|---|
| Name | Present |
| Profile | Present |
| Keystrokes | Present |
| Biome | Present |
| PlayerCount | Present |
| ServerBrand | Planned — needs a defined data source/rendering behavior |
| Weather | Present |
| DubCounter | Planned — needs a defined data source/rendering behavior |
| BindList | Present |
| Armor | Present |
| IP | Present |
| Memory | Present |
| MacroList | Planned — needs a defined data source/rendering behavior |
| Hunger | Present |
| FeatureList | Present |
| Logo | Present |
| CrystalCounter | Present |
| Queue | Planned — needs a defined data source/rendering behavior |
| Watermark | Present |
| FPS | Present |
| TPS | Planned — needs a defined data source/rendering behavior |
| Ping | Present |
| Time | Present |
| Position | Present |
| Direction | Present |
| Durability | Present |
| Inventory | Present |
| OnlineTime | Present |
| PlayerView | Planned — needs a defined data source/rendering behavior |
| EntityList | Present |
| PotionEffects | Present |
| Speed | Present |

## Wurst reference inventory

Separate reference entries can overlap the above. Removed historical features are excluded. Current names still need version and behavior validation; listing them is not an implementation claim.

### Hack

[Source](https://wurst.wiki/hack) — checked 2026-11-27.

| Reference feature | State |
|---|---|
| AimAssist | Planned / compatibility review |
| AirPlace | Planned / compatibility review |
| AnchorAura | Planned / compatibility review |
| AntiAFK | Planned / compatibility review |
| AntiBlind | Planned / compatibility review |
| AntiCactus | Planned / compatibility review |
| AntiEntityPush | Planned / compatibility review |
| AntiHunger | Planned / compatibility review |
| AntiFire | Planned / compatibility review |
| Wurst 6 | Planned / compatibility review |
| AntiKnockback | Planned / compatibility review |
| AntiPotion | Planned / compatibility review |
| AntiSpam | Planned / compatibility review |
| AntiWaterPush | Planned / compatibility review |
| AntiWobble | Planned / compatibility review |
| ArrowDMG | Planned / compatibility review |
| AutoArmor | Planned / compatibility review |
| AutoBuild | Existing counterpart; parity review pending |
| AutoComplete | Planned / compatibility review |
| AutoDrop | Planned / compatibility review |
| AutoEat | Existing counterpart; parity review pending |
| AutoFarm | Planned / compatibility review |
| AutoFish | Planned / compatibility review |
| AutoLeave | Planned / compatibility review |
| AutoLibrarian | Planned / compatibility review |
| AutoMine | Planned / compatibility review |
| AutoPotion | Planned / compatibility review |
| AutoReconnect | Planned / compatibility review |
| AutoRespawn | Existing counterpart; parity review pending |
| AutoSign | Planned / compatibility review |
| AutoSoup | Planned / compatibility review |
| AutoSprint | Planned / compatibility review |
| AutoSteal | Planned / compatibility review |
| AutoSwim | Planned / compatibility review |
| AutoSwitch | Planned / compatibility review |
| AutoSword | Planned / compatibility review |
| AutoTool | Existing counterpart; parity review pending |
| AutoTotem | Existing counterpart; parity review pending |
| AutoWalk | Existing counterpart; parity review pending |
| BarrierESP | Planned / compatibility review |
| BaseFinder | Planned / compatibility review |
| Blink | Planned / compatibility review |
| BlockHit | Planned / compatibility review |
| BoatFly | Planned / compatibility review |
| BonemealAura | Planned / compatibility review |
| BowAimbot | Planned / compatibility review |
| BuildRandom | Planned / compatibility review |
| BunnyHop | Planned / compatibility review |
| CameraDistance | Planned / compatibility review |
| CameraNoClip | Planned / compatibility review |
| CaveFinder | Planned / compatibility review |
| ChatTranslator | Planned / compatibility review |
| ChestESP | Planned / compatibility review |
| ClickAura | Planned / compatibility review |
| ClickGUI | Planned / compatibility review |
| CMD-Block | Planned / compatibility review |
| CrashChest | Planned / compatibility review |
| CrashTag | Planned / compatibility review |
| CreativeFlight | Planned / compatibility review |
| Criticals | Existing counterpart; parity review pending |
| CrystalAura | Planned / compatibility review |
| Derp | Planned / compatibility review |
| Dolphin | Planned / compatibility review |
| Excavator | Planned / compatibility review |
| ExtraElytra | Planned / compatibility review |
| FancyChat | Planned / compatibility review |
| FastBow | Planned / compatibility review |
| FastBreak | Existing counterpart; parity review pending |
| FastEat | Planned / compatibility review |
| FastLadder | Planned / compatibility review |
| FastPlace | Existing counterpart; parity review pending |
| FeedAura | Planned / compatibility review |
| FightBot | Planned / compatibility review |
| Fish | Planned / compatibility review |
| Flight | Planned / compatibility review |
| Follow | Planned / compatibility review |
| ForceOP | Planned / compatibility review |
| ForcePush | Planned / compatibility review |
| Freecam | Existing counterpart; parity review pending |
| Fullbright | Existing counterpart; parity review pending |
| Glide | Planned / compatibility review |
| HandNoClip | Planned / compatibility review |
| Headless | Planned / compatibility review |
| HeadRoll | Planned / compatibility review |
| HealthTags | Planned / compatibility review |
| HighJump | Planned / compatibility review |
| /home | Planned / compatibility review |
| InfiniChat | Planned / compatibility review |
| InstantBunker | Planned / compatibility review |
| InvWalk | Planned / compatibility review |
| ItemESP | Planned / compatibility review |
| ItemGenerator | Planned / compatibility review |
| Jesus | Existing counterpart; parity review pending |
| Jetpack | Planned / compatibility review |
| Kaboom | Planned / compatibility review |
| Killaura | Planned / compatibility review |
| KillauraLegit | Planned / compatibility review |
| KillPotion | Planned / compatibility review |
| Liquids | Planned / compatibility review |
| LogSpammer | Planned / compatibility review |
| LSD | Planned / compatibility review |
| MaceDMG | Planned / compatibility review |
| MassTPA | Planned / compatibility review |
| MileyCyrus | Planned / compatibility review |
| MobESP | Existing counterpart; parity review pending |
| MobSpawnESP | Planned / compatibility review |
| MountBypass | Planned / compatibility review |
| MultiAura | Planned / compatibility review |
| NameProtect | Planned / compatibility review |
| NameTags | Planned / compatibility review |
| Navigator | Planned / compatibility review |
| NewChunks | Planned / compatibility review |
| NoBackground | Planned / compatibility review |
| NoClip | Planned / compatibility review |
| NocomCrash | Planned / compatibility review |
| NoFall | Existing counterpart; parity review pending |
| NoFireOverlay | Planned / compatibility review |
| NoFog | Planned / compatibility review |
| NoHurtcam | Planned / compatibility review |
| NoLevitation | Planned / compatibility review |
| NoOverlay | Planned / compatibility review |
| NoPumpkin | Planned / compatibility review |
| NoShieldOverlay | Planned / compatibility review |
| NoSlowdown | Planned / compatibility review |
| NoWeather | Planned / compatibility review |
| NoWeb | Planned / compatibility review |
| Nuker | Existing counterpart; parity review pending |
| NukerLegit | Planned / compatibility review |
| OpenWaterESP | Planned / compatibility review |
| OP-Sign | Planned / compatibility review |
| Overlay | Planned / compatibility review |
| Panic | Planned / compatibility review |
| Parkour | Planned / compatibility review |
| Phase | Planned / compatibility review |
| PlayerESP | Existing counterpart; parity review pending |
| PlayerFinder | Planned / compatibility review |
| PortalESP | Planned / compatibility review |
| PortalGUI | Planned / compatibility review |
| PotionSaver | Planned / compatibility review |
| ProphuntESP | Planned / compatibility review |
| Protect | Planned / compatibility review |
| Radar | Planned / compatibility review |
| RainbowUI | Planned / compatibility review |
| Reach | Planned / compatibility review |
| Regen | Planned / compatibility review |
| RemoteView | Planned / compatibility review |
| Restock | Planned / compatibility review |
| SafeWalk | Existing counterpart; parity review pending |
| ScaffoldWalk | Planned / compatibility review |
| Search | Planned / compatibility review |
| SkinDerp | Planned / compatibility review |
| Sneak | Planned / compatibility review |
| SnowShoe | Planned / compatibility review |
| Spammer | Planned / compatibility review |
| SpeedHack | Planned / compatibility review |
| SpeedNuker | Planned / compatibility review |
| Spider | Planned / compatibility review |
| Step | Existing counterpart; parity review pending |
| TemplateTool | Planned / compatibility review |
| Throw | Planned / compatibility review |
| Tillaura | Planned / compatibility review |
| Timer | Planned / compatibility review |
| Tired | Planned / compatibility review |
| TooManyHax | Planned / compatibility review |
| TP-Aura | Planned / compatibility review |
| Trajectories | Planned / compatibility review |
| TreeBot | Planned / compatibility review |
| TriggerBot | Planned / compatibility review |
| TrollPotion | Planned / compatibility review |
| TrueSight | Planned / compatibility review |
| Tunneller | Planned / compatibility review |
| VeinMiner | Existing counterpart; parity review pending |
| X-Ray | Existing counterpart; parity review pending |
| YesCheat+ | Planned / compatibility review |

### Command

[Source](https://wurst.wiki/command) — checked 2026-11-27.

| Reference feature | State |
|---|---|
| .addalt | Planned / compatibility review |
| .annoy | Planned / compatibility review |
| .author | Planned / compatibility review |
| .bind | Planned / compatibility review |
| .binds | Planned / compatibility review |
| .blink | Planned / compatibility review |
| .blocklist | Planned / compatibility review |
| Wurst 7 | Planned / compatibility review |
| .clear | Planned / compatibility review |
| .copyitem | Planned / compatibility review |
| .damage | Planned / compatibility review |
| .dig | Planned / compatibility review |
| .drop | Planned / compatibility review |
| .dupe | Planned / compatibility review |
| .enabledhax | Planned / compatibility review |
| .enchant | Planned / compatibility review |
| .excavate | Planned / compatibility review |
| .features | Planned / compatibility review |
| .follow | Planned / compatibility review |
| .friends | Planned / compatibility review |
| .getpos | Planned / compatibility review |
| .ghosthand | Planned / compatibility review |
| .give | Planned / compatibility review |
| .gm | Planned / compatibility review |
| .goto | Planned / compatibility review |
| .help | Planned / compatibility review |
| .invsee | Planned / compatibility review |
| .ip | Planned / compatibility review |
| .itemlist | Planned / compatibility review |
| .jump | Planned / compatibility review |
| .leave | Planned / compatibility review |
| .modify | Planned / compatibility review |
| .nothing | Planned / compatibility review |
| Wurst 6 | Planned / compatibility review |
| .nuker | Existing counterpart; parity review pending |
| .path | Planned / compatibility review |
| .potion | Planned / compatibility review |
| .protect | Planned / compatibility review |
| .rename | Planned / compatibility review |
| .repair | Planned / compatibility review |
| .rv | Planned / compatibility review |
| .say | Planned / compatibility review |
| .search | Planned / compatibility review |
| .setblock | Planned / compatibility review |
| .setcheckbox | Planned / compatibility review |
| .setcolor | Planned / compatibility review |
| .setmode | Planned / compatibility review |
| .setslider | Planned / compatibility review |
| .settings | Planned / compatibility review |
| .spammer | Planned / compatibility review |
| .sv | Planned / compatibility review |
| .t | Planned / compatibility review |
| .taco | Planned / compatibility review |
| .throw | Planned / compatibility review |
| .toomanyhax | Planned / compatibility review |
| .tp | Planned / compatibility review |
| .unbind | Planned / compatibility review |
| .vclip | Planned / compatibility review |
| .viewnbt | Planned / compatibility review |
| .wms | Planned / compatibility review |
| .xray | Existing counterpart; parity review pending |

### Other Feature

[Source](https://wurst.wiki/other_feature) — checked 2026-11-27.

| Reference feature | State |
|---|---|
| AltManager | Planned / compatibility review |
| Banned Server Bypass | Planned / compatibility review |
| BookHack | Planned / compatibility review |
| Changelog | Planned / compatibility review |
| Disable Wurst | Planned / compatibility review |
| HackList | Planned / compatibility review |
| Keybind Manager | Planned / compatibility review |
| Last Server | Planned / compatibility review |
| Middle Click Friends | Planned / compatibility review |
| NoChatReports | Planned / compatibility review |
| Wurst 7 | Planned / compatibility review |
| NoTelemetry | Planned / compatibility review |
| Reconnect | Planned / compatibility review |
| ServerFinder | Planned / compatibility review |
| CleanUp | Planned / compatibility review |
| TabGUI | Planned / compatibility review |
| Target | Planned / compatibility review |
| VanillaSpoof | Planned / compatibility review |
| WikiDataExport | Planned / compatibility review |
| Wurst-Bot | Planned / compatibility review |
| Wurst Capes | Planned / compatibility review |
| Wurst Logo | Planned / compatibility review |
| YesCheat+ | Planned / compatibility review |
| Zoom | Existing counterpart; parity review pending |

## Design references

- [Wurst categories](https://wurst.wiki/categories): searchable categories and discoverable features.
- [Terminus comparison](https://www.terminusclient.com/en/compare/is-a-paid-minecraft-client-worth-it): coherent defaults, setup and interface polish; no claims of undetectability.
- Original VoidWare branding and implementation; reference lists are not a source-code import.
