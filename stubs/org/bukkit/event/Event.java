package org.bukkit.event;

public abstract class Event {
    public enum Result { DENY, DEFAULT, ALLOW }
    public String getEventName() { return getClass().getSimpleName(); }
}
