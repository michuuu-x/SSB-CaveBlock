package pl.dcplugins.caveblock.schematic;

import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.key.Key;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Wkleja blueprint do świata: ładuje chunki asynchronicznie, a bloki, zawartość pojemników,
 * tabliczki, spawnery i moby stawia w jednym ticku na głównym wątku.
 */
final class BlueprintPaster {

    private static final int CHUNK_SHIFT = 4;
    private static final int SIGN_LINES = 4;
    /** Klucz, pod którym blueprint zapisuje ItemStack w YAML. */
    private static final String ITEM_KEY = "is";
    private static final double BLOCK_CENTER = 0.5;
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private final ConfigService config;
    private final ModuleLog log;

    BlueprintPaster(ConfigService config, ModuleLog log) {
        this.config = config;
        this.log = log;
    }

    void paste(String name, Blueprint blueprint, Island island, Location origin, Map<Key, Integer> blockCounts,
               Runnable callback, Consumer<Throwable> onFailure) {
        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        World world = origin.getWorld();
        if (ssb == null || world == null) {
            fail(name, onFailure, new IllegalStateException("Brak świata lub SuperiorSkyblock2"));
            return;
        }

        CompletableFuture<?>[] chunkLoads = chunksToLoad(blueprint, origin).stream()
                .map(key -> world.getChunkAtAsync((int) (key >> 32), (int) (long) key))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(chunkLoads).whenComplete((ignored, error) -> Bukkit.getScheduler().runTask(ssb, () -> {
            if (error != null) {
                fail(name, onFailure, error);
                return;
            }
            try {
                placeBlocks(blueprint, world, origin);
                if (config.settings().blueprints().spawnEntities()) {
                    spawnEntities(blueprint.entities(), world, origin);
                }
                island.handleBlocksPlace(blockCounts);
                callback.run();
            } catch (Throwable throwable) {
                fail(name, onFailure, throwable);
            }
        }));
    }

    private static Set<Long> chunksToLoad(Blueprint blueprint, Location origin) {
        Set<Long> chunks = new HashSet<>();
        for (Blueprint.Block block : blueprint.blocks()) {
            long chunkX = (origin.getBlockX() + block.offset().x()) >> CHUNK_SHIFT;
            long chunkZ = (origin.getBlockZ() + block.offset().z()) >> CHUNK_SHIFT;
            chunks.add((chunkX << 32) | (chunkZ & 0xFFFFFFFFL));
        }
        return chunks;
    }

    private void placeBlocks(Blueprint blueprint, World world, Location origin) {
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight();

        for (Blueprint.Block block : blueprint.blocks()) {
            int y = origin.getBlockY() + block.offset().y();
            if (y < minY || y >= maxY) {
                continue;
            }
            Block worldBlock = world.getBlockAt(origin.getBlockX() + block.offset().x(), y, origin.getBlockZ() + block.offset().z());
            worldBlock.setBlockData(block.data(), false);
            if (!block.inventory().isEmpty() || block.front() != null || block.back() != null || block.spawner() != null) {
                applyState(worldBlock, block);
            }
        }
    }

    private void applyState(Block worldBlock, Blueprint.Block block) {
        BlockState state = worldBlock.getState();

        if (state instanceof Container container && !block.inventory().isEmpty()) {
            Inventory inventory = container.getSnapshotInventory();
            block.inventory().forEach((slot, serialized) -> {
                ItemStack item = item(serialized);
                if (item != null && slot >= 0 && slot < inventory.getSize()) {
                    inventory.setItem(slot, item);
                }
            });
        }

        if (state instanceof Sign sign) {
            applySignSide(sign.getSide(Side.FRONT), block.front());
            applySignSide(sign.getSide(Side.BACK), block.back());
        }

        if (state instanceof CreatureSpawner spawner && block.spawner() != null) {
            applySpawner(spawner, block.spawner());
        }

        state.update(true, false);
    }

    private static void applySignSide(SignSide side, Blueprint.SignText text) {
        if (text == null) {
            return;
        }
        List<String> lines = text.lines();
        for (int i = 0; i < Math.min(SIGN_LINES, lines.size()); i++) {
            side.line(i, LEGACY.deserialize(lines.get(i)));
        }
        side.setGlowingText(text.glowing());
    }

    private static void applySpawner(CreatureSpawner spawner, Blueprint.Spawner data) {
        EntityType type = BlueprintReader.entityType(data.entityType());
        if (type != null) {
            spawner.setSpawnedType(type);
        }
        if (data.minSpawnDelay() > 0 && data.maxSpawnDelay() >= data.minSpawnDelay()) {
            // Kolejność chroni przed wyjątkiem "min > max" przy zmianie obu wartości
            if (data.minSpawnDelay() > spawner.getMaxSpawnDelay()) {
                spawner.setMaxSpawnDelay(data.maxSpawnDelay());
                spawner.setMinSpawnDelay(data.minSpawnDelay());
            } else {
                spawner.setMinSpawnDelay(data.minSpawnDelay());
                spawner.setMaxSpawnDelay(data.maxSpawnDelay());
            }
        }
        if (data.delay() > 0) {
            spawner.setDelay(data.delay());
        }
        if (data.maxNearbyEntities() > 0) {
            spawner.setMaxNearbyEntities(data.maxNearbyEntities());
        }
        if (data.requiredPlayerRange() > 0) {
            spawner.setRequiredPlayerRange(data.requiredPlayerRange());
        }
        if (data.spawnRange() > 0) {
            spawner.setSpawnRange(data.spawnRange());
        }
    }

    private void spawnEntities(List<Blueprint.Entity> entities, World world, Location origin) {
        for (Blueprint.Entity entity : entities) {
            Location location = new Location(world,
                    origin.getBlockX() + entity.offset().x() + BLOCK_CENTER,
                    origin.getBlockY() + entity.offset().y(),
                    origin.getBlockZ() + entity.offset().z() + BLOCK_CENTER);
            try {
                Entity spawned = world.spawnEntity(location, entity.type());
                if (spawned instanceof ItemFrame frame && entity.frameItem() != null) {
                    ItemStack item = item(entity.frameItem());
                    if (item != null) {
                        frame.setItem(item, false);
                    }
                }
            } catch (IllegalArgumentException exception) {
                // Np. ramka bez ściany do zawieszenia - pomijamy byt
                log.debug("Pominięto byt " + entity.type() + " z blueprintu: " + exception.getMessage());
            }
        }
    }

    private ItemStack item(String serialized) {
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.loadFromString(serialized);
            return yaml.getItemStack(ITEM_KEY);
        } catch (InvalidConfigurationException | RuntimeException exception) {
            log.debug("Nie udało się wczytać przedmiotu z blueprintu: " + exception.getMessage());
            return null;
        }
    }

    private void fail(String name, Consumer<Throwable> onFailure, Throwable error) {
        log.warn("Nie udało się wkleić schematu " + name + ": " + error.getMessage());
        if (onFailure != null) {
            onFailure.accept(error);
        }
    }
}
