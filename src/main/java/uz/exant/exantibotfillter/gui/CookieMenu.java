package uz.exant.exantibotfillter.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uz.exant.exantibotfillter.ExAntiBotFillter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Cookie tanlash menyusi (54 slot).
 * 5 ta cookie tasodifiy joylarda paydo bo'ladi.
 * Foydalanuvchi har bir cookie ustiga o'ng tugmani bosib hammasini
 * topishi kerak. Xatoga 1-marta yo'l qo'yilsa 2-urinish, 2-marta
 * xato bo'lsa kick. 60 soniya vaqt.
 */
public class CookieMenu {

    private static final int SIZE = 54;
    private static final int COOKIE_COUNT = 5;
    private static final long TIMEOUT_TICKS = 20L * 60L; // 60 soniya

    /**
     * Yolg'on (cookie bo'lmagan) itemlar ro'yxati.
     * 1.13+ API da mavjud bo'lgan oziq-ovqat materiallari.
     */
    private static final Material[] DECOY_MATERIALS = new Material[] {
            Material.BREAD,
            Material.APPLE,
            Material.CARROT,
            Material.POTATO,
            Material.BAKED_POTATO,
            Material.MELON_SLICE,
            Material.PUMPKIN_PIE,
            Material.CAKE,
            Material.GOLDEN_APPLE,
            Material.SUGAR,
            Material.WHEAT,
            Material.EGG,
            Material.CHORUS_FRUIT,
            Material.BEETROOT,
            Material.COCOA_BEANS
    };

    private final ExAntiBotFillter plugin;
    private final UUID playerId;
    private final int attempt; // 1 yoki 2

    private Inventory inventory;
    private final Set<Integer> cookieSlots = new HashSet<Integer>();
    private final Set<Integer> selectedSlots = new HashSet<Integer>();

    private BukkitTask timeoutTask;
    private boolean completed;
    private boolean closing; // dastur tomonidan yopilayotgan bo'lsa
    private boolean failing; // muvaffaqiyatsiz, yangi menyu ochilmoqda yoki kick

    public CookieMenu(ExAntiBotFillter plugin, Player player, int attempt) {
        this.plugin = plugin;
        this.playerId = player.getUniqueId();
        this.attempt = attempt;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getAttempt() {
        return attempt;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isClosing() {
        return closing;
    }

    public boolean isFailing() {
        return failing;
    }

    /**
     * Menyuni yaratib, foydalanuvchiga ochadi.
     */
    public void open() {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) return;

        String title = ChatColor.GOLD + "" + ChatColor.BOLD + "Cookie tanlang "
                + ChatColor.DARK_GRAY + "(" + attempt + "/2)";
        if (title.length() > 32) {
            // Bukkit titre cheklovi (1.13 da ~32 belgi). Xavfsiz qisqartirish.
            title = title.substring(0, 32);
        }
        this.inventory = Bukkit.createInventory(null, SIZE, title);

        // 1) Tasodifiy 5 ta slot tanlash
        List<Integer> slots = new ArrayList<Integer>(SIZE);
        for (int i = 0; i < SIZE; i++) slots.add(i);
        Random rnd = new Random();
        Collections.shuffle(slots, rnd);
        for (int i = 0; i < COOKIE_COUNT; i++) {
            cookieSlots.add(slots.get(i));
        }

        // 2) Cookie larni qo'yish
        for (Integer slot : cookieSlots) {
            inventory.setItem(slot, buildCookie(false));
        }

        // 3) Boshqa slotlarni tasodifiy decoy itemlar bilan to'ldirish
        for (int i = 0; i < SIZE; i++) {
            if (cookieSlots.contains(i)) continue;
            Material mat = DECOY_MATERIALS[rnd.nextInt(DECOY_MATERIALS.length)];
            inventory.setItem(i, buildDecoy(mat));
        }

        // 4) Menyu ochish
        player.openInventory(inventory);

        // 5) 60 soniya timer
        startTimeout();
    }

    private void startTimeout() {
        cancelTimeout();
        this.timeoutTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (completed || failing) return;
                Player p = Bukkit.getPlayer(playerId);
                if (p == null || !p.isOnline()) return;
                // Vaqt tugadi -> xato hisoblanadi
                handleFail("§cVaqt tugadi!");
            }
        }.runTaskLater(plugin, TIMEOUT_TICKS);
    }

    public void cancelTimeout() {
        if (timeoutTask != null) {
            try { timeoutTask.cancel(); } catch (Throwable ignored) {}
            timeoutTask = null;
        }
    }

    /**
     * Foydalanuvchi top-inventory ichida bir slotni o'ng tugma bilan bosganda
     * chaqiriladi.
     */
    public void onRightClick(int slot) {
        if (completed || failing) return;
        if (slot < 0 || slot >= SIZE) return;
        if (selectedSlots.contains(slot)) return; // qayta bosish — e'tiborsiz

        if (cookieSlots.contains(slot)) {
            selectedSlots.add(slot);
            inventory.setItem(slot, buildCookie(true));
            if (selectedSlots.size() >= COOKIE_COUNT) {
                handleSuccess();
            }
        } else {
            handleFail("§cNoto'g'ri item!");
        }
    }

    /**
     * Foydalanuvchi menyuni yopgan bo'lsa va u hali tugamagan/xato qilmagan bo'lsa,
     * menyuni qaytadan ochish kerak.
     */
    public void onClose() {
        if (completed || failing || closing) return;
        // Keyingi tickda qayta ochamiz (Bukkit ichida CloseEvent paytida open chaqirib bo'lmaydi)
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                Player p = Bukkit.getPlayer(playerId);
                if (p == null || !p.isOnline()) return;
                if (completed || failing) return;
                if (plugin.getVerificationManager().isVerified(p)) return;
                p.openInventory(inventory);
            }
        }, 2L);
    }

    private void handleSuccess() {
        completed = true;
        cancelTimeout();
        Player p = Bukkit.getPlayer(playerId);
        if (p == null) return;
        plugin.getVerificationManager().markVerified(p);
        plugin.getVerificationManager().removeMenu(p);
        closing = true;
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                Player pl = Bukkit.getPlayer(playerId);
                if (pl != null && pl.isOnline()) {
                    pl.closeInventory();
                    pl.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD
                            + "Siz bot emasligingiz tasdiqlandi!");
                }
            }
        });
    }

    private void handleFail(final String reason) {
        if (failing || completed) return;
        failing = true;
        cancelTimeout();
        final Player p = Bukkit.getPlayer(playerId);
        if (p == null || !p.isOnline()) return;

        if (attempt >= 2) {
            // 2-urinishda xato -> kick
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    Player pl = Bukkit.getPlayer(playerId);
                    if (pl == null) return;
                    plugin.getVerificationManager().clear(pl);
                    pl.kickPlayer(ChatColor.RED + "" + ChatColor.BOLD
                            + "ExAntiBotFillter\n"
                            + ChatColor.RESET + ChatColor.RED
                            + "Siz bot deb topildingiz. " + reason);
                }
            });
        } else {
            // 1-urinishda xato -> 2-urinish menyusi
            Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
                @Override
                public void run() {
                    Player pl = Bukkit.getPlayer(playerId);
                    if (pl == null || !pl.isOnline()) return;
                    pl.sendMessage(ChatColor.YELLOW + "Oxirgi imkoniyat! Yana xato qilsangiz kick qilinasiz.");
                    CookieMenu next = new CookieMenu(plugin, pl, 2);
                    plugin.getVerificationManager().setMenu(pl, next);
                    next.open();
                }
            }, 2L);
            // Hozirgi menyuni dastur tomonidan yopish (reopen ishlamasligi uchun closing flag)
            closing = true;
            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    Player pl = Bukkit.getPlayer(playerId);
                    if (pl != null && pl.isOnline()) pl.closeInventory();
                }
            });
        }
    }

    // ---------- Item yaratish yordamchilari ----------

    @SuppressWarnings("deprecation")
    private ItemStack buildCookie(boolean selected) {
        ItemStack item = new ItemStack(Material.COOKIE, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (selected) {
                meta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "Tanlangan cookie");
                meta.setLore(Arrays.asList(ChatColor.GRAY + "Bu cookie tanlandi."));
                try {
                    meta.addEnchant(Enchantment.DURABILITY, 1, true);
                    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                } catch (Throwable ignored) {}
            } else {
                meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Cookie");
                meta.setLore(Arrays.asList(
                        ChatColor.YELLOW + "Hammasini topib, o'ng tugma bilan bosing.",
                        ChatColor.GRAY + "Jami: " + COOKIE_COUNT + " ta"));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack buildDecoy(Material mat) {
        ItemStack item = new ItemStack(mat, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "Bu cookie emas");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Faqat cookie larni tanlang!"));
            item.setItemMeta(meta);
        }
        return item;
    }
}
