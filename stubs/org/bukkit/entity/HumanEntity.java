package org.bukkit.entity;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;

public interface HumanEntity extends Entity, InventoryHolder {
    InventoryView getOpenInventory();
    void closeInventory();
    void openInventory(org.bukkit.inventory.Inventory inv);
}
