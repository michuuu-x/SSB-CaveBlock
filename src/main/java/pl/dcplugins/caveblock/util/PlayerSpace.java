package pl.dcplugins.caveblock.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

/**
 * Miejsce na gracza (nogi + głowa) w świecie z litej skały.
 */
public final class PlayerSpace {

    /** Wysokość gracza w blokach (nogi + głowa). */
    private static final int PLAYER_HEIGHT = 2;

    private PlayerSpace() {
    }

    /**
     * @return {@code true}, gdy nogi lub głowa gracza są w bloku, w którym nie da się stać
     */
    public static boolean isBlocked(Location feetLocation) {
        Block feet = feetLocation.getBlock();
        for (int i = 0; i < PLAYER_HEIGHT; i++) {
            if (isObstacle(feet.getRelative(BlockFace.UP, i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Wykopuje 2 bloki na gracza (bloki wypadają jako itemy, ciecze znikają, bedrock zostaje)
     * i stawia podłoże pod nogami, gdy go brakuje.
     *
     * @param floor blok podłoża ({@code null} = nie stawiaj)
     */
    public static void clear(Location feetLocation, Material floor) {
        Block feet = feetLocation.getBlock();
        for (int i = 0; i < PLAYER_HEIGHT; i++) {
            Block block = feet.getRelative(BlockFace.UP, i);
            if (isObstacle(block) && block.getType() != Material.BEDROCK) {
                block.breakNaturally();
                block.setType(Material.AIR, false);
            }
        }

        Block ground = feet.getRelative(BlockFace.DOWN);
        if (floor != null && (ground.isPassable() || ground.isLiquid())) {
            ground.setType(floor, false);
        }
    }

    private static boolean isObstacle(Block block) {
        return !block.isPassable() || block.isLiquid();
    }
}
