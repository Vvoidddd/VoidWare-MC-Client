// Mirrors the module definitions in src/main/java/dev/voidware/modules.
export const modules = [
{"id":"inventory_cleaner","name":"InventoryCleaner","description":"Drop explicitly listed items, one stack at a time. Empty list does nothing; valuables are protected by default.","category":"Player","settings":[{"id":"items","name":"Drop item IDs (comma separated)","type":"String","value":"","maxLength":512},{"id":"hotbar","name":"Include hotbar","type":"Boolean","value":false},{"id":"protect","name":"Keep named, enchanted and damageable items","type":"Boolean","value":true}]},
{"id":"auto_disconnect","name":"AutoDisconnect","description":"Save and leave a local world at low health. Includes absorption; disables itself before leaving.","category":"Player","settings":[{"id":"health","name":"Health threshold (2 = one heart)","type":"Integer","value":6,"min":1,"max":19}]},
  {"id":"mine_bot","name":"MineBot","description":"Find ores, walk, dig and build to reach them, or clear a two-corner quarry with automatic tools.","category":"World","settings":[{"id":"targets","name":"Blocks to mine","type":"String","value":"coal_ore,deepslate_coal_ore","maxLength":256},{"id":"place","name":"Place blocks for access","type":"Boolean","value":true}]},
  {
    "id": "attack_cooldown",
    "name": "Attack Cooldown",
    "description": "Suppress weak entity attacks until the attack cooldown is full.",
    "category": "Combat",
    "settings": []
  },
  {
    "id": "auto_clicker",
    "name": "AutoClicker",
    "description": "Repeat attacks on the pointed entity while Attack is held.",
    "category": "Combat",
    "settings": [
      {
        "id": "cps",
        "name": "Clicks per second",
        "type": "Integer",
        "value": 8.0,
        "min": 1.0,
        "max": 20.0
      },
      {
        "id": "cooldown",
        "name": "Wait for attack cooldown",
        "type": "Boolean",
        "value": true
      }
    ]
  },
  {
    "id": "criticals",
    "name": "Criticals",
    "description": "Jump while holding Attack on an entity and wait for the falling critical window.",
    "category": "Combat",
    "settings": []
  },
  {
    "id": "target_assist",
    "name": "Target Assist",
    "description": "Gently aim at a visible local mob while Attack is held; never selects players.",
    "category": "Combat",
    "settings": [
      {
        "id": "range",
        "name": "Range",
        "type": "Number",
        "value": 3.0,
        "min": 1.0,
        "max": 6.0
      },
      {
        "id": "fov",
        "name": "Field of view",
        "type": "Number",
        "value": 70.0,
        "min": 10.0,
        "max": 180.0
      },
      {
        "id": "turn",
        "name": "Degrees per tick",
        "type": "Number",
        "value": 6.0,
        "min": 1.0,
        "max": 30.0
      },
      {
        "id": "order",
        "name": "Selection",
        "type": "Mode",
        "value": "Nearest",
        "choices": [
          "Nearest",
          "Lowest health"
        ]
      },
      {
        "id": "hostile",
        "name": "Hostile mobs only",
        "type": "Boolean",
        "value": true
      }
    ]
  },
  {
    "id": "fly",
    "name": "Fly",
    "description": "Grant local flight; double-tap Jump to fly. Restores abilities on disable.",
    "category": "Movement",
    "settings": [
      {
        "id": "speed",
        "name": "Flight speed",
        "type": "Number",
        "value": 0.05,
        "min": 0.01,
        "max": 0.3
      }
    ]
  },
  {
    "id": "freecam",
    "name": "Freecam",
    "description": "Move a detached local camera with movement keys. Your body remains vulnerable; interactions are disabled.",
    "category": "Movement",
    "settings": [
      {
        "id": "speed",
        "name": "Blocks per tick",
        "type": "Number",
        "value": 0.5,
        "min": 0.1,
        "max": 3.0
      }
    ]
  },
  {
    "id": "jesus",
    "name": "Jesus",
    "description": "Stay at the water surface. Hold Sneak to submerge; does not protect from lava.",
    "category": "Movement",
    "settings": []
  },
  {
    "id": "no_fall",
    "name": "NoFall",
    "description": "Prevent fall damage for your player on the integrated server.",
    "category": "Movement",
    "settings": []
  },
  {
    "id": "safe_walk",
    "name": "SafeWalk",
    "description": "Prevent walking off block edges while grounded.",
    "category": "Movement",
    "settings": []
  },
  {
    "id": "speed",
    "name": "Speed",
    "description": "Increase local movement speed using a reversible attribute modifier.",
    "category": "Movement",
    "settings": [
      {
        "id": "multiplier",
        "name": "Multiplier",
        "type": "Number",
        "value": 1.5,
        "min": 1.0,
        "max": 5.0
      }
    ]
  },
  {
    "id": "sprint",
    "name": "Sprint",
    "description": "Sprint while moving forward when hunger and terrain permit.",
    "category": "Movement",
    "settings": []
  },
  {
    "id": "step",
    "name": "Step",
    "description": "Step over taller obstacles in your local world.",
    "category": "Movement",
    "settings": [
      {
        "id": "height",
        "name": "Additional step height",
        "type": "Number",
        "value": 0.6,
        "min": 0.0,
        "max": 2.4
      }
    ]
  },
  {
    "id": "auto_eat",
    "name": "AutoEat",
    "description": "Eat safe food from the hotbar when hungry, then restore the selected slot.",
    "category": "Player",
    "settings": [
      {
        "id": "hunger",
        "name": "Eat below food level",
        "type": "Integer",
        "value": 16.0,
        "min": 1.0,
        "max": 20.0
      }
    ]
  },
  {
    "id": "auto_respawn",
    "name": "AutoRespawn",
    "description": "Respawn after death in non-hardcore local worlds.",
    "category": "Player",
    "settings": [
      {
        "id": "delay",
        "name": "Delay in ticks",
        "type": "Integer",
        "value": 20.0,
        "min": 1.0,
        "max": 200.0
      }
    ]
  },
  {
    "id": "auto_totem",
    "name": "AutoTotem",
    "description": "Move an available totem to the offhand, safely swapping its previous item.",
    "category": "Player",
    "settings": []
  },
  {
    "id": "fast_place",
    "name": "FastPlace",
    "description": "Remove the local block-placement delay while Use is held.",
    "category": "Player",
    "settings": []
  },
  {
    "id": "inventory_move",
    "name": "InventoryMove",
    "description": "Move in container screens, except creative search and focused text fields.",
    "category": "Player",
    "settings": []
  },
  {
    "id": "auto_build",
    "name": "AutoBuild",
    "description": "Creative platform builder: hold use with a block; fills air, one block per tick.",
    "category": "World",
    "settings": [
      {
        "id": "radius",
        "name": "Platform radius",
        "type": "Integer",
        "value": 2.0,
        "min": 1.0,
        "max": 8.0
      }
    ]
  },
  {
    "id": "fast_break",
    "name": "FastBreak",
    "description": "Increase local mining speed using a reversible attribute modifier.",
    "category": "World",
    "settings": [
      {
        "id": "multiplier",
        "name": "Mining multiplier",
        "type": "Number",
        "value": 3.0,
        "min": 1.0,
        "max": 20.0
      }
    ]
  },
  {
    "id": "nuker",
    "name": "Nuker",
    "description": "Hold attack in Creative to clear blocks around the crosshair. Destructive.",
    "category": "World",
    "settings": [
      {
        "id": "radius",
        "name": "Radius",
        "type": "Integer",
        "value": 1.0,
        "min": 1.0,
        "max": 3.0
      }
    ]
  },
  {
    "id": "scaffold",
    "name": "Scaffold",
    "description": "Creative only: place your held block below your feet while holding use.",
    "category": "World",
    "settings": []
  },
  {
    "id": "time_control",
    "name": "TimeControl",
    "description": "Hold the local world's time of day. Normal time resumes on disable.",
    "category": "World",
    "settings": [
      {
        "id": "time",
        "name": "Time of day",
        "type": "Integer",
        "value": 6000.0,
        "min": 0.0,
        "max": 23999.0
      }
    ]
  },
  {
    "id": "vein_miner",
    "name": "VeinMiner",
    "description": "Press attack to mine connected ore or logs with your held tool (up to 64 blocks).",
    "category": "World",
    "settings": [
      {
        "id": "limit",
        "name": "Maximum vein",
        "type": "Integer",
        "value": 16.0,
        "min": 1.0,
        "max": 64.0
      }
    ]
  },
  {
    "id": "weather_control",
    "name": "WeatherControl",
    "description": "Control local weather; restore previous rain/thunder state on disable.",
    "category": "World",
    "settings": [
      {
        "id": "weather",
        "name": "Weather",
        "type": "Mode",
        "value": "Clear",
        "choices": [
          "Clear",
          "Rain",
          "Thunder"
        ]
      }
    ]
  },
  {
    "id": "entity_esp",
    "name": "EntityESP",
    "description": "Outline living entities in local worlds.",
    "category": "Render",
    "settings": [
      {
        "id": "range",
        "name": "Range",
        "type": "Number",
        "value": 64.0,
        "min": 8.0,
        "max": 128.0
      }
    ]
  },
  {
    "id": "fullbright",
    "name": "Fullbright",
    "description": "Illuminate local scenes without changing potion effects or saved brightness.",
    "category": "Render",
    "settings": []
  },
  {
    "id": "mob_esp",
    "name": "MobESP",
    "description": "Outline local mobs without modifying their saved state.",
    "category": "Render",
    "settings": []
  },
  {
    "id": "player_esp",
    "name": "PlayerESP",
    "description": "Outline other player entities in local worlds.",
    "category": "Render",
    "settings": []
  },
  {
    "id": "storage_esp",
    "name": "StorageESP",
    "description": "Depth-tested container outlines in loaded chunks within 32 blocks.",
    "category": "Render",
    "settings": [
      {
        "id": "color",
        "name": "Outline color",
        "type": "Color",
        "value": "#E4B66A"
      }
    ]
  },
  {
    "id": "tracers",
    "name": "Tracers",
    "description": "Draw depth-tested lines from your view to nearby living entities.",
    "category": "Render",
    "settings": [
      {
        "id": "color",
        "name": "Line color",
        "type": "Color",
        "value": "#BD9CFF"
      },
      {
        "id": "range",
        "name": "Range",
        "type": "Integer",
        "value": 48.0,
        "min": 8.0,
        "max": 128.0
      }
    ]
  },
  {
    "id": "xray",
    "name": "Xray",
    "description": "Local ore view. Rebuilds chunk meshes when enabled or disabled.",
    "category": "Render",
    "settings": []
  }
,
{
  "id": "auto_tool",
  "name": "AutoTool",
  "description": "Select a suitable mining tool, protect durability and optionally use inventory tools or restore your previous slot.",
  "category": "Player",
  "settings": [{"id":"inventory","name":"Use main inventory tools","type":"Boolean","value":false},{"id":"return","name":"Return to previous hotbar slot","type":"Boolean","value":true},{"id":"min_durability","name":"Minimum remaining durability","type":"Integer","value":10,"min":1,"max":500}]
},
{
  "id": "auto_walk",
  "name": "AutoWalk",
  "description": "Hold forward automatically; pause while a screen is open.",
  "category": "Movement",
  "settings": []
},
{
  "id": "armor_alert",
  "name": "ArmorAlert",
  "description": "Warn when equipped armor is nearly broken, at most once every 15 seconds.",
  "category": "Player",
  "settings": [
    {
      "id": "threshold",
      "name": "Durability warning %",
      "type": "Integer",
      "value": 15,
      "min": 1,
      "max": 90
    }
  ]
},
{
  "id": "rotation_lock",
  "name": "RotationLock",
  "description": "Keep the view at the direction captured when enabled.",
  "category": "Movement",
  "settings": []
},
{
  "id": "zoom",
  "name": "Zoom",
  "description": "Magnify the view without changing your saved field of view.",
  "category": "Render",
  "settings": [
    {
      "id": "magnification",
      "name": "Magnification",
      "type": "Number",
      "value": 3,
      "min": 1,
      "max": 10
    }
  ]
}
,
{
  "id": "bow_spam",
  "name": "BowSpam",
  "description": "Repeatedly draw and release a held bow; arrows and durability are consumed normally.",
  "category": "Combat",
  "settings": [
    {
      "id": "draw",
      "name": "Bow draw ticks",
      "type": "Integer",
      "value": 5,
      "min": 3,
      "max": 20
    }
  ]
},
{
  "id": "trigger_bot",
  "name": "TriggerBot",
  "description": "Attack a visible mob under the crosshair when the attack cooldown is full.",
  "category": "Combat",
  "settings": []
},
{
  "id": "anti_afk",
  "name": "AntiAFK",
  "description": "Jump periodically while idle on solid ground; never walk toward hazards.",
  "category": "Movement",
  "settings": [
    {
      "id": "interval",
      "name": "Idle seconds before jump",
      "type": "Integer",
      "value": 30,
      "min": 5,
      "max": 300
    }
  ]
},
{
  "id": "no_jump_delay",
  "name": "NoJumpDelay",
  "description": "Remove the normal jump cooldown while active in a private world.",
  "category": "Movement",
  "settings": []
},
{
  "id": "parkour",
  "name": "Parkour",
  "description": "Jump when moving forward toward an unsupported edge; sneaking suppresses jumps.",
  "category": "Movement",
  "settings": []
},
{
  "id": "anti_hunger",
  "name": "AntiHunger",
  "description": "Clear exhaustion in private worlds; does not refill hunger or alter health.",
  "category": "Player",
  "settings": []
},
{
  "id": "anti_levitation",
  "name": "AntiLevitation",
  "description": "Remove levitation in private worlds without clearing other potion effects.",
  "category": "Player",
  "settings": []
},
{
  "id": "auto_armor",
  "name": "AutoArmor",
  "description": "Equip stronger armor by protection and durability; preserve binding curses and equipped elytra.",
  "category": "Player",
  "settings": []
},
{
  "id": "auto_exp",
  "name": "AutoEXP",
  "description": "Throw the experience bottles held in your main hand at a controlled rate.",
  "category": "Player",
  "settings": [
    {
      "id": "interval",
      "name": "Ticks between bottles",
      "type": "Integer",
      "value": 4,
      "min": 2,
      "max": 40
    }
  ]
},
{
  "id": "auto_fish",
  "name": "AutoFish",
  "description": "Cast the held fishing rod and reel in your own bobber when a bite is detected.",
  "category": "Player",
  "settings": []
},
{
  "id": "auto_mount",
  "name": "AutoMount",
  "description": "Mount a nearby empty boat, rideable minecart or tamed saddled horse while empty-handed.",
  "category": "Player",
  "settings": []
},
{
  "id": "auto_shear",
  "name": "AutoShear",
  "description": "Use held shears on nearby visible adult sheep; respects normal durability and drops.",
  "category": "Player",
  "settings": []
},
{
  "id": "auto_sorter",
  "name": "AutoSorter",
  "description": "Sort the main inventory by item ID; keep hotbar, armor and item components unchanged.",
  "category": "Player",
  "settings": []
},
{
  "id": "hotbar_replenish",
  "name": "HotbarReplenish",
  "description": "Top up half-empty hotbar stacks from matching inventory items without moving other stacks.",
  "category": "Player",
  "settings": []
},
{
  "id": "extra_tooltips",
  "name": "ExtraTooltips",
  "description": "Show registry IDs, stack limits and exact durability in item tooltips.",
  "category": "Render",
  "settings": []
},
{
  "id": "lag_detector",
  "name": "LagDetector",
  "description": "Warn when server time updates stop for five seconds; clear the alert when updates resume.",
  "category": "Misc",
  "settings": []
},
{
  "id": "auto_mine",
  "name": "AutoMine",
  "description": "Hold Attack while pointing at a block; pause for screens and freecam.",
  "category": "World",
  "settings": []
}
];
