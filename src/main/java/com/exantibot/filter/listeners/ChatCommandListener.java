package com.exantibot.filter.listeners;

import com.exantibot.filter.VerificationManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

/**
 * Blocks all chat and all commands while a player is in the captcha.
 * (Per spec: even /server and gamemode-related commands must be blocked,
 *  and the player must not be able to write anything in chat.)
 */
public class ChatCommandListener implements Listener {

    private final VerificationManager manager;

    public ChatCommandListener(VerificationManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (manager.isVerifying(player)) {
            event.setCancelled(true);
            // Per spec: nothing should appear in chat at all - we silently drop the message
            // (no message back to the player either).
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (manager.isVerifying(player)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "[AntiBot] Avval cookie testidan o'ting.");
        }
    }
}
