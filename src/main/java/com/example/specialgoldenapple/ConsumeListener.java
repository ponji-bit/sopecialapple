package com.example.specialgoldenapple;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;

public class ConsumeListener implements Listener {
    private final SpecialGoldenApple plugin;

    public ConsumeListener(SpecialGoldenApple plugin) {
        this.plugin = plugin;
    }

    private boolean isSpecial(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.ENCHANTED_GOLDEN_APPLE) return false;
        if (!item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        NamespacedKey key = plugin.getKey();
        return meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent e) {
        if (!isSpecial(e.getItem())) return;
        Player p = e.getPlayer();

        // run one tick later to let vanilla hunger restore happen, then remove vanilla potion effects
        new BukkitRunnable() {
            @Override
            public void run() {
                // remove common vanilla effects applied by enchanted golden apple
                p.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
                p.removePotionEffect(PotionEffectType.REGENERATION);
                p.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
                p.removePotionEffect(PotionEffectType.ABSORPTION);

                int hearts = plugin.getConfig().getInt("effect.absorption-hearts", 8);
                double amount = hearts * 2.0;
                p.setAbsorptionAmount(amount);

                String action = plugin.getConfig().getString("actionbar.eat", "金ハート +8");
                p.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(action));

                // cancel previous task if present
                Map<UUID, BukkitTask> tasks = plugin.getActiveTasks();
                BukkitTask prev = tasks.remove(p.getUniqueId());
                if (prev != null) prev.cancel();

                int duration = plugin.getConfig().getInt("effect.duration-seconds", 120);
                BukkitTask t = new BukkitRunnable() {
                    @Override
                    public void run() {
                        p.setAbsorptionAmount(0);
                        plugin.getActiveTasks().remove(p.getUniqueId());
                    }
                }.runTaskLater(plugin, duration * 20L);
                tasks.put(p.getUniqueId(), t);
            }
        }.runTaskLater(plugin, 1L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        Map<UUID, BukkitTask> tasks = plugin.getActiveTasks();
        BukkitTask t = tasks.remove(id);
        if (t != null) t.cancel();
        e.getPlayer().setAbsorptionAmount(0);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        UUID id = e.getEntity().getUniqueId();
        Map<UUID, BukkitTask> tasks = plugin.getActiveTasks();
        BukkitTask t = tasks.remove(id);
        if (t != null) t.cancel();
        e.getEntity().setAbsorptionAmount(0);
    }
}
