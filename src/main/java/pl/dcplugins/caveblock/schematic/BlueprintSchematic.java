package pl.dcplugins.caveblock.schematic;

import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.key.Key;
import com.bgsoftware.superiorskyblock.api.schematic.Schematic;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Schemat SSB2 zbudowany z blueprintu. SSB2 wkleja go w bloku pod środkiem wyspy,
 * a dom wyspy ustawia przez {@link #adjustRotation(Location)}.
 */
final class BlueprintSchematic implements Schematic {

    /** Dom wyspy liczony od środka wyspy, który leży 1 blok nad kotwicą blueprintu. */
    private static final int CENTER_ABOVE_ANCHOR = 1;

    private final String name;
    private final Blueprint blueprint;
    private final BlueprintPaster paster;
    private final Blueprint.Offset homeOffset;
    private volatile Map<Key, Integer> blockCounts;

    BlueprintSchematic(String name, Blueprint blueprint, BlueprintPaster paster) {
        this.name = name;
        this.blueprint = blueprint;
        this.paster = paster;
        this.homeOffset = blueprint.spawnOffset() != null ? blueprint.spawnOffset() : findSafeSpot(blueprint);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void pasteSchematic(Island island, Location location, Runnable callback) {
        pasteSchematic(island, location, callback, null);
    }

    @Override
    public void pasteSchematic(Island island, Location location, Runnable callback, Consumer<Throwable> onFailure) {
        paster.paste(name, blueprint, island, location.clone(), getBlockCounts(), callback, onFailure);
    }

    /**
     * Przesuwa środek wyspy na miejsce tabliczki [spawn_here] (albo najbliższe bezpieczne miejsce).
     */
    @Override
    public Location adjustRotation(Location location) {
        Location home = location.clone();
        if (homeOffset != null) {
            home.add(homeOffset.x(), homeOffset.y() - CENTER_ABOVE_ANCHOR, homeOffset.z());
        }
        home.setYaw(0f);
        home.setPitch(0f);
        return home;
    }

    @Override
    public Map<Key, Integer> getBlockCounts() {
        Map<Key, Integer> counts = blockCounts;
        if (counts == null) {
            Map<Key, Integer> converted = new HashMap<>();
            blueprint.blockCounts().forEach((material, amount) -> converted.put(Key.of(material), amount));
            counts = Map.copyOf(converted);
            blockCounts = counts;
        }
        return counts;
    }

    /**
     * Najbliższe kotwicy miejsce z powietrzem na wysokość gracza i litym blokiem pod spodem.
     */
    private static Blueprint.Offset findSafeSpot(Blueprint blueprint) {
        Map<Blueprint.Offset, BlockData> byOffset = new HashMap<>();
        blueprint.blocks().forEach(block -> byOffset.put(block.offset(), block.data()));

        Blueprint.Offset best = null;
        long bestDistance = Long.MAX_VALUE;
        for (Blueprint.Offset offset : byOffset.keySet()) {
            if (!isAir(byOffset.get(offset))
                    || !isAir(byOffset.get(new Blueprint.Offset(offset.x(), offset.y() + 1, offset.z())))
                    || !isSolid(byOffset.get(new Blueprint.Offset(offset.x(), offset.y() - 1, offset.z())))) {
                continue;
            }
            long dy = offset.y() - CENTER_ABOVE_ANCHOR;
            long distance = (long) offset.x() * offset.x() + dy * dy + (long) offset.z() * offset.z();
            if (distance < bestDistance) {
                bestDistance = distance;
                best = offset;
            }
        }
        return best;
    }

    private static boolean isAir(BlockData data) {
        return data != null && data.getMaterial().isAir();
    }

    private static boolean isSolid(BlockData data) {
        if (data == null) {
            return false;
        }
        Material material = data.getMaterial();
        return material.isSolid() && material != Material.LAVA;
    }
}
