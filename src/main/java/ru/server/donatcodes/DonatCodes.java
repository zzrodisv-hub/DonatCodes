package ru.server.donatcodes;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public class DonatCodes extends JavaPlugin {

    private File codesFile;
    private FileConfiguration codesConfig;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        createCodesFile();

        CodeCommand codeCmd = new CodeCommand(this);
        if (getCommand("code") != null) {
            getCommand("code").setExecutor(codeCmd);
            getCommand("code").setTabCompleter(codeCmd);
        }

        DonatCodesCommand adminCmd = new DonatCodesCommand(this);
        if (getCommand("donatcodes") != null) {
            getCommand("donatcodes").setExecutor(adminCmd);
            getCommand("donatcodes").setTabCompleter(adminCmd);
        }

        getLogger().info("DonatCodes успешно запущен! Автор: " + getDescription().getAuthors());
    }

    public void createCodesFile() {
        codesFile = new File(getDataFolder(), "codes.yml");
        if (!codesFile.exists()) {
            codesFile.getParentFile().mkdirs();
            saveResource("codes.yml", false);
        }
        codesConfig = YamlConfiguration.loadConfiguration(codesFile);
    }

    public FileConfiguration getCodesConfig() {
        return codesConfig;
    }

    public void saveCodesConfig() {
        try {
            codesConfig.save(codesFile);
        } catch (IOException e) {
            getLogger().severe("Не удалось сохранить codes.yml!");
            e.printStackTrace();
        }
    }

    public void reloadAll() {
        reloadConfig();
        codesConfig = YamlConfiguration.loadConfiguration(codesFile);
    }

    public void sendMessage(org.bukkit.command.CommandSender sender, String configPath, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "");
        String msg = getConfig().getString("messages." + configPath, configPath);
        if (msg == null || msg.isEmpty()) {
            return;
        }

        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                msg = msg.replace(replacements[i], replacements[i + 1]);
            }
        }
        sender.sendMessage(miniMessage.deserialize(prefix + msg));
    }

    public void sendMultilineMessage(org.bukkit.command.CommandSender sender, String configPath, String... replacements) {
        String msg = getConfig().getString("messages." + configPath, configPath);
        if (msg == null || msg.isEmpty()) {
            return;
        }

        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                msg = msg.replace(replacements[i], replacements[i + 1]);
            }
        }
        sender.sendMessage(miniMessage.deserialize(msg));
    }
}
