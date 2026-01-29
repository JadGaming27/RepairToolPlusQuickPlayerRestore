package com.JadGameDev27.repairToolPlusQuickPlayerRestore.commands;

import com.JadGameDev27.repairToolPlusQuickPlayerRestore.MUUID;
import com.JadGameDev27.repairToolPlusQuickPlayerRestore.Players;
import com.JadGameDev27.repairToolPlusQuickPlayerRestore.RepairToolPlusQuickPlayerRestore;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import javax.swing.plaf.ButtonUI;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.LogRecord;

public class QuickRecover implements CommandExecutor {

    RepairToolPlusQuickPlayerRestore instance;


    public QuickRecover (RepairToolPlusQuickPlayerRestore plugin) {
        instance = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player)
        {
            Optional<MUUID> ma = instance.uuids.stream().filter(e -> e.getUUID() == ((Player) sender).getUniqueId()).findFirst();
            MUUID m;
            if ((m = ma.orElse(null)) != null) {
                instance.uuids.remove(m);
                if (!m.isExpired(((Player) sender).getWorld().getFullTime())){
                    //PROCEED
                    ((Player) sender).kickPlayer(ChatColor.YELLOW + "Reconnect to server immediately!");
                    //String f = instance.getServer().getWorldContainer().getAbsolutePath();
                    String playerdataFolder = instance.getServer().getWorlds().getFirst().getWorldFolder().getAbsolutePath()+"/playerdata/";
                    File s = new File(playerdataFolder + m.getUUID()+".dat_old");
                    File s2 = new File(playerdataFolder + m.getUUID()+".dat");
                    if (s.exists()){
                        Gson gs = new Gson();
                        Type listType = new TypeToken<List<Players>>(){}.getType();
                        List<Players> ps = null;
                        Players p = null;
                        //instance.getLogger().warning(instance.pluginPath + "/" + instance.dbName);
                        try {
                            ps = gs.fromJson(Files.readString(Path.of(instance.pluginPath + "/" + instance.dbName)), listType);
                            p = ps.stream().filter(ea -> Objects.equals(ea.uuid.toString(), m.getUUID().toString())).findFirst().orElse(null);
                        } catch (IOException e) {
                            instance.getLogger().warning(e.getMessage());
                        }
                        try {
                            Path path = Path.of(s2.getAbsolutePath());
                            Files.delete(path);
                            Files.copy(Path.of(s.getAbsolutePath()), path, StandardCopyOption.REPLACE_EXISTING);
                            instance.getLogger().log(Level.WARNING, "Player " + sender.getName() + " ["+m.getUUID().toString()+"] performed Quick Recover.");
                            p.timestamps.add(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " | SUCCESSFUL");
                            p.qrCounts++;
                            Files.writeString(Path.of(instance.pluginPath + "/" + instance.dbName), new GsonBuilder().setPrettyPrinting().create().toJson(JsonParser.parseString(gs.toJson(ps))));
                        } catch (IOException e) {
                            instance.getLogger().log(Level.WARNING, "Player " + sender.getName() + " ["+m.getUUID().toString()+"] failed to perform Quick Recover.");
                            p.timestamps.add(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " | FAILED");
                            p.qrCounts++;
                            try {
                                Files.writeString(Path.of(instance.pluginPath + "/" + instance.dbName), new GsonBuilder().setPrettyPrinting().create().toJson(JsonParser.parseString(gs.toJson(ps))));
                            } catch (IOException ex) {
                                instance.getLogger().warning(ex.getMessage());
                            }
                            //throw new RuntimeException(e);
                        }
                    }
                } else {
                    instance.uuids.add(new MUUID(((Player) sender).getUniqueId(), ((Player) sender).getWorld().getFullTime()));
                    sender.sendMessage(ChatColor.YELLOW + "Confirm Quick Recover? (re-execute to confirm)");
                }
            } else {
                instance.uuids.add(new MUUID(((Player) sender).getUniqueId(), ((Player) sender).getWorld().getFullTime()));
                sender.sendMessage(ChatColor.YELLOW + "Confirm Quick Recover? (re-execute to confirm)");
            }
        } else {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
        }

        return true;
    }
}
