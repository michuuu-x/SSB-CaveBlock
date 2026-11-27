package pl.dcplugins.caveblock.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.function.Consumer;

/**
 * Jedna żyła rudy z sekcji worlds.&lt;wymiar&gt;.ores.
 *
 * @param material     blok wstawiany w miejsce main-block ({@code null} = nie wstawiaj)
 * @param deepMaterial blok wstawiany w miejsce deep-block ({@code null} = nie wstawiaj)
 * @param veins        liczba prób żyły na chunk
 * @param size         maksymalna liczba bloków w żyle
 */
public record OreVein(String name, Material material, Material deepMaterial, int minY, int maxY, int veins, int size) {

    static OreVein parse(ConfigurationSection section, Consumer<String> warn) {
        Material material = ConfigValues.block(section, "material", warn);
        Material deepMaterial = ConfigValues.block(section, "deep-material", warn);
        if (material == null && deepMaterial == null) {
            warn.accept("Żyła " + section.getCurrentPath() + " nie ma ani 'material', ani 'deep-material' - pomijam.");
            return null;
        }

        int minY = section.getInt("min-y");
        int maxY = section.getInt("max-y");
        return new OreVein(section.getName(), material, deepMaterial,
                Math.min(minY, maxY), Math.max(minY, maxY),
                Math.max(0, section.getInt("veins")), Math.max(1, section.getInt("size")));
    }
}
