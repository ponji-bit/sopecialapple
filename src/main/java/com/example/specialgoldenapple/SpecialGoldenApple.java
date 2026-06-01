package com.example.specialgoldenapple;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.scheduler.BukkitTask;

public class SpecialGoldenApple extends JavaPlugin {
    private static SpecialGoldenApple instance;
    private NamespacedKey key;
    private Map<UUID, BukkitTask> activeTasks = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        key = new NamespacedKey(this, "special_golden_apple");

        getCommand("egapple").setExecutor(new EgAppleCommand(this));
        getServer().getPluginManager().registerEvents(new ConsumeListener(this), this);
    }

    @Override
    public void onDisable() {
        // clear scheduled tasks
        for (BukkitTask t : activeTasks.values()) {
            if (t != null) t.cancel();
        }
        activeTasks.clear();
    }

    public NamespacedKey getKey() {
        return key;
    }

    public Map<UUID, BukkitTask> getActiveTasks() {
        return activeTasks;
    }

    public static SpecialGoldenApple getInstance() {
        return instance;
    }
}
