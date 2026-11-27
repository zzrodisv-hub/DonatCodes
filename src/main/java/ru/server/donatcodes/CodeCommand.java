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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CodeCommand implements CommandExecutor, TabCompleter {

    private static final List<String> DEFAULT_DONATE_GROUPS = Arrays.asList(
            "dragon", "bull", "tiger", "rabbit", "bunny",
            "dmoder", "dadmin", "downer", "winter", "cobra", "hydra", "donat"
    );

    private final DonatCodes plugin;

    public CodeCommand(DonatCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        boolean isAdmin = sender.hasPermission("donatcodes.admin");

        if (args.length == 0) {
            if (isAdmin) {
                plugin.sendMultilineMessage(sender, "usage-admin");
            } else {
                plugin.sendMessage(sender, "usage-player");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!isAdmin) {
                plugin.sendMessage(sender, "no-permission");
                return true;
            }
            plugin.reloadAll();
            plugin.sendMessage(sender, "reload");
            return true;
        }

        if (args[0].equalsIgnoreCase("create")) {
            if (!isAdmin) {
                plugin.sendMessage(sender, "no-permission");
                return true;
            }

            if (args.length < 4) {
                plugin.sendMultilineMessage(sender, "usage-admin");
                return true;
            }

            String codeName = args[1];
            String type = args[2].toLowerCase();
            String value = args[3].toLowerCase();

            if (!type.equals("riliks") && !type.equals("donate")) {
                plugin.sendMultilineMessage(sender, "usage-admin");
                return true;
            }

            if (type.equals("donate")) {
                List<String> allowedGroups = plugin.getConfig().getStringList("donate-groups");
                if (allowedGroups.isEmpty()) {
                    allowedGroups = DEFAULT_DONATE_GROUPS;
                }
                boolean matches = false;
                for (String group : allowedGroups) {
                    if (group.equalsIgnoreCase(value)) {
                        matches = true;
                        break;
                    }
                }
                if (!matches) {
                    plugin.sendMessage(sender, "invalid-donate");
                    return true;
                }
            }

            if (plugin.getCodesConfig().contains("codes." + codeName)) {
                plugin.sendMessage(sender, "code-exists");
                return true;
            }

            int maxUses = plugin.getConfig().getInt("defaults.max-uses", 1);
            if (args.length >= 5) {
                try {
                    maxUses = Integer.parseInt(args[4]);
                } catch (NumberFormatException ignored) {}
            }

            String path = "codes." + codeName;
            plugin.getCodesConfig().set(path + ".type", type);
            plugin.getCodesConfig().set(path + ".value", value);
            plugin.getCodesConfig().set(path + ".uses-left", maxUses);
            plugin.getCodesConfig().set(path + ".used-by", new ArrayList<String>());
            plugin.saveCodesConfig();

            plugin.sendMessage(sender, "code-created",
                    "%code%", codeName,
                    "%type%", type,
                    "%value%", value
            );
            return true;
        }

        if (args.length == 1) {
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

        if (isAdmin) {
            plugin.sendMultilineMessage(sender, "usage-admin");
        } else {
            plugin.sendMessage(sender, "usage-player");
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        boolean isAdmin = sender.hasPermission("donatcodes.admin");

        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            if (isAdmin) {
                suggestions.add("create");
                suggestions.add("reload");
            }
            if (plugin.getCodesConfig().getConfigurationSection("codes") != null) {
                suggestions.addAll(plugin.getCodesConfig().getConfigurationSection("codes").getKeys(false));
            }
            return filter(suggestions, args[0]);
        }
        if (!isAdmin) return Collections.emptyList();

        if (args.length == 2 && args[0].equalsIgnoreCase("create")) {
            return Collections.singletonList("<название_кода>");
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("create")) {
            return filter(Arrays.asList("riliks", "donate"), args[2]);
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("create")) {
            if (args[2].equalsIgnoreCase("riliks")) {
                return filter(Arrays.asList("100", "500", "1000"), args[3]);
            } else if (args[2].equalsIgnoreCase("donate")) {
                List<String> groups = plugin.getConfig().getStringList("donate-groups");
                if (groups.isEmpty()) {
                    groups = DEFAULT_DONATE_GROUPS;
                }
                return filter(groups, args[3]);
            }
        }
        if (args.length == 5 && args[0].equalsIgnoreCase("create")) {
            return filter(Arrays.asList("1", "5", "10", "100"), args[4]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> list, String input) {
        List<String> result = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase().startsWith(input.toLowerCase())) {
                result.add(s);
            }
        }
        return result;
    }
}
