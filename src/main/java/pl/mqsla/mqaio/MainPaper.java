package pl.mqsla.mqaio;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import pl.mqsla.mqaio.commands.chat.MqaioCommand;
import pl.mqsla.mqaio.commands.chat.ChatsCommand;
import pl.mqsla.mqaio.commands.chat.msg.IgnoreCommand;
import pl.mqsla.mqaio.commands.chat.msg.MsgCommand;
import pl.mqsla.mqaio.commands.chat.msg.ReplyCommand;

import pl.mqsla.mqaio.commands.chat.sponsor.HatCommand;

import pl.mqsla.mqaio.commands.chat.utils.WorldTPCommand;
import pl.mqsla.mqaio.commands.chat.utils.SetSpawnCommand;
import pl.mqsla.mqaio.commands.chat.utils.SpawnCommand;

import pl.mqsla.mqaio.commands.chat.rp.DiceCommand;
import pl.mqsla.mqaio.commands.chat.rp.DoCommand;
import pl.mqsla.mqaio.commands.chat.rp.TryCommand;

import pl.mqsla.mqaio.commands.chat.utils.tp.TpCommand;
import pl.mqsla.mqaio.commands.chat.utils.tp.TpHereCommand;
import pl.mqsla.mqaio.commands.chat.utils.tp.TpOfflineCommand;
import pl.mqsla.mqaio.commands.chat.utils.tp.TpToggleCommand;
import pl.mqsla.mqaio.commands.chat.utils.GamemodeCommand;

import pl.mqsla.mqaio.listeners.filter.AnvilFilterListener;
import pl.mqsla.mqaio.listeners.PlayerChatEvent;
import pl.mqsla.mqaio.listeners.PlayerJoinEvent;
import pl.mqsla.mqaio.listeners.idk.PlayerSpamKickEvent;
import pl.mqsla.mqaio.listeners.PlayerQuitMessage;
import pl.mqsla.mqaio.listeners.filter.SignFilterListener;
import pl.mqsla.mqaio.listeners.utils.tp.TpListener;

import pl.mqsla.mqaio.listeners.idk.OnPetRightClickListener;
import pl.mqsla.mqaio.listeners.idk.OnPlayerRightClickListener;

import pl.mqsla.mqaio.managers.AnnouncementManager;
import pl.mqsla.mqaio.managers.ChatPreferencesManager;
import pl.mqsla.mqaio.managers.ConfigManager;
import pl.mqsla.mqaio.managers.DiscordManager;
import pl.mqsla.mqaio.managers.FilterManager;
import pl.mqsla.mqaio.managers.IgnoreManager;
import pl.mqsla.mqaio.managers.LuckPermsManager;
import pl.mqsla.mqaio.managers.PluginManager;
import pl.mqsla.mqaio.managers.TpToggleManager;
import pl.mqsla.mqaio.managers.VanishManager;

import java.util.Objects;

public final class MainPaper extends JavaPlugin {

    public static MainPaper plugin;

    @Override
    public void onEnable() {
        plugin = this;

        ConfigManager.init(this);
        MainConfig.init(this);

        MainConfig cfg = MainConfig.getInstance();

        IgnoreManager.init(this);
        ChatPreferencesManager.init(this);
        TpToggleManager.init(this);

        PluginManager.getInstance().initialize();
        LuckPermsManager.getInstance();
        DiscordManager.init(this);
        FilterManager.getInstance();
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
        getServer().getPluginManager().registerEvents(new AnvilFilterListener(), this);
        getServer().getPluginManager().registerEvents(new SignFilterListener(), this);
        getServer().getPluginManager().registerEvents(new OnPlayerRightClickListener(), this);
        getServer().getPluginManager().registerEvents(new OnPetRightClickListener(), this);
        getServer().getPluginManager().registerEvents(chatsCmd, this);

        if (cfg.playerKickEnabled()) {
            getServer().getPluginManager().registerEvents(new PlayerSpamKickEvent(), this);
        }

        if (cfg.tpModuleEnabled()) {
            getServer().getPluginManager().registerEvents(new TpListener(), this);
        }

//        getServer().getPluginManager().registerEvents(new PlayerDeathMessage(), this);
//        getServer().getPluginManager().registerEvents(new PlayerAdvancementDoneMessage(), this);

        if (cfg.msgModuleEnabled()) {
            reg("msg", new MsgCommand());
            reg("reply", new ReplyCommand());
        }

        if (cfg.ignoreModuleEnabled()) {
            IgnoreCommand ignoreCmd = new IgnoreCommand();
            reg("ignore", ignoreCmd, ignoreCmd);
        }

        if (cfg.doEnabled()) {
            reg("do", new DoCommand());
        }

        if (cfg.tryEnabled()) {
            reg("try", new TryCommand());
        }

        if (cfg.diceEnabled()) {
            DiceCommand diceCmd = new DiceCommand();
            reg("dice", diceCmd, diceCmd);
        }

        if (cfg.sponsorHatEnabled()) {
            reg("hat", new HatCommand());
        }

        reg("chats", chatsCmd);

        if (cfg.setSpawnEnabled()) {
            reg("setspawn", new SetSpawnCommand());
        }

        if (cfg.spawnEnabled()) {
            SpawnCommand spawnCmd = new SpawnCommand();
            reg("spawn", spawnCmd, spawnCmd);
        }

        if (cfg.worldTpEnabled()) {
            WorldTPCommand worldTPCmd = new WorldTPCommand();
            reg("world", worldTPCmd, worldTPCmd);
        }

        if (cfg.gamemodeEnabled()) {
            GamemodeCommand gamemodeCmd = new GamemodeCommand();
            reg("gamemode", gamemodeCmd, gamemodeCmd);
        }

        if (cfg.tpModuleEnabled()) {
            reg("tptoggle", new TpToggleCommand());

            TpCommand tpCmd = new TpCommand();
            reg("tp", tpCmd, tpCmd);

            TpHereCommand tpHereCmd = new TpHereCommand();
            reg("tphere", tpHereCmd, tpHereCmd);

            TpOfflineCommand tpoCmd = new TpOfflineCommand();
            reg("tpo", tpoCmd, tpoCmd);
        }

        MqaioCommand mqaioCmd = new MqaioCommand();
        reg("mqaio", mqaioCmd, mqaioCmd);

        getLogger().info("Плагин успешно запущен.");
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
