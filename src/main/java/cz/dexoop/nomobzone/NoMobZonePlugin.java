package cz.dexoop.nomobzone;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumSet;
import java.util.Set;

/**
 * NoMobZone - v zadanych oblastech creeperi nenici okoli (a volitelne se nespawnuji nepratele).
 */
public final class NoMobZonePlugin extends JavaPlugin {

    private ZoneManager zones;

    private boolean blockZombie;
    private boolean blockSkeleton;
    private boolean blockCreeper;
    private boolean blockSpider;
    private boolean blockZombifiedPiglin;
    private boolean blockAllHostile;
    private boolean removeExisting;
    private boolean blockSpawning;
    private boolean creeperNoBlockDamage;
    private boolean allExplosionsNoBlockDamage;
    private final Set<SpawnReason> reasons = EnumSet.noneOf(SpawnReason.class);
    private String prefix = "";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.zones = new ZoneManager(this);
        zones.load();
        readConfig();

        getServer().getPluginManager().registerEvents(new SpawnListener(this), this);
        getServer().getPluginManager().registerEvents(new ExplosionListener(this), this);

        ZoneCommand command = new ZoneCommand(this);
        var cmd = getCommand("nomob");
        if (cmd != null) {
            cmd.setExecutor(command);
            cmd.setTabCompleter(command);
        }
        getLogger().info("NoMobZone zapnut, zon: " + zones.all().size());
    }

    public void reload() {
        reloadConfig();
        readConfig();
        zones.load();
    }

    private void readConfig() {
        var c = getConfig();
        blockZombie = c.getBoolean("blocked.zombie", true);
        blockSkeleton = c.getBoolean("blocked.skeleton", true);
        blockCreeper = c.getBoolean("blocked.creeper", true);
        blockSpider = c.getBoolean("blocked.spider", true);
        blockZombifiedPiglin = c.getBoolean("blocked.zombified-piglin", false);
        blockAllHostile = c.getBoolean("blocked.all-hostile", false);
        removeExisting = c.getBoolean("remove-existing-on-create", true);
        blockSpawning = c.getBoolean("spawn-blocking", false);
        creeperNoBlockDamage = c.getBoolean("explosions.creeper-no-block-damage", true);
        allExplosionsNoBlockDamage = c.getBoolean("explosions.all-explosions-no-block-damage", false);
        prefix = c.getString("messages.prefix", "");

        reasons.clear();
        for (String name : c.getStringList("spawn-reasons")) {
            try {
                reasons.add(SpawnReason.valueOf(name.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Neznamy duvod spawnu v configu: " + name);
            }
        }
    }

    public boolean isBlockedReason(SpawnReason reason) {
        return reasons.contains(reason);
    }

    /** Patri moby do seznamu zakazanych podle configu? */
    public boolean isBlockedMob(Entity entity) {
        if (entity instanceof PigZombie) {
            return blockZombifiedPiglin || (blockAllHostile && entity instanceof Enemy);
        }
        if (blockZombie && entity instanceof Zombie) {
            return true;
        }
        if (blockSkeleton && entity instanceof AbstractSkeleton) {
            return true;
        }
        if (blockCreeper && entity instanceof Creeper) {
            return true;
        }
        if (blockSpider && entity instanceof Spider) {
            return true;
        }
        return blockAllHostile && entity instanceof Enemy;
    }

    /** Smaze zakazana moby, ktera uz v zone jsou (jen v nactenych chuncich, bez jmenovky). */
    public int clearZone(Zone zone) {
        World world = Bukkit.getWorld(zone.world());
        if (world == null) {
            return 0;
        }
        int removed = 0;
        for (LivingEntity living : world.getLivingEntities()) {
            if (!isBlockedMob(living) || living.customName() != null) {
                continue;
            }
            if (zone.contains(living.getLocation())) {
                living.remove();
                removed++;
            }
        }
        return removed;
    }

    public boolean removeExistingOnCreate() {
        return removeExisting && blockSpawning;
    }

    public boolean blockSpawning() {
        return blockSpawning;
    }

    public boolean creeperNoBlockDamage() {
        return creeperNoBlockDamage;
    }

    public boolean allExplosionsNoBlockDamage() {
        return allExplosionsNoBlockDamage;
    }

    public String prefix() {
        return prefix;
    }

    public ZoneManager zones() {
        return zones;
    }
}
