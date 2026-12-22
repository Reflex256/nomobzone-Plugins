package cz.dexoop.nomobzone;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Creeper;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.List;

/** V zonach vybuchy (hlavne creeperu) nenici bloky. Zraneni entit zustava. */
public final class ExplosionListener implements Listener {

    private final NoMobZonePlugin plugin;

    public ExplosionListener(NoMobZonePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        boolean creeper = event.getEntity() instanceof Creeper;
        if (!(creeper && plugin.creeperNoBlockDamage()) && !plugin.allExplosionsNoBlockDamage()) {
            return;
        }
        protect(event.getLocation(), event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!plugin.allExplosionsNoBlockDamage()) {
            return;
        }
        protect(event.getBlock().getLocation(), event.blockList());
    }

    /**
     * Vybuch uvnitr zony nezniti nic. Vybuch mimo zonu nezniti jen bloky, ktere v zone lezi.
     */
    private void protect(Location origin, List<Block> blocks) {
        ZoneManager zones = plugin.zones();
        if (zones.at(origin) != null) {
            blocks.clear();
            return;
        }
        blocks.removeIf(block -> zones.at(block.getLocation()) != null);
    }
}
