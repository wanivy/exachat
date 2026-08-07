package gg.examess.chat;

import gg.examess.chat.commands.ChatsCommand;
import gg.examess.chat.commands.ExaCommand;
import gg.examess.chat.commands.msg.IgnoreCommand;
import gg.examess.chat.commands.msg.MsgCommand;
import gg.examess.chat.commands.msg.ReplyCommand;
import gg.examess.chat.commands.rp.DiceCommand;
import gg.examess.chat.commands.rp.DoCommand;
import gg.examess.chat.commands.rp.TryCommand;
import gg.examess.chat.commands.utils.PluginsCommand;
import gg.examess.chat.commands.utils.SetSpawnCommand;
import gg.examess.chat.commands.utils.SpawnCommand;
import gg.examess.chat.listeners.PlayerAdvancementDoneMessage;
import gg.examess.chat.listeners.PlayerChatEvent;
import gg.examess.chat.listeners.PlayerDeathMessage;
import gg.examess.chat.listeners.PlayerJoinListener;
import gg.examess.chat.listeners.PlayerQuitMessage;
import gg.examess.chat.listeners.idk.PlayerSpamKickEvent;
import gg.examess.chat.managers.*;
import gg.examess.chat.managers.ext.apis.*;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class MainPaper extends JavaPlugin {

    public static MainPaper plugin;
    public static boolean placeholderApiEnabled;
    private final ChatsCommand chatsCommand = new ChatsCommand();
    private NickAPIOptional nickAPIOptional;

    @Override
    public void onEnable() {
        plugin = this;

        ConfigManager.init(this);
        MainConfig.init(this);

        IgnoreManager.init(this);
        ChatPreferencesManager.init(this);
        LayoutTranslator.init();

        LuckPermsManager.getInstance();
        DiscordManager.init(this);
        VanishStaffManager.getInstance();
        AnnouncementManager.getInstance().start(this);
        LayoutTranslator.init();


        this.nickAPIOptional = new NickAPIOptional();

        placeholderApiEnabled = getServer().getPluginManager().getPlugin("PlaceholderAPI") != null;
        if (placeholderApiEnabled) {
            getLogger().info("PlaceholderAPI найден и будет использоваться.");
        } else {
            getLogger().warning("PlaceholderAPI не найден. Плейсхолдер не будет работать.");
        }


        registerCommands();
        registerListeners();
    }

    @Override
    public void onDisable() {
        AnnouncementManager.getInstance().cancelAll();
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();

            commands.register(new MsgCommand(this).build(), "Команда ЛС", List.of("w", "tell"));
            commands.register(new ReplyCommand(this).build(), "Команда ответа", List.of("r"));
            commands.register(new IgnoreCommand().build(), "Игнор команда", List.of("bl", "blacklist"));
            commands.register(new DoCommand(this).build(), "Ду команда", List.of("me"));
            commands.register(new TryCommand(this).build(), "Трай команда");
            commands.register(new DiceCommand(this).build(), "Кубик команда", List.of("roll"));
            commands.register(new SpawnCommand().build(), "Команда спавна");
            commands.register(new SetSpawnCommand().build(), "Установить спавн команда");
            commands.register(new ExaCommand().build(), "Перезагрузить команда");
            commands.register(chatsCommand.build(), "Настройки команда");
            commands.register(new PluginsCommand().build(), "Плагин команда", List.of("pl"));
            commands.register(new PluginsCommand().buildalias(), "Босс это точно сработает");
        });
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();

        pm.registerEvents(new PlayerChatEvent(this), this);
        pm.registerEvents(new PlayerJoinListener(this), this);
        pm.registerEvents(new PlayerQuitMessage(this), this);
        pm.registerEvents(chatsCommand, this);

        if (MainConfig.getInstance().playerKickEnabled()) {
            pm.registerEvents(new PlayerSpamKickEvent(), this);
        }

        if (getServer().getPluginManager().getPlugin("BetterChatBubbles") != null) {
            pm.registerEvents(new BetterChatBubblesManager(), this);
            getLogger().info("BetterChatBubbes найден");
        } else {
            getLogger().warning("BetterChatBubbles не найден");
        }

        pm.registerEvents(new PlayerDeathMessage(this), this);
        pm.registerEvents(new PlayerAdvancementDoneMessage(this), this);
    }

    public boolean isPlaceholderApiEnabled() {
        return placeholderApiEnabled;
    }

    public NickAPIOptional getNickAPIOptional() {
        return this.nickAPIOptional;
    }
}
