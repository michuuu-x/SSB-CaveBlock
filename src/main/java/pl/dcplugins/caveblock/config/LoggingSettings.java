package pl.dcplugins.caveblock.config;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Które poziomy logów są włączone.
 */
public record LoggingSettings(boolean info, boolean debug, boolean warn) {

    /** Używane zanim config zostanie wczytany. */
    public static final LoggingSettings DEFAULT = new LoggingSettings(true, false, true);

    static LoggingSettings parse(ConfigurationSection section) {
        if (section == null) {
            return DEFAULT;
        }
        return new LoggingSettings(
                section.getBoolean("info"),
                section.getBoolean("debug"),
                section.getBoolean("warn"));
    }
}
