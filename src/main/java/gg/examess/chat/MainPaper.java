package gg.examess.chat;

import gg.examess.chat.commands.ChatsCommand;
import gg.examess.chat.commands.ExaCommand;
import gg.examess.chat.commands.msg.IgnoreCommand;
import gg.examess.chat.commands.msg.MsgCommand;
import gg.examess.chat.commands.msg.ReplyCommand;
import gg.examess.chat.commands.rp.DiceCommand;
import gg.examess.chat.commands.rp.DoCommand;
import gg.examess.chat.commands.rp.TryCommand;
import gg.examess.chat.commands.utils.SetSpawnCommand;
import gg.examess.chat.commands.utils.SpawnCommand;
import gg.examess.chat.listeners.PlayerAdvancementDoneMessage;
import gg.examess.chat.listeners.PlayerChatEvent;
import gg.examess.chat.listeners.PlayerDeathMessage;
import gg.examess.chat.listeners.PlayerJoinEvent;
import gg.examess.chat.listeners.PlayerQuitMessage;
import gg.examess.chat.listeners.idk.PlayerSpamKickEvent;
import gg.examess.chat.managers.AnnouncementManager;
import gg.examess.chat.managers.ChatPreferencesManager;
import gg.examess.chat.managers.ConfigManager;
import gg.examess.chat.managers.DiscordManager;
import gg.examess.chat.managers.IgnoreManager;
import gg.examess.chat.managers.LuckPermsManager;
import gg.examess.chat.managers.VanishManager;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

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

        registerCommands(chatsCmd);
    }

    @Override
    public void onDisable() {
        AnnouncementManager.getInstance().cancelAll();
    }

    private void registerCommands(ChatsCommand chatsCmd) {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();

            commands.register("msg", "msg", List.of("w", "tell"), new MsgCommand());
            commands.register("reply", "reply", List.of("r"), new ReplyCommand());
            commands.register("do", "do", List.of("me"), new DoCommand());
            commands.register("try", "try", new TryCommand());
            commands.register("dice", "dice", List.of("roll"), new DiceCommand());
            commands.register("ignore", "ignore", List.of("bl", "blacklist"), new IgnoreCommand());
            commands.register("chats", "chats", chatsCmd);
            commands.register("spawn", "spawn", new SpawnCommand());
            commands.register("setspawn", "setspawn", new SetSpawnCommand());
            commands.register("exachat", "exachat", new ExaCommand());
        });
    }
}
