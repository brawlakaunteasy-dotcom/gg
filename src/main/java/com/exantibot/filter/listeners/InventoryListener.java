package com.exantibot.filter.listeners;

import com.exantibot.filter.ExAntiBotFillter;
import com.exantibot.filter.VerificationManager;
import com.exantibot.filter.VerificationSession;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class InventoryListener implements Listener {

    private final ExAntiBotFillter plugin;
    private final VerificationManager manager;

    public InventoryListener(ExAntiBotFillter plugin, VerificationManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onClick(InventoryClickEvent event) {
        HumanEntity human = event.getWhoClicked();
        if (!(human instanceof Player)) return;
        Player player = (Player) human;

        VerificationSession session = manager.getSession(player);
        if (session == null) return;
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top == null || top != session.getInventory()) {
            // Not our menu - cancel anyway since they shouldn't have other inventories open
            event.setCancelled(true);
            event.setResult(org.bukkit.event.Event.Result.DENY);
            // Re-open captcha next tick
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    manager.openMenu((Player) human);
                }
            });
            return;
        }

        // Always cancel - they cannot move items, only right-click on cookies
        event.setCancelled(true);
        event.setResult(org.bukkit.event.Event.Result.DENY);

        int rawSlot = event.getRawSlot();
        // rawSlot < SIZE means a slot in the top (captcha) inventory
        if (rawSlot < 0 || rawSlot >= top.getSize()) {
            return; // clicks in their own inventory just get cancelled
        }

        ClickType type = event.getClick();
        // We only accept RIGHT clicks (per spec: "ong tugma" = right mouse button)
        if (type != ClickType.RIGHT && type != ClickType.SHIFT_RIGHT) {
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }

        if (clicked.getType() == Material.COOKIE && session.getCookieSlots().contains(rawSlot)) {
            // Correct cookie
            if (session.getClickedCookies().add(rawSlot)) {
                // Replace cookie with a "checked" indicator (lime stained glass pane if available, else sponge)
                Material checkMat = Material.matchMaterial("LIME_STAINED_GLASS_PANE");
                if (checkMat == null) checkMat = Material.matchMaterial("LIME_STAINED_GLASS");
                if (checkMat == null) checkMat = Material.matchMaterial("EMERALD_BLOCK");
                if (checkMat == null) checkMat = Material.EMERALD;

                ItemStack marker = new ItemStack(checkMat, 1);
                top.setItem(rawSlot, marker);
                player.sendMessage(org.bukkit.ChatColor.GREEN + "[AntiBot] Cookie tanlandi: "
                        + session.getClickedCookies().size() + "/" + session.getCookieSlots().size());

                if (session.isAllCookiesClicked()) {
                    manager.handleSuccess(player);
                }
            }
        } else {
            // Wrong item right-clicked
            manager.handleWrongClick(player);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        HumanEntity human = event.getWhoClicked();
        if (!(human instanceof Player)) return;
        if (manager.isVerifying((Player) human)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClose(InventoryCloseEvent event) {
        HumanEntity human = event.getPlayer();
        if (!(human instanceof Player)) return;
        final Player player = (Player) human;

        if (!manager.isVerifying(player)) return;

        VerificationSession session = manager.getSession(player);
        // If they closed without finishing, reopen on next tick
        if (session != null && !session.isAllCookiesClicked()) {
            Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
                @Override
                public void run() {
                    if (manager.isVerifying(player) && player.isOnline()) {
                        manager.openMenu(player);
                    }
                }
            }, 2L);
        }
    }
}
