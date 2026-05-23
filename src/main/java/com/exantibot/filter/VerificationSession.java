package com.exantibot.filter;

import org.bukkit.inventory.Inventory;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Holds captcha state for a single player.
 */
public class VerificationSession {

    private final UUID playerId;
    private int attempt;          // 1 = page (1/2), 2 = page (2/2)
    private Inventory inventory;
    private final Set<Integer> cookieSlots = new HashSet<Integer>();
    private final Set<Integer> clickedCookies = new HashSet<Integer>();
    private long startTimeMillis;
    private int timeoutTaskId = -1;

    public VerificationSession(UUID playerId) {
        this.playerId = playerId;
        this.attempt = 1;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getAttempt() {
        return attempt;
    }

    public void setAttempt(int attempt) {
        this.attempt = attempt;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Set<Integer> getCookieSlots() {
        return cookieSlots;
    }

    public Set<Integer> getClickedCookies() {
        return clickedCookies;
    }

    public void resetCookies() {
        cookieSlots.clear();
        clickedCookies.clear();
    }

    public boolean isAllCookiesClicked() {
        return !cookieSlots.isEmpty() && clickedCookies.size() >= cookieSlots.size();
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public void setStartTimeMillis(long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    public int getTimeoutTaskId() {
        return timeoutTaskId;
    }

    public void setTimeoutTaskId(int timeoutTaskId) {
        this.timeoutTaskId = timeoutTaskId;
    }
}
