package pl.dcplugins.caveblock.generator;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import pl.dcplugins.caveblock.config.OreVein;
import pl.dcplugins.caveblock.config.WorldSettings;

import java.util.Random;

/**
 * Rozmieszcza żyły rud bezpośrednio w danych chunka (żyły nie wychodzą poza chunk).
 * Działa w etapie generowania, więc rudy są też w chunkach przebudowanych przez SSB2
 * przy wklejaniu schematu. Zastępuje tylko main-block i deep-block.
 */
final class OreGenerator {

    private static final int CHUNK_SIZE = 16;
    /** Ile prób postawienia bloku przypada na jeden blok żyły. */
    private static final int ATTEMPTS_PER_BLOCK = 4;

    private OreGenerator() {
    }

    static void generate(ChunkData data, Random random, WorldSettings world) {
        if (world.ores().isEmpty()) {
            return;
        }

        int lowestY = data.getMinHeight() + 1;
        int highestY = world.roofY(data.getMaxHeight()) - 1;

        for (OreVein ore : world.ores()) {
            int minY = Math.max(ore.minY(), lowestY);
            int maxY = Math.min(ore.maxY(), highestY);
            if (maxY < minY) {
                continue;
            }

            for (int vein = 0; vein < ore.veins(); vein++) {
                int x = random.nextInt(CHUNK_SIZE);
                int z = random.nextInt(CHUNK_SIZE);
                int y = minY + random.nextInt(maxY - minY + 1);
                placeVein(data, random, world, ore, x, y, z, lowestY, highestY);
            }
        }
    }

    private static void placeVein(ChunkData data, Random random, WorldSettings world, OreVein ore,
                                  int centerX, int centerY, int centerZ, int lowestY, int highestY) {
        int radius = Math.max(1, (int) Math.round(Math.cbrt(ore.size())));
        int span = radius * 2 + 1;
        int placed = 0;

        for (int attempt = 0; placed < ore.size() && attempt < ore.size() * ATTEMPTS_PER_BLOCK; attempt++) {
            int x = centerX + random.nextInt(span) - radius;
            int y = centerY + random.nextInt(span) - radius;
            int z = centerZ + random.nextInt(span) - radius;
            if (x < 0 || x >= CHUNK_SIZE || z < 0 || z >= CHUNK_SIZE || y < lowestY || y > highestY) {
                continue;
            }

            Material replacement = replacementFor(data.getType(x, y, z), world, ore);
            if (replacement != null) {
                data.setBlock(x, y, z, replacement);
                placed++;
            }
        }
    }

    private static Material replacementFor(Material current, WorldSettings world, OreVein ore) {
        if (current == world.mainBlock()) {
            return ore.material();
        }
        if (world.deepBlock() != null && current == world.deepBlock()) {
            return ore.deepMaterial();
        }
        return null;
    }
}
