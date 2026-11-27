package dev.voidware.modules.player;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class InventorySlotsTest {
    @Test void mapsOnlyMainInventoryAndHotbarWithoutDuplicates() {
        var slots = new HashSet<Integer>();
        for (int i = 0; i < 36; i++) {
            int menu = InventorySlots.playerMenuSlot(i);
            assertTrue(menu >= 9 && menu <= 44);
            assertTrue(slots.add(menu));
        }
        assertEquals(36, InventorySlots.playerMenuSlot(0));
        assertEquals(44, InventorySlots.playerMenuSlot(8));
        assertEquals(9, InventorySlots.playerMenuSlot(9));
        assertEquals(35, InventorySlots.playerMenuSlot(35));
        assertThrows(IllegalArgumentException.class, () -> InventorySlots.playerMenuSlot(-1));
        assertThrows(IllegalArgumentException.class, () -> InventorySlots.playerMenuSlot(36));
    }
}
