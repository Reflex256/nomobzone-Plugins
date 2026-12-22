package cz.dexoop.nomobzone;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public final class SpawnListener implements Listener {

    private final NoMobZonePlugin plugin;

    public SpawnListener(NoMobZonePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (!plugin.blockSpawning() || !plugin.isBlockedReason(event.getSpawnReason())) {
            return;
        }
        if (!plugin.isBlockedMob(event.getEntity())) {
            return;
        }
        if (plugin.zones().at(event.getLocation()) != null) {
            event.setCancelled(true);
        }
    }
}
