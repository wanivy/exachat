package pl.mqsla.mqaio.chat;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import pl.mqsla.mqaio.chat.commands.*;
import pl.mqsla.mqaio.chat.commands.msg.*;
import pl.mqsla.mqaio.chat.commands.rp.*;
import pl.mqsla.mqaio.chat.commands.utils.*;
import pl.mqsla.mqaio.chat.listeners.*;
import pl.mqsla.mqaio.chat.listeners.idk.PlayerSpamKickEvent;
import pl.mqsla.mqaio.chat.managers.*;

import java.util.Objects;

public final class MainPaper extends JavaPlugin {

    public static MainPaper plugin;

    @Override
    public void onEnable() {
        plugin = this;

        ConfigManager.init(this);
        MainConfig.init(this);

        IgnoreManager.init(this);
        ChatPreferencesManager.init(this);

        LuckPermsManager.getInstance();
        DiscordManager.init(this);
        VanishManager.getInstance();
        AnnouncementManager.getInstance().start(this);

        boolean placeholderApiEnabled = getServer().getPluginManager().getPlugin("PlaceholderAPI") != null;
        if (placeholderApiEnabled) {
            getLogger().info("PlaceholderAPI найден и будет использоваться.");
        } else {
            getLogger().warning("PlaceholderAPI не найден. Плейсхолдер не будет работать.");
        }

        ChatsCommand chatsCmd = new ChatsCommand();
        getServer().getPluginManager().registerEvents(new PlayerChatEvent(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinEvent(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitMessage(), this);
        getServer().getPluginManager().registerEvents(chatsCmd, this);

        MainConfig cfg = MainConfig.getInstance();
        if (cfg.playerKickEnabled()) {
            getServer().getPluginManager().registerEvents(new PlayerSpamKickEvent(), this);
        }

        getServer().getPluginManager().registerEvents(new PlayerDeathMessage(), this);
        getServer().getPluginManager().registerEvents(new PlayerAdvancementDoneMessage(), this);

        reg("msg", new MsgCommand());
        reg("reply", new ReplyCommand());

        IgnoreCommand ignoreCmd = new IgnoreCommand();
        reg("ignore", ignoreCmd, ignoreCmd);

        reg("do", new DoCommand());
        reg("try", new TryCommand());

        DiceCommand diceCmd = new DiceCommand();
        reg("dice", diceCmd, diceCmd);

        reg("setspawn", new SetSpawnCommand());

        SpawnCommand spawnCmd = new SpawnCommand();
        reg("spawn", spawnCmd, spawnCmd);

        MqaioCommand mqaioCmd = new MqaioCommand();
        reg("mqaio", mqaioCmd, mqaioCmd);
    }

    @Override
    public void onDisable() {
        AnnouncementManager.getInstance().cancelAll();
        getLogger().info("Плагин успешно остановлен.");
    }

    private void reg(String name, CommandExecutor executor) {
        PluginCommand cmd = Objects.requireNonNull(getCommand(name), "Команда не зарегистрирована в plugin.yml: " + name);
        cmd.setExecutor(executor);
    }

    private void reg(String name, CommandExecutor executor, TabCompleter completer) {
        PluginCommand cmd = Objects.requireNonNull(getCommand(name), "Команда не зарегистрирована в plugin.yml: " + name);
        cmd.setExecutor(executor);
        cmd.setTabCompleter(completer);
    }
}
