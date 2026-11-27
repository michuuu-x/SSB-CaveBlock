package pl.dcplugins.caveblock.hook;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Opcjonalna integracja z PlaceholderAPI. Bez PlaceholderAPI zwraca tekst bez zmian.
 */
public final class PlaceholderApiHook {

    public static final String PLUGIN_NAME = "PlaceholderAPI";

    /**
     * Sprawdzane przy każdym użyciu, bo moduł startuje przed włączeniem PlaceholderAPI.
     */
    public boolean available() {
        return Bukkit.getPluginManager().isPluginEnabled(PLUGIN_NAME);
    }

    public String version() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(PLUGIN_NAME);
        return plugin != null ? plugin.getPluginMeta().getVersion() : "";
    }

    public String apply(Player player, String text) {
        if (text == null || player == null || !available()) {
            return text;
        }
        try {
            return PlaceholderAPI.setPlaceholders(player, text);
        } catch (NoClassDefFoundError error) {
            return text;
        }
    }
}
