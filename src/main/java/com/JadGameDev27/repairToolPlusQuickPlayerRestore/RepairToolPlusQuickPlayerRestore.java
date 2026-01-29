package com.JadGameDev27.repairToolPlusQuickPlayerRestore;

import com.JadGameDev27.repairToolPlusQuickPlayerRestore.commands.QuickRecover;
import com.JadGameDev27.repairToolPlusQuickPlayerRestore.commands.Repair;
import com.google.gson.Gson;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RepairToolPlusQuickPlayerRestore extends JavaPlugin {

    public List<MUUID> uuids;
    public String dbName = "database.json";
    public String pluginPath = this.getDataFolder().getAbsolutePath();
    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!Files.exists(Path.of(pluginPath + "/" + dbName))){//NEW INITIALIZE
            saveResource(dbName, false);
            Gson gs = new Gson();
            OfflinePlayer[] op = this.getServer().getOfflinePlayers();
            List<Players> ps = new ArrayList<>();
            for (OfflinePlayer o : op){
                ps.add(new Players(o.getUniqueId(), o.getName(), new ArrayList<>(), 0));
            }
            String js = gs.toJson(ps);
            try {
                Files.writeString(Path.of(pluginPath + "/" + dbName), js);
            } catch (IOException e) {
                this.getLogger().warning(e.getMessage());
                //throw new RuntimeException(e);
            }
        }

        uuids = new ArrayList<>();
        // Plugin startup logic
        this.getCommand("repair").setExecutor(new Repair(this));
        this.getCommand("qr").setExecutor(new QuickRecover(this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}

