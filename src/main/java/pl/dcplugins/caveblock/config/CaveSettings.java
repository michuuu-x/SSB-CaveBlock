package pl.dcplugins.caveblock.config;

import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Niezmienny obraz całego config.yml. Ten sam typ czyta moduł i generator świata.
 */
public record CaveSettings(
        LoggingSettings logging,
        boolean autoInstallGenerator,
        BlueprintSettings blueprints,
        boolean roofProtection,
        boolean teleportRescue,
        SuffocationRescueSettings suffocationRescue,
        Map<World.Environment, WorldSettings> worlds
) {

    /** Wymiary obsługiwane przez SSB2 (klucze sekcji "worlds"). */
    private static final World.Environment[] DIMENSIONS = {
            World.Environment.NORMAL, World.Environment.NETHER, World.Environment.THE_END
    };

    /**
     * Ustawienia wymiaru; nieznane środowiska (CUSTOM) używają ustawień "normal".
     */
    public WorldSettings world(World.Environment environment) {
        WorldSettings settings = worlds.get(environment);
        return settings != null ? settings : worlds.get(World.Environment.NORMAL);
    }

    public static CaveSettings parse(YamlConfiguration config, Consumer<String> warn) {
        Map<World.Environment, WorldSettings> worlds = new EnumMap<>(World.Environment.class);
        for (World.Environment environment : DIMENSIONS) {
            ConfigurationSection section = config.getConfigurationSection("worlds." + environment.name().toLowerCase(Locale.ROOT));
            if (section != null) {
                worlds.put(environment, WorldSettings.parse(section, warn));
            }
        }

        return new CaveSettings(
                LoggingSettings.parse(config.getConfigurationSection("logging")),
                config.getBoolean("auto-install-generator"),
                BlueprintSettings.parse(section(config, "blueprints")),
                config.getBoolean("roof-protection.enabled"),
                config.getBoolean("teleport-rescue.enabled"),
                SuffocationRescueSettings.parse(section(config, "suffocation-rescue")),
                Map.copyOf(worlds));
    }

    private static ConfigurationSection section(YamlConfiguration config, String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        return section != null ? section : config.createSection(path);
    }
}
