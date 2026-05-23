package org.bukkit.event.inventory;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.Event;
import org.bukkit.inventory.Inventory;

public class InventoryEvent extends Event {
    public Inventory getInventory() { return null; }
    public java.util.List<HumanEntity> getViewers() { return null; }
}
