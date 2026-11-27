# Architecture

VoidWare is a client-only Fabric mod for Minecraft 1.21.11 using Mojang mappings.
The mod does not add a remote protocol, authentication system, or update service.

`VoidWareClient` initializes a single module registry, profile manager and HUD.
Fabric tick and rendering callbacks are registered once. Per-module dispatch is
conditional on active state; repeated toggling never registers duplicate callbacks.
Mixins are narrow input/render/physics hooks and consult module state on each call.

The registry distinguishes requested **enabled** state from **active** state.
Missing worlds and unsupported online/LAN contexts deactivate modules and invoke
cleanup without discarding user intent. World identity changes force cleanup before
the next world's profile is applied. Hook failures are logged and disable the module.
State read by render/server threads is volatile.

`LocalWorld` queues authoritative world operations on the integrated server thread,
rechecking server and dimension identity and LAN publication before execution.
Modules preserve original temporary state for cleanup. Creative construction is
deliberately bounded; it places the held block's default state into air. It is not a
schematic importer or arbitrary command executor. Destructive operations require
held input, have per-tick bounds, and never load unbounded chunks.

Profiles use a versioned JSON schema, typed validated setting primitives, bounded
reads, nesting limits and safe profile names. Imports are validated before replacing
anything. Writes preserve backups and use same-directory atomic replacement when
the filesystem supports it. Symbolic-link paths are rejected. HUD layout has its own
versioned JSON file; `hud` and `worlds` are reserved profile names.

World overlays extract immutable camera-relative data before the draw callback.
Entity glow hooks do not set entity flags or alter saved entities. Xray changes
render shapes and face visibility, rebuilding chunk meshes on either transition.
Fullbright changes the lightmap ambient input without changing saved options.

HUD layout is separate from gameplay profiles and persists normalized screen
positions. The GUI uses Minecraft's widget input/narration infrastructure with
custom drawing. Native font glyphs are retained for localization and readability.
The custom home subclasses `TitleScreen` to preserve compatibility with Fabric and
other mods' title checks. Standard text buttons and out-of-world menu backgrounds
receive the same theme while retaining Minecraft's actions, input and narration.

JUnit tests exercise the pure-Java lifecycle, configuration, settings and HUD
boundaries. A successful build does not prove mixin application or gameplay behavior;
the runtime verification record is maintained separately in `FEATURES.md`.
