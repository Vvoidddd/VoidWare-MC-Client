package dev.voidware.modules.player;

/** Vanilla player-menu mapping; deliberately not valid for other container menus. */
public final class InventorySlots {
    private InventorySlots() { }
    public static int playerMenuSlot(int inventorySlot) {
        if (inventorySlot < 0 || inventorySlot >= 36) throw new IllegalArgumentException("Inventory slot must be 0..35");
        return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
    }
}
