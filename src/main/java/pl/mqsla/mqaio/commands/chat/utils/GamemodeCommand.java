package pl.mqsla.mqaio.commands.chat.utils;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;

import java.util.List;
import java.util.stream.Collectors;

public class GamemodeCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final List<String> MODES = List.of(
            "survival", "creative", "adventure", "spectator", "0", "1", "2", "3"
    );

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.gamemodeConsoleError()));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(MM.deserialize(cfg.gamemodeInfo()));
            return true;
        }

        GameMode mode = parseGameMode(args[0]);
        if (mode == null) {
            player.sendMessage(MM.deserialize(cfg.gamemodeInvalidMode()));
            return true;
        }

        String modePerm = getPermission(mode);
        String modeName = cfg.gamemodeName(getModeKey(mode));

        if (args.length == 1) {
            if (!player.hasPermission(modePerm)) {
                player.sendMessage(MM.deserialize(cfg.gamemodeNoPermission(),
                        Placeholder.parsed("mode", modeName)));
                return true;
            }
            player.setGameMode(mode);
            player.sendMessage(MM.deserialize(cfg.gamemodeSuccessSelf(),
                    Placeholder.parsed("mode", modeName)));
            sendLogSelf(cfg, player, player.getName(), modeName);
            return true;
        }

        if (!player.hasPermission("mqaio.gamemode.other")) {
            player.sendMessage(MM.deserialize(cfg.gamemodeNoPermissionOther()));
            return true;
        }

        if (!player.hasPermission(modePerm)) {
            player.sendMessage(MM.deserialize(cfg.gamemodeNoPermission(),
                    Placeholder.parsed("mode", modeName)));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            player.sendMessage(MM.deserialize(cfg.gamemodePlayerNotFound(),
                    Placeholder.parsed("player", args[1])));
            return true;
        }

        target.setGameMode(mode);
        player.sendMessage(MM.deserialize(cfg.gamemodeSuccessOther(),
                Placeholder.parsed("player", target.getName()),
                Placeholder.parsed("mode", modeName)));
        if (!target.equals(player)) {
            target.sendMessage(MM.deserialize(cfg.gamemodeSuccessTarget(),
                    Placeholder.parsed("executor", player.getName()),
                    Placeholder.parsed("mode", modeName)));
        }
        sendLogOther(cfg, player, target.getName(), player.getName(), modeName);
        return true;
    }

    private void sendLogSelf(MainConfig cfg, Player executor, String executorName, String mode) {
        String format = cfg.gamemodeLogSelf();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.hasPermission("mqaio.gamemode.log")) continue;
            if (p.equals(executor)) continue;
            p.sendMessage(MM.deserialize(format,
                    Placeholder.parsed("executor", executorName),
                    Placeholder.parsed("mode", mode)));
        }
    }

    private void sendLogOther(MainConfig cfg, Player executor, String targetName, String executorName, String mode) {
        String format = cfg.gamemodeLogOther();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.hasPermission("mqaio.gamemode.log")) continue;
            if (p.equals(executor)) continue;
            p.sendMessage(MM.deserialize(format,
                    Placeholder.parsed("executor", executorName),
                    Placeholder.parsed("player", targetName),
                    Placeholder.parsed("mode", mode)));
        }
    }

    private GameMode parseGameMode(String input) {
        return switch (input.toLowerCase()) {
            case "0", "survival", "s" -> GameMode.SURVIVAL;
            case "1", "creative", "c" -> GameMode.CREATIVE;
            case "2", "adventure", "a" -> GameMode.ADVENTURE;
            case "3", "spectator", "sp" -> GameMode.SPECTATOR;
            default -> null;
        };
    }

    private String getPermission(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> "mqaio.gamemode.survival";
            case CREATIVE -> "mqaio.gamemode.creative";
            case ADVENTURE -> "mqaio.gamemode.adventure";
            case SPECTATOR -> "mqaio.gamemode.spectator";
        };
    }

    private String getModeKey(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> "survival";
            case CREATIVE -> "creative";
            case ADVENTURE -> "adventure";
            case SPECTATOR -> "spectator";
        };
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            return MODES.stream()
                    .filter(m -> m.startsWith(input))
                    .collect(Collectors.toList());
        }
        if (args.length == 2) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}