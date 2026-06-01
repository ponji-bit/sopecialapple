package com.example.specialgoldenapple;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.Material;
import org.bukkit.ChatColor;

import java.util.Collections;
import java.util.List;

public class EgAppleCommand implements CommandExecutor {
    private final SpecialGoldenApple plugin;

    public EgAppleCommand(SpecialGoldenApple plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission(plugin.getConfig().getString("permissions.reload", "egapple.reload"))) {
                sender.sendMessage(plugin.getConfig().getString("messages.no-permission", "このコマンドを使用する権限がありません。"));
                return true;
            }
            plugin.reloadConfig();
            sender.sendMessage(plugin.getConfig().getString("messages.reload", "SpecialGoldenApple の設定を再読み込みしました。"));
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(plugin.getConfig().getString("messages.usage", "使い方: /egapple <プレイヤー名> <個数>"));
            return true;
        }

        if (!sender.hasPermission(plugin.getConfig().getString("permissions.give", "egapple.give"))) {
            sender.sendMessage(plugin.getConfig().getString("messages.no-permission", "このコマンドを使用する権限がありません。"));
            return true;
        }

        String targetName = args[0];
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null || !target.isOnline()) {
            sender.sendMessage(plugin.getConfig().getString("messages.player-not-found", "指定したプレイヤーが見つかりません。"));
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(plugin.getConfig().getString("messages.invalid-amount", "個数は1〜64で指定してください。"));
            return true;
        }

        int max = plugin.getConfig().getInt("command.max-amount", 64);
        if (amount < 1 || amount > max) {
            sender.sendMessage(plugin.getConfig().getString("messages.invalid-amount", "個数は1〜64で指定してください。"));
            return true;
        }

        ItemStack item = createSpecialApple(amount);

        // Try to add to inventory; drop leftover at feet
        var leftover = target.getInventory().addItem(item);
        if (!leftover.isEmpty()) {
            for (ItemStack stack : leftover.values()) {
                Location loc = target.getLocation();
                target.getWorld().dropItemNaturally(loc, stack);
            }
        }

        String senderMsg = plugin.getConfig().getString("messages.give-sender", "%player%に特殊な金リンゴを%amount%個配布しました。");
        String receiverMsg = plugin.getConfig().getString("messages.give-receiver", "特殊な金リンゴを%amount%個受け取りました。");
        senderMsg = senderMsg.replace("%player%", target.getName()).replace("%amount%", String.valueOf(amount));
        receiverMsg = receiverMsg.replace("%amount%", String.valueOf(amount));

        sender.sendMessage(senderMsg);
        target.sendMessage(receiverMsg);

        return true;
    }

    private ItemStack createSpecialApple(int amount) {
        ItemStack stack = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            String name = plugin.getConfig().getString("item.name", "特殊な金リンゴ");
            List<String> lore = plugin.getConfig().getStringList("item.lore");
            meta.setDisplayName(ChatColor.RESET + name);
            meta.setLore(lore);
            NamespacedKey key = plugin.getKey();
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte)1);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
