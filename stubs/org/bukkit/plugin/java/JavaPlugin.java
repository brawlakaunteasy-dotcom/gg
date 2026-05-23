package org.bukkit.plugin.java;

import org.bukkit.plugin.Plugin;

import java.util.logging.Logger;

public abstract class JavaPlugin implements Plugin {
    private final Logger logger = Logger.getLogger("ExAntiBotFillter");
    public void onEnable() {}
    public void onDisable() {}
    public void onLoad() {}
    @Override public Logger getLogger() { return logger; }
}
