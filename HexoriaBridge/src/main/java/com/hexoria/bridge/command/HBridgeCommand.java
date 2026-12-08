package com.hexoria.bridge.command;

import com.hexoria.bridge.HexoriaBridge;
import com.hexoria.bridge.PackScanner;
import com.hexoria.bridge.PackScanner.ScanResult;
import org.bukkit.ChatColor;
import org.bukkit.command.*;

import java.io.File;
import java.util.List;

public final class HBridgeCommand implements CommandExecutor, TabCompleter {
    private final HexoriaBridge plugin;
    private final PackScanner scanner;

    public HBridgeCommand(HexoriaBridge plugin, PackScanner scanner) {
        this.plugin = plugin;
        this.scanner = scanner;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hexoriabridge.admin")) {
            sender.sendMessage(ChatColor.RED + "Você não tem permissão.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "§lHexoriaBridge §7v0.1.0");
            sender.sendMessage("§7Paper: §f" + plugin.getServer().getBukkitVersion());
            sender.sendMessage("§7Geyser-Spigot: " + status(plugin.pluginPresent("Geyser-Spigot")));
            sender.sendMessage("§7Floodgate: " + status(plugin.pluginPresent("floodgate") || plugin.pluginPresent("Floodgate")));
            sender.sendMessage("§7Packs para análise: §f" + plugin.getPacksDirectory().getAbsolutePath());
            sender.sendMessage("§eConversão Java -> Bedrock ainda não está disponível nesta versão.");
            return true;
        }
        if (args[0].equalsIgnoreCase("scan")) {
            File target = args.length >= 2
                    ? new File(plugin.getPacksDirectory(), args[1])
                    : plugin.getPacksDirectory();
            java.nio.file.Path base = plugin.getPacksDirectory().toPath().toAbsolutePath().normalize();
            java.nio.file.Path requested = target.toPath().toAbsolutePath().normalize();
            if (!requested.startsWith(base)) {
                sender.sendMessage("§cCaminho inválido.");
                return true;
            }
            ScanResult result = scanner.scan(target);
            sender.sendMessage("§d§lHexoriaBridge §7- análise estrutural");
            sender.sendMessage("§7Diretório válido: " + status(result.validDirectory()));
            sender.sendMessage("§7JSON: §f" + result.jsonFiles() + " §7| PNG: §f" + result.pngFiles()
                    + " §7| MCmeta: §f" + result.mcmetaFiles());
            sender.sendMessage("§7Modelos: §f" + result.modelFiles() + " §7| Texturas: §f" + result.textureFiles());
            result.findings().forEach(f -> sender.sendMessage("§e• " + f));
            return true;
        }
        sender.sendMessage("§eUso: /hbridge <status|scan [pasta]>");
        return true;
    }

    private String status(boolean present) {
        return present ? "§aEncontrado" : "§cNão encontrado";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("status", "scan");
        return List.of();
    }
}
