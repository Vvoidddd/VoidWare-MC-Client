package dev.voidware.hud;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HudLayoutTest {
    private static final String HUD_FILE = "hud.json";

    @Test void roundTripsAndPreservesBackup(@TempDir Path directory) throws IOException {
        Path file = Objects.requireNonNull(directory.resolve(HUD_FILE));
        HudLayout layout = new HudLayout();
        var widget = Objects.requireNonNull(layout.widgets().get("Coordinates"));
        widget.position(.75, .42); widget.scale = 1.5f; widget.opacity = 92;
        widget.visible = false; widget.alignment = HudLayout.Alignment.RIGHT; widget.color = 0xFF123456;
        layout.save(file);
        HudLayout loaded = new HudLayout(); loaded.load(file);
        assertEquals(34, loaded.widgets().size());
        assertTrue(loaded.widgets().values().stream().allMatch(w -> w.x >= 0 && w.x <= 1 && w.y >= 0 && w.y <= 1));
        assertFalse(Objects.requireNonNull(loaded.widgets().get("Inventory")).visible);
        assertFalse(Objects.requireNonNull(loaded.widgets().get("PotionEffects")).visible);
        var actual = Objects.requireNonNull(loaded.widgets().get("Coordinates"));
        assertEquals(.75, actual.x); assertEquals(.42, actual.y); assertEquals(1.5f, actual.scale);
        assertEquals(92, actual.opacity); assertFalse(actual.visible);
        assertEquals(HudLayout.Alignment.RIGHT, actual.alignment); assertEquals(0xFF123456, actual.color);
        String previous = Files.readString(file);
        actual.opacity = 93;
        loaded.save(file);
        assertEquals(previous, Files.readString(directory.resolve("hud.json.bak")));
        loaded.save(file);
        assertEquals(previous, Files.readString(directory.resolve("hud.json.bak")), "Unchanged autosave must not rotate the backup");
    }

    @Test void invalidLayoutIsTransactionalAndPreserved(@TempDir Path directory) throws IOException {
        Path file = Objects.requireNonNull(directory.resolve(HUD_FILE));
        HudLayout layout = new HudLayout(); layout.save(file);
        String bad = Files.readString(file).replace("\"scale\": 1.0", "\"scale\": -5");
        Files.writeString(file, bad);
        assertThrows(IOException.class, () -> layout.load(file));
        assertEquals(1, Objects.requireNonNull(layout.widgets().get("FPS")).scale);
        assertFalse(Files.exists(file));
        try (var files = Files.list(directory)) {
            Path preserved = files.filter(path -> path.toString().endsWith(".invalid")).findFirst().orElseThrow();
            assertEquals(bad, Files.readString(preserved));
        }
    }

    @Test void deepAndOversizedInputsCannotReachRecursiveParser(@TempDir Path directory) throws IOException {
        Path file = Objects.requireNonNull(directory.resolve(HUD_FILE));
        for (String bad : new String[] {"[".repeat(10000) + "]".repeat(10000), " ".repeat(65_537)}) {
            Files.writeString(file, bad);
            assertThrows(IOException.class, () -> new HudLayout().load(file));
            assertFalse(Files.exists(file));
        }
    }

    @Test void rejectsCoercedTypesAndFractionalVersion(@TempDir Path directory) throws IOException {
        Path file = Objects.requireNonNull(directory.resolve(HUD_FILE));
        HudLayout layout = new HudLayout(); layout.setEnabled(false); layout.save(file);
        String valid = Files.readString(file);
        for (String invalid : new String[] {valid.replace("\"version\": 1", "\"version\": 1.1"),
                valid.replace("\"enabled\": false", "\"enabled\": \"false\""),
                valid.replace("\"scale\": 1.0", "\"scale\": \"1.0\"")}) {
            Files.writeString(file, invalid);
            assertThrows(IOException.class, () -> layout.load(file));
        }
    }

    @Test void normalizedCoordinatesKeepWidgetsOnScreen() {
        var widget = Objects.requireNonNull(new HudLayout().widgets().get("FPS"));
        widget.position(2, -1);
        assertEquals(240, widget.screenX(320, 80)); assertEquals(0, widget.screenY(180, 24));
        assertEquals(0, widget.screenX(40, 80));
        assertThrows(IllegalArgumentException.class, () -> widget.position(Double.NaN, 0));
    }
}
