package pl.dcplugins.caveblock.config;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Ustawienia terenu jednego wymiaru (worlds.normal / nether / the_end).
 * Pola z blokami mogą być {@code null}, co oznacza "brak".
 */
public record WorldSettings(
        Biome biome,
        Material mainBlock,
        Material deepBlock,
        int deepBelowY,
        Material floorBlock,
        Material roofBlock,
        int roofY,
        List<OreVein> ores
) {

    /**
     * Poziom sklepienia przycięty do limitu wysokości świata.
     */
    public int roofY(int worldMaxHeight) {
        return Math.min(roofY, worldMaxHeight - 1);
    }

    static WorldSettings parse(ConfigurationSection section, Consumer<String> warn) {
        List<OreVein> ores = new ArrayList<>();
        ConfigurationSection oresSection = section.getConfigurationSection("ores");
        if (oresSection != null) {
            for (String key : oresSection.getKeys(false)) {
                ConfigurationSection oreSection = oresSection.getConfigurationSection(key);
                OreVein vein = oreSection == null ? null : OreVein.parse(oreSection, warn);
                if (vein != null) {
                    ores.add(vein);
                }
            }
        }

        return new WorldSettings(
                ConfigValues.biome(section, "biome", warn),
                ConfigValues.block(section, "main-block", warn),
                ConfigValues.block(section, "deep-block", warn),
                section.getInt("deep-below-y"),
                ConfigValues.block(section, "floor-block", warn),
                ConfigValues.block(section, "roof-block", warn),
                section.getInt("roof-y"),
                List.copyOf(ores));
    }
}
