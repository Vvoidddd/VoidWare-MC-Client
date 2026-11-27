package dev.voidware.core;
public record WorldContext(boolean inWorld, boolean offline) {
    public WorldContext {
        if (offline && !inWorld) throw new IllegalArgumentException("Offline context requires a world");
    }
    public String status() {
        return !inWorld ? "No world loaded" : offline ? "Offline single-player" : "Gameplay modules unavailable: multiplayer or LAN";
    }
}
