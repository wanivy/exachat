package pl.mqsla.mqaio.commands.chat.utils.tp;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import pl.mqsla.mqaio.MainConfig;
import pl.mqsla.mqaio.managers.TpToggleManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class TpCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final List<String> SELECTORS = List.of("@a", "@r", "@p", "@s", "@e");

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        MainConfig cfg = MainConfig.getInstance();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize(cfg.tpConsoleError()));
            return true;
        }

        if (!player.hasPermission("mqaio.tp")) {
            player.sendMessage(MM.deserialize(cfg.tpNoPermission()));
            return true;
        }

        if (args.length == 1) {
            List<Player> targets = resolveTargets(args[0], player);
            if (targets.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.tpPlayerNotFound(),
                        Placeholder.parsed("player", args[0])));
                return true;
            }
            Player target = targets.getFirst();
            if (!player.hasPermission("mqaio.tptoggle.bypass") && TpToggleManager.getInstance().isTpDisabled(target.getUniqueId())) {
                player.sendMessage(MM.deserialize(cfg.tpToggleDenied(),
                        Placeholder.parsed("player", target.getName())));
                return true;
            }
            player.teleport(target.getLocation());
            player.sendMessage(MM.deserialize(cfg.tpToPlayer(),
                    Placeholder.parsed("player", target.getName())));
            sendLog(player, cfg.tpLogToPlayer(),
                    Placeholder.parsed("executor", player.getName()),
                    Placeholder.parsed("player", target.getName()));
            return true;
        }

        if (args.length == 2) {
            List<Player> fromList = resolveTargets(args[0], player);
            List<Player> toList = resolveTargets(args[1], player);

            if (fromList.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.tpPlayerNotFound(),
                        Placeholder.parsed("player", args[0])));
                return true;
            }
            if (toList.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.tpPlayerNotFound(),
                        Placeholder.parsed("player", args[1])));
                return true;
            }

            Player to = toList.getFirst();
            if (!player.hasPermission("mqaio.tptoggle.bypass") && TpToggleManager.getInstance().isTpDisabled(to.getUniqueId())) {
                player.sendMessage(MM.deserialize(cfg.tpToggleDenied(),
                        Placeholder.parsed("player", to.getName())));
                return true;
            }

            for (Player from : fromList) {
                from.teleport(to.getLocation());
                player.sendMessage(MM.deserialize(cfg.tpPlayerToPlayer(),
                        Placeholder.parsed("from", from.getName()),
                        Placeholder.parsed("to", to.getName())));
                sendLog(player, cfg.tpLogPlayerToPlayer(),
                        Placeholder.parsed("executor", player.getName()),
                        Placeholder.parsed("from", from.getName()),
                        Placeholder.parsed("to", to.getName()));
            }
            return true;
        }

        if (args.length == 3) {
            try {
                double x = parseCoord(args[0], player.getLocation().getX());
                double y = parseCoord(args[1], player.getLocation().getY());
                double z = parseCoord(args[2], player.getLocation().getZ());
                player.teleport(new Location(player.getWorld(), x, y, z,
                        player.getLocation().getYaw(), player.getLocation().getPitch()));
                player.sendMessage(MM.deserialize(cfg.tpToCoords(),
                        Placeholder.parsed("x", format(x)),
                        Placeholder.parsed("y", format(y)),
                        Placeholder.parsed("z", format(z))));
                sendLog(player, cfg.tpLogToCoords(),
                        Placeholder.parsed("executor", player.getName()),
                        Placeholder.parsed("x", format(x)),
                        Placeholder.parsed("y", format(y)),
                        Placeholder.parsed("z", format(z)));
            } catch (NumberFormatException e) {
                player.sendMessage(MM.deserialize(cfg.tpInvalidCoords()));
            }
            return true;
        }

        if (args.length == 4) {
            List<Player> fromList = resolveTargets(args[0], player);
            if (fromList.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.tpPlayerNotFound(),
                        Placeholder.parsed("player", args[0])));
                return true;
            }
            try {
                Player ref = fromList.getFirst();
                double x = parseCoord(args[1], ref.getLocation().getX());
                double y = parseCoord(args[2], ref.getLocation().getY());
                double z = parseCoord(args[3], ref.getLocation().getZ());
                for (Player from : fromList) {
                    from.teleport(new Location(from.getWorld(), x, y, z,
                            from.getLocation().getYaw(), from.getLocation().getPitch()));
                    player.sendMessage(MM.deserialize(cfg.tpPlayerToCoords(),
                            Placeholder.parsed("player", from.getName()),
                            Placeholder.parsed("x", format(x)),
                            Placeholder.parsed("y", format(y)),
                            Placeholder.parsed("z", format(z))));
                    sendLog(player, cfg.tpLogPlayerToCoords(),
                            Placeholder.parsed("executor", player.getName()),
                            Placeholder.parsed("player", from.getName()),
                            Placeholder.parsed("x", format(x)),
                            Placeholder.parsed("y", format(y)),
                            Placeholder.parsed("z", format(z)));
                }
            } catch (NumberFormatException e) {
                player.sendMessage(MM.deserialize(cfg.tpInvalidCoords()));
            }
            return true;
        }

        if (args.length == 5) {
            try {
                double x = parseCoord(args[0], player.getLocation().getX());
                double y = parseCoord(args[1], player.getLocation().getY());
                double z = parseCoord(args[2], player.getLocation().getZ());
                float yaw = Float.parseFloat(args[3]);
                float pitch = Float.parseFloat(args[4]);
                player.teleport(new Location(player.getWorld(), x, y, z, yaw, pitch));
                player.sendMessage(MM.deserialize(cfg.tpToCoords(),
                        Placeholder.parsed("x", format(x)),
                        Placeholder.parsed("y", format(y)),
                        Placeholder.parsed("z", format(z))));
                sendLog(player, cfg.tpLogToCoords(),
                        Placeholder.parsed("executor", player.getName()),
                        Placeholder.parsed("x", format(x)),
                        Placeholder.parsed("y", format(y)),
                        Placeholder.parsed("z", format(z)));
            } catch (NumberFormatException e) {
                player.sendMessage(MM.deserialize(cfg.tpInvalidCoords()));
            }
            return true;
        }

        if (args.length == 6) {
            List<Player> fromList = resolveTargets(args[0], player);
            if (fromList.isEmpty()) {
                player.sendMessage(MM.deserialize(cfg.tpPlayerNotFound(),
                        Placeholder.parsed("player", args[0])));
                return true;
            }
            try {
                float yaw = Float.parseFloat(args[4]);
                float pitch = Float.parseFloat(args[5]);
                Player ref = fromList.getFirst();
                double x = parseCoord(args[1], ref.getLocation().getX());
                double y = parseCoord(args[2], ref.getLocation().getY());
                double z = parseCoord(args[3], ref.getLocation().getZ());
                for (Player from : fromList) {
                    from.teleport(new Location(from.getWorld(), x, y, z, yaw, pitch));
                    player.sendMessage(MM.deserialize(cfg.tpPlayerToCoords(),
                            Placeholder.parsed("player", from.getName()),
                            Placeholder.parsed("x", format(x)),
                            Placeholder.parsed("y", format(y)),
                            Placeholder.parsed("z", format(z))));
                    sendLog(player, cfg.tpLogPlayerToCoords(),
                            Placeholder.parsed("executor", player.getName()),
                            Placeholder.parsed("player", from.getName()),
                            Placeholder.parsed("x", format(x)),
                            Placeholder.parsed("y", format(y)),
                            Placeholder.parsed("z", format(z)));
                }
            } catch (NumberFormatException e) {
                player.sendMessage(MM.deserialize(cfg.tpInvalidCoords()));
            }
            return true;
        }

        player.sendMessage(MM.deserialize(cfg.tpInfo()));
        return true;
    }

    private List<Player> resolveTargets(String arg, Player executor) {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        return switch (arg.toLowerCase()) {
            case "@a", "@e" -> new ArrayList<>(online);
            case "@r" -> {
                var filtered = online.stream().filter(p -> !p.equals(executor)).toList();
                yield filtered.isEmpty() ? List.of() : List.of(filtered.get((int) (Math.random() * filtered.size())));
            }
            case "@p" -> online.stream()
                    .filter(p -> !p.equals(executor) && p.getWorld().equals(executor.getWorld()))
                    .min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(executor.getLocation())))
                    .map(List::of)
                    .orElse(List.of());
            case "@s" -> List.of(executor);
            default -> Optional.ofNullable(Bukkit.getPlayerExact(arg)).map(List::of).orElse(List.of());
        };
    }

    static void sendLog(Player executor, String format, TagResolver... resolvers) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.equals(executor)) continue;
            if (p.hasPermission("mqaio.tp.log")) {
                p.sendMessage(MM.deserialize(format, resolvers));
            }
        }
    }

    private double parseCoord(String arg, double current) {
        if (arg.startsWith("~")) {
            double offset = arg.length() > 1 ? Double.parseDouble(arg.substring(1)) : 0;
            return current + offset;
        }
        return Double.parseDouble(arg);
    }

    private String format(double v) {
        return v == Math.floor(v) ? String.valueOf((int) v) : String.format("%.2f", v);
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1 || args.length == 2) {
            String input = args[args.length - 1].toLowerCase();
            List<String> result = new ArrayList<>();
            SELECTORS.stream().filter(s -> s.startsWith(input)).forEach(result::add);
            Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(input))
                    .forEach(result::add);
            return result;
        }
        return List.of();
    }
}