package dev.voidware.modules;

import dev.voidware.core.ModuleManager;
import dev.voidware.modules.combat.*;
import dev.voidware.modules.movement.*;
import dev.voidware.modules.player.*;

public final class GameplayModules {
    private GameplayModules() { }
    public static void register(ModuleManager manager) {
        manager.register(new AutoClicker());
        manager.register(new Criticals());
        manager.register(new TargetAssist());
        manager.register(new AttackCooldown());
        manager.register(new Sprint());
        manager.register(new Speed());
        var fly = new Fly();
        manager.register(fly);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(fly::restoreBeforeStop);
        manager.register(new Step());
        manager.register(new NoFall());
        manager.register(new Jesus());
        manager.register(new SafeWalk());
        manager.register(new Freecam());
        manager.register(new AutoEat());
        manager.register(new AutoTotem());
        manager.register(new InventoryMove());
        manager.register(new AutoRespawn());
        manager.register(new FastPlace());
        manager.register(new AutoTool());
        manager.register(new AutoWalk());
        manager.register(new ArmorAlert());
        manager.register(new RotationLock());
        manager.register(new dev.voidware.modules.render.Zoom());
    }
}
