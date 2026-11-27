package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;

public final class AttackCooldown extends Module {
    private static volatile boolean running;
    public AttackCooldown() { super("attack_cooldown", "Attack Cooldown", "Suppress weak entity attacks until the attack cooldown is full.", Category.COMBAT, true); }
    public static boolean running() { return running; }
    @Override protected void onEnable() { running = true; }
    @Override protected void onDisable() { running = false; }
}
