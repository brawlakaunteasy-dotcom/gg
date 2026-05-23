package org.bukkit.event.inventory;

import org.bukkit.inventory.ItemStack;

public class InventoryClickEvent extends InventoryInteractEvent {
    public int getRawSlot() { return 0; }
    public int getSlot() { return 0; }
    public ClickType getClick() { return null; }
    public InventoryAction getAction() { return null; }
    public ItemStack getCurrentItem() { return null; }
    public ItemStack getCursor() { return null; }
}
