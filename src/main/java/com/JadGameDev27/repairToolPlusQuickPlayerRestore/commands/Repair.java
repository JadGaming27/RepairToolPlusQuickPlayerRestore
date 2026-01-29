package com.JadGameDev27.repairToolPlusQuickPlayerRestore.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import com.JadGameDev27.repairToolPlusQuickPlayerRestore.RepairToolPlusQuickPlayerRestore;
import org.jetbrains.annotations.NotNull;

public final class Repair implements CommandExecutor {

    private final RepairToolPlusQuickPlayerRestore instance;

    public Repair (RepairToolPlusQuickPlayerRestore plugin) {
        instance = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player)
        {
            Player p = (Player)sender;
            ItemStack heldItem = p.getInventory().getItemInMainHand();
            if (heldItem != null && !heldItem.getType().isAir()){
                if (heldItem.containsEnchantment(Enchantment.MENDING)){
                    ItemMeta d = heldItem.getItemMeta();
                    if (d instanceof Damageable de) {
                        int minxp = instance.getConfig().getInt("min-xp");
                        int maxxp = instance.getConfig().getInt("max-xp");

                        int maxDurability = heldItem.getType().getMaxDurability();
                        int remaining = maxDurability - de.getDamage();
                        int xptoreduce = map(remaining, 0, maxDurability, maxxp, minxp);

                        if (p.getLevel() >= xptoreduce) {
                            //check if player has the xp
                            de.setDamage(0);
                            heldItem.setItemMeta(de);
                            p.setLevel(p.getLevel()-xptoreduce);
                            sender.sendMessage(ChatColor.GREEN + "Tool repaired successfully!");
                        } else {
                            sender.sendMessage(ChatColor.RED + "This repair needs " + xptoreduce + " xp to repair!");
                        }
                        //PROCCED
                    } else {
                        //some weird blocks with mending init
                        sender.sendMessage(ChatColor.RED + "This ain't no tool brother.");
                    }
                } else {
                    sender.sendMessage(ChatColor.RED + "The tool must have mending enchantment!");
                }
            } else {
                sender.sendMessage(ChatColor.RED + "Please hold a tool in your main hand!");
            }

        } else {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
        }

        return true;
    }
    public static int map(int x, int in_min, int in_max, int out_min, int out_max) {
        // We use long to prevent overflow if (x - in_min) * (out_max - out_min) is very large
        return (int) ((long)(x - in_min) * (out_max - out_min) / (in_max - in_min) + out_min);
    }
}
