package pl.dcplugins.caveblock.schematic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.InvalidKeyException;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.EntityType;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Zamienia JSON blueprintu na {@link Blueprint}.
 */
final class BlueprintReader {

    /** Pierwsza linia tabliczki oznaczającej miejsce pojawienia się gracza. */
    private static final String SPAWN_SIGN = "[spawn_here]";
    private static final String ANCHOR_KEY = "bedrock";

    private final ModuleLog log;
    private int invalidBlocks;

    BlueprintReader(ModuleLog log) {
        this.log = log;
    }

    Blueprint read(String name, JsonObject root) {
        Blueprint.Offset anchor = root.has(ANCHOR_KEY) ? offset(root.getAsJsonArray(ANCHOR_KEY)) : new Blueprint.Offset(0, 0, 0);
        List<Blueprint.Block> blocks = new ArrayList<>();
        Blueprint.Offset[] spawn = new Blueprint.Offset[1];

        readBlocks(root.get("blocks"), anchor, blocks, spawn);
        readBlocks(root.get("attached"), anchor, blocks, spawn);

        if (invalidBlocks > 0) {
            log.warn("Blueprint " + name + ": pominięto " + invalidBlocks + " nieznanych bloków.");
        }

        return new Blueprint(List.copyOf(blocks), readEntities(root.get("entities"), anchor), spawn[0], countBlocks(blocks));
    }

    private void readBlocks(JsonElement element, Blueprint.Offset anchor, List<Blueprint.Block> blocks, Blueprint.Offset[] spawn) {
        if (element == null || !element.isJsonArray()) {
            return;
        }

        for (JsonElement entry : element.getAsJsonArray()) {
            JsonArray pair = entry.getAsJsonArray();
            Blueprint.Offset offset = relative(offset(pair.get(0).getAsJsonArray()), anchor);
            JsonObject block = pair.get(1).getAsJsonObject();

            Blueprint.SignText front = signText(block, "signLines", "glowingText");
            if (front != null && !front.lines().isEmpty() && front.lines().getFirst().trim().equalsIgnoreCase(SPAWN_SIGN)) {
                spawn[0] = offset;
                blocks.add(new Blueprint.Block(offset, Material.AIR.createBlockData(), Map.of(), null, null, null));
                continue;
            }

            BlockData data = blockData(block);
            if (data == null) {
                continue;
            }
            blocks.add(new Blueprint.Block(offset, data, inventory(block), front,
                    signText(block, "signLines2", "glowingText2"), spawner(block)));
        }
    }

    private BlockData blockData(JsonObject block) {
        String raw = string(block, "blockData");
        if (raw == null) {
            invalidBlocks++;
            return null;
        }
        try {
            return Bukkit.createBlockData(raw);
        } catch (IllegalArgumentException exception) {
            invalidBlocks++;
            return null;
        }
    }

    private static Map<Integer, String> inventory(JsonObject block) {
        JsonElement element = block.get("inventory");
        if (element == null || !element.isJsonObject()) {
            return Map.of();
        }
        Map<Integer, String> items = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            try {
                items.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsString());
            } catch (NumberFormatException ignored) {
                // Nieprawidłowy numer slotu - pomijamy przedmiot
            }
        }
        return Map.copyOf(items);
    }

    private static Blueprint.SignText signText(JsonObject block, String linesKey, String glowingKey) {
        JsonElement element = block.get(linesKey);
        if (element == null || !element.isJsonArray()) {
            return null;
        }
        List<String> lines = new ArrayList<>();
        element.getAsJsonArray().forEach(line -> lines.add(line.isJsonNull() ? "" : line.getAsString()));
        boolean glowing = block.has(glowingKey) && block.get(glowingKey).getAsBoolean();
        return new Blueprint.SignText(List.copyOf(lines), glowing);
    }

    private static Blueprint.Spawner spawner(JsonObject block) {
        JsonElement element = block.get("creatureSpawner");
        if (element == null || !element.isJsonObject()) {
            return null;
        }
        JsonObject spawner = element.getAsJsonObject();
        return new Blueprint.Spawner(
                string(spawner, "spawnedType"),
                integer(spawner, "delay"),
                integer(spawner, "maxNearbyEntities"),
                integer(spawner, "minSpawnDelay"),
                integer(spawner, "maxSpawnDelay"),
                integer(spawner, "requiredPlayerRange"),
                integer(spawner, "spawnRange"));
    }

    private static List<Blueprint.Entity> readEntities(JsonElement element, Blueprint.Offset anchor) {
        if (element == null || !element.isJsonArray()) {
            return List.of();
        }

        List<Blueprint.Entity> entities = new ArrayList<>();
        for (JsonElement entry : element.getAsJsonArray()) {
            JsonArray pair = entry.getAsJsonArray();
            Blueprint.Offset offset = relative(offset(pair.get(0).getAsJsonArray()), anchor);
            for (JsonElement entityElement : pair.get(1).getAsJsonArray()) {
                JsonObject entity = entityElement.getAsJsonObject();
                EntityType type = entityType(string(entity, "type"));
                if (type == null || !type.isSpawnable()) {
                    continue;
                }
                String frameItem = entity.has("itemFrame") ? string(entity.getAsJsonObject("itemFrame"), "item") : null;
                entities.add(new Blueprint.Entity(offset, type, frameItem));
            }
        }
        return List.copyOf(entities);
    }

    private static Map<Material, Integer> countBlocks(List<Blueprint.Block> blocks) {
        Map<Material, Integer> counts = new EnumMap<>(Material.class);
        for (Blueprint.Block block : blocks) {
            Material material = block.data().getMaterial();
            if (!material.isAir()) {
                counts.merge(material, 1, Integer::sum);
            }
        }
        return Map.copyOf(counts);
    }

    static EntityType entityType(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENTITY_TYPE)
                    .get(net.kyori.adventure.key.Key.key(name.trim().toLowerCase(Locale.ROOT)));
        } catch (InvalidKeyException exception) {
            return null;
        }
    }

    private static Blueprint.Offset offset(JsonArray position) {
        return new Blueprint.Offset(
                (int) Math.floor(position.get(0).getAsDouble()),
                (int) Math.floor(position.get(1).getAsDouble()),
                (int) Math.floor(position.get(2).getAsDouble()));
    }

    private static Blueprint.Offset relative(Blueprint.Offset position, Blueprint.Offset anchor) {
        return new Blueprint.Offset(position.x() - anchor.x(), position.y() - anchor.y(), position.z() - anchor.z());
    }

    private static String string(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? null : element.getAsString();
    }

    private static int integer(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? 0 : element.getAsInt();
    }
}
