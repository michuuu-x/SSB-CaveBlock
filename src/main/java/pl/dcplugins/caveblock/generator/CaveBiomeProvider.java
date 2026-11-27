package pl.dcplugins.caveblock.generator;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import pl.dcplugins.caveblock.config.WorldSettings;

import java.util.List;
import java.util.function.Supplier;

/**
 * Jeden biom na cały wymiar, z worlds.&lt;wymiar&gt;.biome.
 */
final class CaveBiomeProvider extends BiomeProvider {

    private final Supplier<GeneratorState> state;

    CaveBiomeProvider(Supplier<GeneratorState> state) {
        this.state = state;
    }

    @Override
    public Biome getBiome(WorldInfo info, int x, int y, int z) {
        WorldSettings world = state.get().settings().world(info.getEnvironment());
        return world != null ? world.biome() : Biome.PLAINS;
    }

    @Override
    public List<Biome> getBiomes(WorldInfo info) {
        return List.of(getBiome(info, 0, 0, 0));
    }
}
