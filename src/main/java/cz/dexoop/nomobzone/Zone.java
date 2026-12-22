package cz.dexoop.nomobzone;

import org.bukkit.Location;

/** Kvadr (zona) ve svete. Hranice jsou vcetne, v souradnicich bloku. */
public record Zone(String name, String world, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {

    public boolean contains(Location loc) {
        if (loc.getWorld() == null || !loc.getWorld().getName().equals(world)) {
            return false;
        }
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public long sizeX() {
        return (long) maxX - minX + 1;
    }

    public long sizeZ() {
        return (long) maxZ - minZ + 1;
    }
}
