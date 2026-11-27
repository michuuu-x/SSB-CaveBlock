package pl.dcplugins.caveblock.config;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;

import java.util.function.Consumer;

/**
 * Odczyt materiałów i biomów z configu. Błędna wartość = ostrzeżenie i wartość
 * z domyślnego configu w jarze.
 */
final class ConfigValues {

    /** Wartość oznaczająca "brak bloku". */
    private static final String NONE = "NONE";

    private ConfigValues() {
    }

    /**
     * @return blok albo {@code null} dla "NONE", pustej wartości lub AIR
     */
    static Material block(ConfigurationSection section, String key, Consumer<String> warn) {
        String raw = section.getString(key);
        if (isNone(raw)) {
            return null;
        }

        Material material = Material.matchMaterial(raw);
        if (material != null && material.isBlock()) {
            return material.isAir() ? null : material;
        }

        warn.accept("Nieprawidłowy blok '" + raw + "' w " + section.getCurrentPath() + "." + key + " - używam wartości domyślnej.");
        ConfigurationSection defaults = section.getDefaultSection();
        if (defaults == null || isNone(defaults.getString(key))) {
            return null;
        }
        Material fallback = Material.matchMaterial(defaults.getString(key));
        return fallback != null && fallback.isBlock() && !fallback.isAir() ? fallback : null;
    }

    static Biome biome(ConfigurationSection section, String key, Consumer<String> warn) {
        Biome biome = findBiome(section.getString(key));
        if (biome != null) {
            return biome;
        }

        warn.accept("Nieprawidłowy biom '" + section.getString(key) + "' w " + section.getCurrentPath() + "." + key + " - używam wartości domyślnej.");
        ConfigurationSection defaults = section.getDefaultSection();
        Biome fallback = defaults == null ? null : findBiome(defaults.getString(key));
        return fallback != null ? fallback : Biome.PLAINS;
    }

    private static Biome findBiome(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(Key.key(raw.trim().toLowerCase()));
        } catch (InvalidKeyException exception) {
            return null;
        }
    }

    private static boolean isNone(String raw) {
        return raw == null || raw.isBlank() || raw.equalsIgnoreCase(NONE);
    }
}
