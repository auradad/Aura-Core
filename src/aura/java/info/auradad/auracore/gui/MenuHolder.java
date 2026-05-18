package info.auradad.auracore.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class MenuHolder implements InventoryHolder {
    private final AuraMenu menu;

    public MenuHolder(AuraMenu menu) {
        this.menu = menu;
    }

    public AuraMenu menu() {
        return menu;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
