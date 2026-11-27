package pl.dcplugins.caveblock.schematic;

import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.EntityType;

import java.util.List;
import java.util.Map;

/**
 * Wczytany blueprint. Wszystkie pozycje są względne wobec kotwicy (bloku "bedrock"),
 * która trafia w miejsce wklejania schematu przez SSB2 (blok pod środkiem wyspy).
 *
 * @param blocks      bloki w kolejności stawiania (najpierw zwykłe, potem "attached")
 * @param entities    moby, wózki i ramki
 * @param spawnOffset miejsce pojawienia się gracza względem kotwicy ({@code null} = brak)
 * @param blockCounts liczba bloków (bez powietrza) do wartości wyspy
 */
record Blueprint(List<Block> blocks, List<Entity> entities, Offset spawnOffset, Map<Material, Integer> blockCounts) {

    record Offset(int x, int y, int z) {
    }

    /**
     * @param inventory zawartość pojemnika: slot -> ItemStack zapisany jako YAML (klucz "is")
     */
    record Block(Offset offset, BlockData data, Map<Integer, String> inventory,
                 SignText front, SignText back, Spawner spawner) {
    }

    record SignText(List<String> lines, boolean glowing) {
    }

    record Spawner(String entityType, int delay, int maxNearbyEntities, int minSpawnDelay, int maxSpawnDelay,
                   int requiredPlayerRange, int spawnRange) {
    }

    /**
     * @param frameItem przedmiot w ramce (YAML) albo {@code null}
     */
    record Entity(Offset offset, EntityType type, String frameItem) {
    }
}
