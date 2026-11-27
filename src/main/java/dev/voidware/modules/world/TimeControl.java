package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;

public final class TimeControl extends Module {
    private final IntegerSetting time = setting(new IntegerSetting("time", "Time of day", 6000, 0, 23999));
    public TimeControl() { super("time_control", "TimeControl", "Hold the local world's time of day. Normal time resumes on disable.", Category.WORLD, true); }
    @Override public void tick() {
        long target = time.get();
        LocalWorld.execute(Minecraft.getInstance(), player -> {
            if (active()) {
                long day = Math.floorDiv(player.level().getDayTime(), 24000L);
                player.level().setDayTime(day * 24000L + target);
            }
        });
    }
}
