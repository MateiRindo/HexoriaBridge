package com.hexoria.bridge;

import com.hexoria.bridge.command.HBridgeCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class HexoriaBridge extends JavaPlugin {
    private PackScanner packScanner;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.packScanner = new PackScanner(this);

        HBridgeCommand command = new HBridgeCommand(this, packScanner);
        if (getCommand("hbridge") == null) {
            getLogger().severe("Comando hbridge não foi declarado em plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("hbridge").setExecutor(command);
        getCommand("hbridge").setTabCompleter(command);

        getLogger().info("HexoriaBridge 0.1.0 habilitado.");
        getLogger().info("Geyser-Spigot: " + pluginPresent("Geyser-Spigot"));
        getLogger().info("Floodgate: " + (pluginPresent("floodgate") || pluginPresent("Floodgate")));
        getLogger().info("Conversor Java -> Bedrock: ainda não implementado nesta versão inicial.");
    }

    public boolean pluginPresent(String name) {
        return getServer().getPluginManager().getPlugin(name) != null;
    }

    public File getPacksDirectory() {
        File dir = new File(getDataFolder(), "packs");
        if (!dir.exists() && !dir.mkdirs()) {
            getLogger().warning("Não foi possível criar " + dir.getAbsolutePath());
        }
        return dir;
    }
}
