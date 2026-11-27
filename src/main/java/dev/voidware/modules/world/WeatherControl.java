package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.ModeSetting;
import dev.voidware.world.LocalWorld;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

public final class WeatherControl extends Module {
    private static final String CLEAR = "Clear";
    private final ModeSetting weather = setting(new ModeSetting("weather", "Weather", CLEAR, java.util.Objects.requireNonNull(List.of(CLEAR, "Rain", "Thunder"))));
    private record Weather(ServerLevel level, int clearTime, int rainTime, int thunderTime, boolean rain, boolean thunder) { }
    private @Nullable Weather previous;
    private @Nullable MinecraftServer owner;
    public WeatherControl() { super("weather_control", "WeatherControl", "Control local weather; restore previous rain/thunder state on disable.", Category.WORLD, true); }
    @Override protected void onEnable() { owner = Minecraft.getInstance().getSingleplayerServer(); }
    @Override public void tick() {
        String mode = weather.get();
        LocalWorld.execute(Minecraft.getInstance(), player -> {
            if (!active()) return;
            var level = player.level();
            if (previous == null || previous.level() != level) {
                restore();
                var data = (net.minecraft.world.level.storage.ServerLevelData) level.getLevelData();
                previous = new Weather(level, data.getClearWeatherTime(), data.getRainTime(), data.getThunderTime(), data.isRaining(), data.isThundering());
            }
            level.setWeatherParameters(mode.equals(CLEAR) ? 40 : 0, 40, !mode.equals(CLEAR), mode.equals("Thunder"));
        });
    }
    private void restore() {
        var snapshot = previous;
        previous = null;
        if (snapshot == null) return;
        var data = (net.minecraft.world.level.storage.ServerLevelData) snapshot.level().getLevelData();
        data.setClearWeatherTime(snapshot.clearTime());
        data.setRainTime(snapshot.rainTime());
        data.setThunderTime(snapshot.thunderTime());
        data.setRaining(snapshot.rain());
        data.setThundering(snapshot.thunder());
    }
    @Override protected void onDisable() {
        if (owner != null) owner.execute(this::restore);
        owner = null;
    }
    public void restoreBeforeStop(net.minecraft.server.MinecraftServer server) {
        if (previous != null && previous.level().getServer() == server) restore();
    }
}
