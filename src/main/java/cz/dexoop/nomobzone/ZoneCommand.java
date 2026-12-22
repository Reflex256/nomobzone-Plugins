package cz.dexoop.nomobzone;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** /nomob <pos1|pos2|create|remove|list|info|here|clear|reload> */
public final class ZoneCommand implements CommandExecutor, TabCompleter {

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final List<String> SUBS =
            List.of("pos1", "pos2", "create", "remove", "list", "info", "here", "clear", "reload", "help");

    private final NoMobZonePlugin plugin;

    public ZoneCommand(NoMobZonePlugin plugin) {
        this.plugin = plugin;
    }

    private void msg(CommandSender to, String miniMessage) {
        to.sendMessage(MiniMessage.miniMessage().deserialize(plugin.prefix() + miniMessage));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            help(sender, label);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "pos1" -> setPos(sender, true);
            case "pos2" -> setPos(sender, false);
            case "create" -> create(sender, label, args);
            case "remove", "delete" -> remove(sender, args);
            case "list" -> list(sender);
            case "info" -> info(sender, args);
            case "here" -> here(sender);
            case "clear" -> clear(sender, args);
            case "reload" -> {
                plugin.reload();
                msg(sender, "<green>Načteno znovu. Zón: <white>" + plugin.zones().all().size());
            }
            default -> help(sender, label);
        }
        return true;
    }

    private void help(CommandSender s, String label) {
        msg(s, "<gray>Zóny, kde se nespawnují zombie, skeletoni, creepeři a pavouci:");
        s.sendMessage(MiniMessage.miniMessage().deserialize(
                "<yellow>/" + label + " pos1 <gray>/ <yellow>pos2 <gray>- označ dva rohy tam, kde stojíš\n"
                        + "<yellow>/" + label + " create <jméno> <gray>- vytvoří zónu z pos1 a pos2 (celá výška)\n"
                        + "<yellow>/" + label + " create <jméno> <x1> <z1> <x2> <z2> <gray>- zónu zadáš 4 souřadnicemi\n"
                        + "<yellow>/" + label + " remove <jméno> <gray>- smaže zónu\n"
                        + "<yellow>/" + label + " list <gray>/ <yellow>info <jméno> <gray>/ <yellow>here\n"
                        + "<yellow>/" + label + " clear <jméno> <gray>- smaže nepřátele, kteří v zóně už jsou\n"
                        + "<yellow>/" + label + " reload"));
    }

    private void setPos(CommandSender sender, boolean first) {
        if (!(sender instanceof Player p)) {
            msg(sender, "<red>Tohle může jen hráč.");
            return;
        }
        Location loc = p.getLocation().getBlock().getLocation();
        if (first) {
            plugin.zones().setPos1(p.getUniqueId(), loc);
        } else {
            plugin.zones().setPos2(p.getUniqueId(), loc);
        }
        msg(p, "<green>Bod " + (first ? "1" : "2") + " nastaven: <white>"
                + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ());
    }

    private void create(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            msg(sender, "<red>Zónu vytváří hráč (stojí ve svém světě).");
            return;
        }
        if (args.length < 2 || !NAME.matcher(args[1]).matches()) {
            msg(p, "<red>Zadej jméno (písmena, čísla, _ a -): <yellow>/" + label + " create <jméno>");
            return;
        }
        String name = args[1];
        if (plugin.zones().get(name) != null) {
            msg(p, "<red>Zóna <white>" + name + "<red> už existuje.");
            return;
        }

        World world = p.getWorld();
        int x1, z1, x2, z2;
        if (args.length >= 6) {
            try {
                x1 = parse(args[2]);
                z1 = parse(args[3]);
                x2 = parse(args[4]);
                z2 = parse(args[5]);
            } catch (NumberFormatException e) {
                msg(p, "<red>Souřadnice musí být čísla: <yellow>/" + label + " create <jméno> <x1> <z1> <x2> <z2>");
                return;
            }
        } else {
            Location a = plugin.zones().pos1(p.getUniqueId());
            Location b = plugin.zones().pos2(p.getUniqueId());
            if (a == null || b == null) {
                msg(p, "<red>Nejdřív nastav <yellow>/" + label + " pos1<red> a <yellow>pos2<red>, "
                        + "nebo zadej 4 souřadnice: <yellow>/" + label + " create <jméno> <x1> <z1> <x2> <z2>");
                return;
            }
            if (!a.getWorld().equals(b.getWorld())) {
                msg(p, "<red>Oba body musí být ve stejném světě.");
                return;
            }
            world = a.getWorld();
            x1 = a.getBlockX();
            z1 = a.getBlockZ();
            x2 = b.getBlockX();
            z2 = b.getBlockZ();
        }

        Zone zone = new Zone(name, world.getName(),
                Math.min(x1, x2), Math.max(x1, x2),
                world.getMinHeight(), world.getMaxHeight() - 1,
                Math.min(z1, z2), Math.max(z1, z2));
        plugin.zones().add(zone);
        msg(p, "<green>Zóna <white>" + name + "<green> vytvořena: <white>" + zone.sizeX() + "×" + zone.sizeZ()
                + " <gray>(" + zone.minX() + "," + zone.minZ() + " → " + zone.maxX() + "," + zone.maxZ() + ")");

        if (plugin.removeExistingOnCreate()) {
            int removed = plugin.clearZone(zone);
            if (removed > 0) {
                msg(p, "<gray>Odstraněno nepřátel, kteří tam už byli: <white>" + removed);
            }
        }
    }

    private static int parse(String s) {
        return (int) Math.floor(Double.parseDouble(s));
    }

    private void remove(CommandSender sender, String[] args) {
        if (args.length < 2) {
            msg(sender, "<red>Zadej jméno zóny.");
            return;
        }
        if (plugin.zones().remove(args[1])) {
            msg(sender, "<green>Zóna <white>" + args[1] + "<green> smazána.");
        } else {
            msg(sender, "<red>Zóna <white>" + args[1] + "<red> neexistuje.");
        }
    }

    private void list(CommandSender sender) {
        if (plugin.zones().all().isEmpty()) {
            msg(sender, "<gray>Zatím žádné zóny.");
            return;
        }
        msg(sender, "<gray>Zóny (" + plugin.zones().all().size() + "):");
        for (Zone z : plugin.zones().all()) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "<yellow>" + z.name() + " <gray>- " + z.world() + " <white>" + z.minX() + "," + z.minZ()
                            + " <gray>→ <white>" + z.maxX() + "," + z.maxZ()));
        }
    }

    private void info(CommandSender sender, String[] args) {
        Zone z = args.length >= 2 ? plugin.zones().get(args[1]) : null;
        if (z == null) {
            msg(sender, "<red>Zóna nenalezena.");
            return;
        }
        msg(sender, "<yellow>" + z.name() + "<gray>, svět <white>" + z.world() + "<gray>, X <white>" + z.minX()
                + "…" + z.maxX() + "<gray>, Z <white>" + z.minZ() + "…" + z.maxZ()
                + "<gray>, Y <white>" + z.minY() + "…" + z.maxY());
    }

    private void here(CommandSender sender) {
        if (!(sender instanceof Player p)) {
            msg(sender, "<red>Tohle může jen hráč.");
            return;
        }
        Zone z = plugin.zones().at(p.getLocation());
        msg(p, z == null ? "<gray>Tady žádná zóna není." : "<green>Stojíš v zóně <white>" + z.name());
    }

    private void clear(CommandSender sender, String[] args) {
        Zone z = args.length >= 2 ? plugin.zones().get(args[1]) : null;
        if (z == null) {
            msg(sender, "<red>Zóna nenalezena.");
            return;
        }
        msg(sender, "<green>Odstraněno nepřátel: <white>" + plugin.clearZone(z));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String s : SUBS) {
                if (s.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    out.add(s);
                }
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("remove") || sub.equals("delete") || sub.equals("info") || sub.equals("clear")) {
                for (Zone z : plugin.zones().all()) {
                    if (z.name().toLowerCase().startsWith(args[1].toLowerCase())) {
                        out.add(z.name());
                    }
                }
            }
        }
        return out;
    }
}
