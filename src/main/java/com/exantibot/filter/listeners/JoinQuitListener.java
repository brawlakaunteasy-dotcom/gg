package com.exantibot.filter.listeners;

import com.exantibot.filter.ExAntiBotFillter;
import com.exantibot.filter.VerificationManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuitListener implements Listener {

    private final ExAntiBotFillter plugin;
    private final VerificationManager manager;

    public JoinQuitListener(ExAntiBotFillter plugin, VerificationManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        // Fresh captcha session for every join
        manager.startSession(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.clearSession(event.getPlayer().getUniqueId());
    }
}
