package pl.dcplugins.caveblock.config;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Sekcja "suffocation-rescue": ratunek przed uduszeniem w skale.
 *
 * @param teleportCheckDelayTicks po ilu tickach od teleportu sprawdzić, czy gracz nie stoi w bloku
 */
public record SuffocationRescueSettings(boolean enabled, int teleportCheckDelayTicks) {

    static SuffocationRescueSettings parse(ConfigurationSection section) {
        return new SuffocationRescueSettings(
                section.getBoolean("enabled"),
                Math.max(1, section.getInt("teleport-check-delay-ticks")));
    }
}
