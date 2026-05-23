package com.exantibot.filter;

import com.exantibot.filter.listeners.ChatCommandListener;
import com.exantibot.filter.listeners.InventoryListener;
import com.exantibot.filter.listeners.JoinQuitListener;
import com.exantibot.filter.listeners.PlayerActionListener;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * ExAntiBotFillter - Cookie captcha bot filter.
 * Compiled for Java 8 bytecode so it works on Java 8 through Java 25+.
 */
public class ExAntiBotFillter extends JavaPlugin {

    private VerificationManager verificationManager;

    @Override
    public void onEnable() {
        this.verificationManager = new VerificationManager(this);

        Bukkit.getPluginManager().registerEvents(new JoinQuitListener(this, verificationManager), this);
        Bukkit.getPluginManager().registerEvents(new InventoryListener(this, verificationManager), this);
        Bukkit.getPluginManager().registerEvents(new ChatCommandListener(verificationManager), this);
        Bukkit.getPluginManager().registerEvents(new PlayerActionListener(verificationManager), this);

        getLogger().info("ExAntiBotFillter enabled. Cookie captcha is active.");
    }

    @Override
    public void onDisable() {
        if (verificationManager != null) {
            verificationManager.shutdown();
        }
        getLogger().info("ExAntiBotFillter disabled.");
    }

    public VerificationManager getVerificationManager() {
        return verificationManager;
    }
}
