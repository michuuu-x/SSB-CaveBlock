package pl.dcplugins.caveblock.generator;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import pl.dcplugins.caveblock.config.WorldSettings;

/**
 * Wypełnia chunk warstwami: podłoga, deep-block, main-block, sklepienie.
 */
final class TerrainFiller {

    private static final int CHUNK_SIZE = 16;

    private TerrainFiller() {
    }

    static void fill(ChunkData data, WorldSettings world) {
        int minY = data.getMinHeight();
        int roofY = world.roofY(data.getMaxHeight());
        int bottomY = minY + 1;
        if (roofY <= bottomY) {
            return;
        }

        layer(data, minY, bottomY, world.floorBlock());

        int deepTop = bottomY;
        if (world.deepBlock() != null) {
            deepTop = Math.clamp(world.deepBelowY(), bottomY, roofY);
            layer(data, bottomY, deepTop, world.deepBlock());
        }

        layer(data, deepTop, roofY, world.mainBlock());
        layer(data, roofY, roofY + 1, world.roofBlock());
    }

    /** Warstwa od fromY (włącznie) do toY (wyłącznie). */
    private static void layer(ChunkData data, int fromY, int toY, Material block) {
        if (block != null && toY > fromY) {
            data.setRegion(0, fromY, 0, CHUNK_SIZE, toY, CHUNK_SIZE, block);
        }
    }
}
