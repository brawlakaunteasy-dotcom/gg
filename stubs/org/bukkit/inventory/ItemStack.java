package org.bukkit.inventory;

import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemStack {
    public ItemStack(Material material, int amount) {}
    public ItemStack(Material material) {}
    public Material getType() { return null; }
    public void setType(Material material) {}
    public ItemMeta getItemMeta() { return null; }
    public boolean setItemMeta(ItemMeta meta) { return true; }
    public int getAmount() { return 0; }
    public void setAmount(int amount) {}
}
