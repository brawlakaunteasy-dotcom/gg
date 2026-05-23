package uz.exant.exantibotfillter;

import org.bukkit.plugin.java.JavaPlugin;
import uz.exant.exantibotfillter.listener.PlayerListener;
import uz.exant.exantibotfillter.manager.VerificationManager;

/**
 * ExAntiBotFillter - asosiy plugin klassi.
 *
 * Cookie (pecheniya) tanlash menyusi orqali oddiy foydalanuvchini
 * bot dan ajratadi. Java 8 - Java 25 muhitida ishlash uchun
 * 1.8 bytecode-ga compile qilingan.
 */
public final class ExAntiBotFillter extends JavaPlugin {

    private VerificationManager verificationManager;

    @Override
    public void onEnable() {
        this.verificationManager = new VerificationManager(this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getLogger().info("ExAntiBotFillter yoqildi. Cookie tanlash filtri ishga tushdi.");
    }

    @Override
    public void onDisable() {
        if (verificationManager != null) {
            verificationManager.shutdown();
        }
        getLogger().info("ExAntiBotFillter o'chirildi.");
    }

    public VerificationManager getVerificationManager() {
        return verificationManager;
    }
}
