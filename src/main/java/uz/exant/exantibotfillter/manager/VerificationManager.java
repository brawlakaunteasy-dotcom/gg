package uz.exant.exantibotfillter.manager;

import org.bukkit.entity.Player;
import uz.exant.exantibotfillter.ExAntiBotFillter;
import uz.exant.exantibotfillter.gui.CookieMenu;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tasdiqlash holatini boshqaradi: kim hozir menyu ichida,
 * kim allaqachon tasdiqlangan.
 */
public class VerificationManager {

    private final ExAntiBotFillter plugin;
    private final Map<UUID, CookieMenu> activeMenus = new ConcurrentHashMap<UUID, CookieMenu>();
    private final Map<UUID, Boolean> verified = new ConcurrentHashMap<UUID, Boolean>();

    public VerificationManager(ExAntiBotFillter plugin) {
        this.plugin = plugin;
    }

    public boolean isVerified(Player player) {
        Boolean v = verified.get(player.getUniqueId());
        return v != null && v;
    }

    public void markVerified(Player player) {
        verified.put(player.getUniqueId(), Boolean.TRUE);
    }

    public void clear(Player player) {
        verified.remove(player.getUniqueId());
        CookieMenu old = activeMenus.remove(player.getUniqueId());
        if (old != null) {
            old.cancelTimeout();
        }
    }

    public CookieMenu getMenu(Player player) {
        return activeMenus.get(player.getUniqueId());
    }

    public void setMenu(Player player, CookieMenu menu) {
        activeMenus.put(player.getUniqueId(), menu);
    }

    public void removeMenu(Player player) {
        activeMenus.remove(player.getUniqueId());
    }

    public void startVerification(Player player) {
        if (isVerified(player)) return;
        CookieMenu existing = activeMenus.get(player.getUniqueId());
        if (existing != null) {
            existing.cancelTimeout();
        }
        CookieMenu menu = new CookieMenu(plugin, player, 1);
        activeMenus.put(player.getUniqueId(), menu);
        menu.open();
    }

    public void shutdown() {
        for (CookieMenu m : activeMenus.values()) {
            m.cancelTimeout();
        }
        activeMenus.clear();
        verified.clear();
    }
}
