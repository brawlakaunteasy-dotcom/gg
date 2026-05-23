package com.exantibot.filter;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Builds the 54-slot cookie captcha inventory.
 */
public final class MenuBuilder {

    public static final int SIZE = 54;
    public static final int COOKIE_COUNT = 5;

    private static final Random RANDOM = new Random();

    /** A pool of safe filler materials available since Minecraft 1.13+. */
    private static final List<Material> FILLER_POOL = buildFillerPool();

    private MenuBuilder() {}

    public static String buildTitle(int attempt) {
        // Title format: "(1/2) Cookie tanlang" or "(2/2) Cookie tanlang"
        String prefix = (attempt == 2) ? "(2/2)" : "(1/2)";
        String title = ChatColor.DARK_RED + prefix + ChatColor.GOLD + " Cookie (pecheniya) tanlang";
        // Bukkit inventory titles must be <= 32 characters on legacy versions; trim if needed.
        if (title.length() > 32) {
            title = title.substring(0, 32);
        }
        return title;
    }

    public static Inventory buildInventory(Player player, VerificationSession session) {
        String title = buildTitle(session.getAttempt());
        Inventory inv = Bukkit.createInventory(player, SIZE, title);

        session.resetCookies();

        // Pick 5 unique random slots for cookies
        List<Integer> slotPool = new ArrayList<Integer>();
        for (int i = 0; i < SIZE; i++) {
            slotPool.add(i);
        }
        Collections.shuffle(slotPool, RANDOM);
        Set<Integer> cookieSlots = new HashSet<Integer>();
        for (int i = 0; i < COOKIE_COUNT; i++) {
            cookieSlots.add(slotPool.get(i));
        }
        session.getCookieSlots().addAll(cookieSlots);

        // Fill the inventory: cookies on chosen slots, varied items elsewhere
        for (int i = 0; i < SIZE; i++) {
            if (cookieSlots.contains(i)) {
                inv.setItem(i, buildCookie());
            } else {
                inv.setItem(i, buildFiller());
            }
        }

        return inv;
    }

    private static ItemStack buildCookie() {
        ItemStack item = new ItemStack(Material.COOKIE, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "Cookie (pecheniya)");
            meta.setLore(Arrays.asList(
                    ChatColor.YELLOW + "Bu cookie ustiga sichqonchaning",
                    ChatColor.YELLOW + "ong tugmasini bosing!"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemStack buildFiller() {
        Material mat = FILLER_POOL.get(RANDOM.nextInt(FILLER_POOL.size()));
        ItemStack item = new ItemStack(mat, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GRAY + prettify(mat.name()));
            meta.setLore(Arrays.asList(ChatColor.RED + "Bu cookie emas! Bosmang."));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static String prettify(String name) {
        String lower = name.toLowerCase().replace('_', ' ');
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = true;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (nextUpper && Character.isLetter(c)) {
                sb.append(Character.toUpperCase(c));
                nextUpper = false;
            } else {
                sb.append(c);
                if (c == ' ') {
                    nextUpper = true;
                }
            }
        }
        return sb.toString();
    }

    private static List<Material> buildFillerPool() {
        // Diverse, harmless materials that exist on most modern Spigot versions (1.13+)
        String[] names = new String[] {
                "STONE", "DIRT", "GRASS_BLOCK", "OAK_LOG", "OAK_PLANKS", "COBBLESTONE",
                "SAND", "GRAVEL", "GLASS", "BRICK", "BOOKSHELF", "OBSIDIAN",
                "IRON_INGOT", "GOLD_INGOT", "DIAMOND", "EMERALD", "REDSTONE", "COAL",
                "STICK", "BONE", "FEATHER", "STRING", "PAPER", "WHEAT",
                "APPLE", "BREAD", "CARROT", "POTATO", "BEEF", "PORKCHOP",
                "CHICKEN", "MUTTON", "MELON_SLICE", "PUMPKIN_PIE", "CAKE",
                "WOODEN_SWORD", "WOODEN_PICKAXE", "WOODEN_AXE", "WOODEN_SHOVEL",
                "STONE_SWORD", "STONE_PICKAXE", "IRON_SWORD", "IRON_PICKAXE",
                "BOW", "ARROW", "TNT", "TORCH", "LADDER", "CHEST", "FURNACE",
                "OAK_SAPLING", "OAK_LEAVES", "RED_WOOL", "BLUE_WOOL", "GREEN_WOOL",
                "YELLOW_WOOL", "WHITE_WOOL", "BLACK_WOOL", "ORANGE_WOOL",
                "RED_BED", "WHITE_BED", "OAK_DOOR", "CRAFTING_TABLE",
                "BLAZE_ROD", "ENDER_PEARL", "GHAST_TEAR", "MAGMA_CREAM",
                "FISHING_ROD", "FLINT", "FLINT_AND_STEEL", "SHEARS",
                "LEATHER", "GOLD_NUGGET", "IRON_NUGGET", "CLAY_BALL", "BRICKS",
                "ICE", "SNOW_BLOCK", "PUMPKIN", "MELON", "HAY_BLOCK",
                "SUGAR_CANE", "SUGAR", "EGG", "MILK_BUCKET", "WATER_BUCKET",
                "LAVA_BUCKET", "BUCKET", "COMPASS", "CLOCK", "MAP", "BOOK",
                "WRITABLE_BOOK", "ENCHANTED_BOOK", "PAINTING", "ITEM_FRAME",
                "LEAD", "NAME_TAG", "SADDLE", "MINECART", "BOAT",
                "REDSTONE_TORCH", "REPEATER", "COMPARATOR", "LEVER", "STONE_BUTTON"
        };
        List<Material> list = new ArrayList<Material>();
        for (String n : names) {
            Material m = Material.matchMaterial(n);
            if (m != null) {
                list.add(m);
            }
        }
        // Hard fallback to ensure we always have something
        if (list.isEmpty()) {
            list.add(Material.STONE);
            list.add(Material.DIRT);
        }
        return list;
    }
}
