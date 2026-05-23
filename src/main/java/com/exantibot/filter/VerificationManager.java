package com.exantibot.filter;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks every player that hasn't yet completed the cookie captcha
 * and exposes operations to open / refresh / fail the menu.
 */
public class VerificationManager {

    /** Time the player has to finish the whole captcha in seconds. */
    public static final int TIMEOUT_SECONDS = 60;

    private final ExAntiBotFillter plugin;
    private final Map<UUID, VerificationSession> sessions = new HashMap<UUID, VerificationSession>();

    public VerificationManager(ExAntiBotFillter plugin) {
        this.plugin = plugin;
    }

    public ExAntiBotFillter getPlugin() {
        return plugin;
    }

    public boolean isVerifying(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public boolean isVerifying(UUID id) {
        return sessions.containsKey(id);
    }

    public VerificationSession getSession(Player player) {
        return sessions.get(player.getUniqueId());
    }

    public VerificationSession getSession(UUID id) {
        return sessions.get(id);
    }

    /** Start a brand new captcha session for a freshly joined player. */
    public void startSession(final Player player) {
        VerificationSession session = new VerificationSession(player.getUniqueId());
        sessions.put(player.getUniqueId(), session);
        session.setStartTimeMillis(System.currentTimeMillis());

        // schedule a single global timeout that kicks the player after TIMEOUT_SECONDS
        scheduleTimeout(player, session);

        // Open menu next tick so join handling has finished
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                openMenu(player);
            }
        });
    }

    private void scheduleTimeout(final Player player, final VerificationSession session) {
        int taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (sessions.containsKey(player.getUniqueId()) && player.isOnline()) {
                    kickPlayer(player, ChatColor.RED + "ExAntiBotFillter: vaqt tugadi (60s). Qaytadan kiring.");
                }
            }
        }.runTaskLater(plugin, TIMEOUT_SECONDS * 20L).getTaskId();
        session.setTimeoutTaskId(taskId);
    }

    /** (Re)open the captcha inventory for the player, keeping current attempt. */
    public void openMenu(final Player player) {
        VerificationSession session = sessions.get(player.getUniqueId());
        if (session == null || !player.isOnline()) {
            return;
        }
        Inventory inv = MenuBuilder.buildInventory(player, session);
        session.setInventory(inv);
        player.openInventory(inv);
    }

    /** Player picked the wrong item; advance attempts or kick. */
    public void handleWrongClick(final Player player) {
        VerificationSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        if (session.getAttempt() >= 2) {
            kickPlayer(player, ChatColor.RED + "ExAntiBotFillter: 2-urinishda ham xato. Siz kick qilindingiz.");
            return;
        }
        // Move to attempt 2 and rebuild
        session.setAttempt(2);
        player.sendMessage(ChatColor.RED + "[AntiBot] Xato tanlov! Oxirgi imkoniyat (2/2).");
        // Close and reopen on next tick
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                player.closeInventory();
                openMenu(player);
            }
        });
    }

    /** Player completed the captcha successfully. */
    public void handleSuccess(final Player player) {
        VerificationSession session = sessions.remove(player.getUniqueId());
        if (session != null && session.getTimeoutTaskId() != -1) {
            Bukkit.getScheduler().cancelTask(session.getTimeoutTaskId());
        }
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                if (player.isOnline()) {
                    player.closeInventory();
                    player.sendMessage(ChatColor.GREEN + "Siz bot emasligingiz tasdiqlandi.");
                }
            }
        });
    }

    /** Forcefully end a session (without success) - used on quit. */
    public void clearSession(UUID id) {
        VerificationSession session = sessions.remove(id);
        if (session != null && session.getTimeoutTaskId() != -1) {
            Bukkit.getScheduler().cancelTask(session.getTimeoutTaskId());
        }
    }

    public void kickPlayer(final Player player, final String reason) {
        clearSession(player.getUniqueId());
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                if (player.isOnline()) {
                    player.kickPlayer(reason);
                }
            }
        });
    }

    public void shutdown() {
        for (UUID id : new HashMap<UUID, VerificationSession>(sessions).keySet()) {
            VerificationSession session = sessions.get(id);
            if (session != null && session.getTimeoutTaskId() != -1) {
                Bukkit.getScheduler().cancelTask(session.getTimeoutTaskId());
            }
        }
        sessions.clear();
    }
}
