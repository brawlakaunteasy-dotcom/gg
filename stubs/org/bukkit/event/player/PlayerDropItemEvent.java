package org.bukkit.event.player;

import org.bukkit.event.Cancellable;

public class PlayerDropItemEvent extends PlayerEvent implements Cancellable {
    @Override public boolean isCancelled() { return false; }
    @Override public void setCancelled(boolean cancel) {}
}
