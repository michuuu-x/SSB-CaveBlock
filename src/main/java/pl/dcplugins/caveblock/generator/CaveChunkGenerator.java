package pl.dcplugins.caveblock.generator;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.config.CaveSettings;
import pl.dcplugins.caveblock.config.WorldSettings;
import pl.dcplugins.caveblock.config.YamlFiles;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.File;
import java.util.List;
import java.util.Random;

/**
 * Generator świata wysp CaveBlock. SSB2 ładuje go z folderu world-generator
 * (konstruktor z {@link SuperiorSkyblock}) i używa dla wszystkich wymiarów wysp.
 * <p>
 * Działa w osobnym class loaderze niż moduł, dlatego sam czyta config.yml modułu,
 * a moduł przeładowuje go przez {@link #reloadSettings()}.
 */
public final class CaveChunkGenerator extends ChunkGenerator {

    /** Nazwa metody wywoływanej refleksją przez moduł przy /is admin reload. */
    public static final String RELOAD_METHOD = "reloadSettings";

    private final SuperiorSkyblock plugin;
    private final ModuleLog log = new ModuleLog();
    private final BiomeProvider biomeProvider;
    private volatile GeneratorState state;

    public CaveChunkGenerator(SuperiorSkyblock plugin) {
        this.plugin = plugin;
        this.biomeProvider = new CaveBiomeProvider(this::state);
        reloadSettings();
    }

    /**
     * Ponownie czyta config.yml modułu i ustawienia wysp z SSB2. Dotyczy tylko nowych chunków.
     */
    public void reloadSettings() {
        CaveSettings settings = CaveSettings.parse(
                YamlFiles.read(configFile(), () -> CaveChunkGenerator.class.getResourceAsStream("/" + ModuleInfo.CONFIG_FILE)),
                log::warn);
        log.apply(settings.logging());
        state = new GeneratorState(settings, plugin.getSettings().getIslandHeight());
        log.debug("Generator CaveBlock wczytał ustawienia.");
    }

    private GeneratorState state() {
        return state;
    }

    /**
     * Cały teren powstaje w etapie powierzchni, bo tylko ten etap SSB2 uruchamia, gdy przebudowuje
     * chunki przy wklejaniu swojego schematu. W etapie szumu chunki wyspy zostałyby puste (szyb).
     */
    @Override
    public void generateSurface(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        GeneratorState current = state;
        WorldSettings world = current.settings().world(info.getEnvironment());
        if (world == null) {
            return;
        }

        TerrainFiller.fill(data, world);
        OreGenerator.generate(data, random, world);
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo info) {
        return biomeProvider;
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        return List.of();
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 0.5, state.islandHeight(), 0.5);
    }

    private File configFile() {
        PluginModule module = plugin.getModules().getModule(ModuleInfo.MODULE_NAME);
        if (module != null) {
            return new File(module.getModuleFolder(), ModuleInfo.CONFIG_FILE);
        }

        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        File ssbFolder = ssb != null ? ssb.getDataFolder() : new File(ModuleInfo.SSB_PLUGIN_NAME);
        return new File(new File(new File(ssbFolder, ModuleInfo.MODULES_FOLDER), ModuleInfo.MODULE_NAME), ModuleInfo.CONFIG_FILE);
    }
}
