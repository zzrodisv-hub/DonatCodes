package ru.server.donatcodes;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class RedeemCommand implements CommandExecutor {

    private final DonatCodes plugin;

    public RedeemCommand(DonatCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок!");
            return true;
        }

        if (args.length != 1) {
            plugin.sendMessage(player, "usage-player");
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
}
