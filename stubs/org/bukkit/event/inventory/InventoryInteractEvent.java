package org.bukkit.event.inventory;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class InventoryInteractEvent extends InventoryEvent implements Cancellable {
    public HumanEntity getWhoClicked() { return null; }
    public Event.Result getResult() { return Event.Result.DEFAULT; }
    public void setResult(Event.Result result) {}
    @Override public boolean isCancelled() { return false; }
    @Override public void setCancelled(boolean cancel) {}
}
