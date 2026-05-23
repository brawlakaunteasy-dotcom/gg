package org.bukkit.inventory.meta;

import java.util.List;

public interface ItemMeta {
    void setDisplayName(String name);
    String getDisplayName();
    void setLore(List<String> lore);
    List<String> getLore();
}
