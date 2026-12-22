package cz.dexoop.nomobzone;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Drzi vsechny zony a vybrane body hracu (pos1 / pos2). */
public final class ZoneManager {

    private final NoMobZonePlugin plugin;
    private final File file;
    private final Map<String, Zone> zones = new LinkedHashMap<>(); // klic = maly pismena
    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();

    public ZoneManager(NoMobZonePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "zones.yml");
    }

    public void load() {
        zones.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("zones");
        if (root == null) {
            return;
        }
        for (String name : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(name);
            if (s == null) {
                continue;
            }
            Zone z = new Zone(name, s.getString("world", "world"),
                    s.getInt("min-x"), s.getInt("max-x"),
                    s.getInt("min-y"), s.getInt("max-y"),
                    s.getInt("min-z"), s.getInt("max-z"));
            zones.put(name.toLowerCase(), z);
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Zone z : zones.values()) {
            String p = "zones." + z.name() + ".";
            yaml.set(p + "world", z.world());
            yaml.set(p + "min-x", z.minX());
            yaml.set(p + "max-x", z.maxX());
            yaml.set(p + "min-y", z.minY());
            yaml.set(p + "max-y", z.maxY());
            yaml.set(p + "min-z", z.minZ());
            yaml.set(p + "max-z", z.maxZ());
        }
        try {
            plugin.getDataFolder().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Nepodarilo se ulozit zones.yml: " + e.getMessage());
        }
    }

    public Collection<Zone> all() {
        return zones.values();
    }

    public Zone get(String name) {
        return zones.get(name.toLowerCase());
    }

    public void add(Zone zone) {
        zones.put(zone.name().toLowerCase(), zone);
        save();
    }

    public boolean remove(String name) {
        boolean removed = zones.remove(name.toLowerCase()) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    /** @return zona, ve ktere lezi misto, nebo null */
    public Zone at(Location loc) {
        for (Zone z : zones.values()) {
            if (z.contains(loc)) {
                return z;
            }
        }
        return null;
    }

    public void setPos1(UUID player, Location loc) {
        pos1.put(player, loc);
    }

    public void setPos2(UUID player, Location loc) {
        pos2.put(player, loc);
    }

    public Location pos1(UUID player) {
        return pos1.get(player);
    }

    public Location pos2(UUID player) {
        return pos2.get(player);
    }
}
