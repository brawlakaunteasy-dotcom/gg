package uz.exant.exantibotfillter.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import uz.exant.exantibotfillter.ExAntiBotFillter;
import uz.exant.exantibotfillter.gui.CookieMenu;
import uz.exant.exantibotfillter.manager.VerificationManager;

/**
 * Tasdiqlanmagan o'yinchilar uchun barcha asosiy harakatlarni
 * to'sib turuvchi listener.
 */
public class PlayerListener implements Listener {

    private final ExAntiBotFillter plugin;

    public PlayerListener(ExAntiBotFillter plugin) {
        this.plugin = plugin;
    }

    private VerificationManager vm() {
        return plugin.getVerificationManager();
    }

    private boolean blocked(Player p) {
        return p != null && !vm().isVerified(p);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        final Player p = e.getPlayer();
        // Yangi foydalanuvchi -> tasdiqlanmagan deb belgilash
        vm().clear(p);
        // Bir necha tickdan keyin menyuni ochamiz (client to'liq yuklansin)
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                if (p.isOnline()) {
                    vm().startVerification(p);
                }
            }
        }, 10L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        vm().clear(e.getPlayer());
    }

    // ---------- Menyu bilan ishlash ----------

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        CookieMenu menu = vm().getMenu(p);

        if (menu != null && menu.getInventory() != null && e.getView().getTopInventory() == menu.getInventory()) {
            // Hech narsa ko'tarilmasin / surilmasin
            e.setCancelled(true);
            // Faqat top-inventory ichidagi o'ng tugma cookie tanlash hisoblanadi
            if (e.getClickedInventory() == menu.getInventory()) {
                ClickType type = e.getClick();
                if (type == ClickType.RIGHT || type == ClickType.SHIFT_RIGHT) {
                    menu.onRightClick(e.getRawSlot());
                }
                // Chap tugma va boshqalari e'tiborsiz qoldiriladi
            }
            return;
        }

        // Tasdiqlanmagan bo'lsa boshqa hech qanday inventory bilan ishlamasin
        if (blocked(p)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        CookieMenu menu = vm().getMenu(p);
        if (menu != null && e.getView().getTopInventory() == menu.getInventory()) {
            e.setCancelled(true);
            return;
        }
        if (blocked(p)) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player)) return;
        Player p = (Player) e.getPlayer();
        CookieMenu menu = vm().getMenu(p);
        if (menu != null && menu.getInventory() != null && e.getInventory() == menu.getInventory()) {
            menu.onClose();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onOpen(InventoryOpenEvent e) {
        if (!(e.getPlayer() instanceof Player)) return;
        Player p = (Player) e.getPlayer();
        CookieMenu menu = vm().getMenu(p);
        if (menu != null && e.getInventory() == menu.getInventory()) return;
        if (blocked(p)) e.setCancelled(true);
    }

    // ---------- Bloklash hodisalari ----------

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onChat(AsyncPlayerChatEvent e) {
        if (blocked(e.getPlayer())) {
            e.setCancelled(true);
            // umuman hech qanday xabar yubormaslik
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        if (blocked(e.getPlayer())) {
            e.setCancelled(true);
            // hech qanday xabar yubormaslik
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInteractEntity(PlayerInteractEntityEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBreak(BlockBreakEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlace(BlockPlaceEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onDrop(PlayerDropItemEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onSwap(PlayerSwapHandItemsEvent e) {
        if (blocked(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onDamage(EntityDamageEvent e) {
        Entity ent = e.getEntity();
        if (ent instanceof Player && blocked((Player) ent)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onDamageBy(EntityDamageByEntityEvent e) {
        Entity dmg = e.getDamager();
        if (dmg instanceof Player && blocked((Player) dmg)) {
            e.setCancelled(true);
        }
        Entity victim = e.getEntity();
        if (victim instanceof Player && blocked((Player) victim)) {
            e.setCancelled(true);
        }
    }
}
