package ru.server.donatcodes;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CodeCommand implements CommandExecutor, TabCompleter {

    private final DonatCodes plugin;

    public CodeCommand(DonatCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length != 1) {
            plugin.sendMessage(sender, "usage-player");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок!");
            return true;
        }

        String codeName = args[0];
        String path = "codes." + codeName;

        if (!plugin.getCodesConfig().contains(path)) {
            plugin.sendMessage(player, "code-not-found");
            return true;
        }

        int usesLeft = plugin.getCodesConfig().getInt(path + ".uses-left", 0);
        if (usesLeft <= 0) {
            plugin.sendMessage(player, "code-not-found");
            return true;
        }

        List<String> usedBy = plugin.getCodesConfig().getStringList(path + ".used-by");
        if (usedBy.contains(player.getUniqueId().toString())) {
            plugin.sendMessage(player, "already-used");
            return true;
        }

        String type = plugin.getCodesConfig().getString(path + ".type");
        String value = plugin.getCodesConfig().getString(path + ".value");

        List<String> commands = plugin.getConfig().getStringList("rewards." + type);
        for (String cmd : commands) {
            String formattedCmd = cmd
                    .replace("%player%", player.getName())
                    .replace("%value%", value != null ? value : "");
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formattedCmd);
        }

        usedBy.add(player.getUniqueId().toString());
        plugin.getCodesConfig().set(path + ".used-by", usedBy);
        plugin.getCodesConfig().set(path + ".uses-left", usesLeft - 1);
        plugin.saveCodesConfig();

        plugin.sendMessage(player, "redeem-success", "%code%", codeName);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && plugin.getCodesConfig().getConfigurationSection("codes") != null) {
            List<String> codes = new ArrayList<>(plugin.getCodesConfig().getConfigurationSection("codes").getKeys(false));
            List<String> result = new ArrayList<>();
            for (String code : codes) {
                if (code.toLowerCase().startsWith(args[0].toLowerCase())) {
                    result.add(code);
                }
            }
            return result;
        }
        return Collections.emptyList();
    }
}
