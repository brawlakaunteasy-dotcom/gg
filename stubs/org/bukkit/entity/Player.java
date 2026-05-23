package org.bukkit.entity;

public interface Player extends HumanEntity {
    boolean isOnline();
    void kickPlayer(String message);
    void sendMessage(String message);
}
