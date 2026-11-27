package pl.dcplugins.caveblock.config;

import org.bukkit.configuration.file.YamlConfiguration;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Supplier;

/**
 * Wczytywanie plików YAML z domyślnymi wartościami z jara i automatyczną migracją.
 */
public final class YamlFiles {

    private static final String VERSION_KEY = "version";
    /** Listy definiowane przez użytkownika - migracja nie dopisuje do nich usuniętych wpisów. */
    private static final String USER_LIST_MARKER = ".ores.";

    private YamlFiles() {
    }

    /**
     * Zapisuje plik z jara, jeśli go nie ma. Przy nowszej wersji domyślnej usuwa wycofane klucze
     * i dopisuje brakujące (wpisy rud użytkownika zostają). Ustawia wartości domyślne dla brakujących kluczy.
     */
    public static YamlConfiguration loadAndMigrate(File file, Supplier<InputStream> resource, ModuleLog log) {
        YamlConfiguration defaults = readResource(resource);

        if (!file.exists()) {
            copyResource(file, resource, log);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        int current = config.getInt(VERSION_KEY, 0);
        int latest = defaults.getInt(VERSION_KEY, 0);

        if (current < latest) {
            migrate(config, defaults);
            config.set(VERSION_KEY, latest);
            try {
                config.save(file);
                log.info("Zaktualizowano plik " + file.getName() + " do wersji " + latest + ".");
            } catch (IOException exception) {
                log.warn("Nie udało się zapisać zaktualizowanego pliku " + file.getName() + ": " + exception.getMessage());
            }
        }

        config.setDefaults(defaults);
        return config;
    }

    /**
     * Tylko odczyt (bez zapisu na dysk) - używane przez generator świata.
     */
    public static YamlConfiguration read(File file, Supplier<InputStream> resource) {
        YamlConfiguration defaults = readResource(resource);
        if (!file.exists()) {
            return defaults;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        config.setDefaults(defaults);
        return config;
    }

    private static void migrate(YamlConfiguration config, YamlConfiguration defaults) {
        // Usuń klucze wycofane z domyślnego pliku (np. dawna sekcja tuneli)
        for (String path : List.copyOf(config.getKeys(true))) {
            if (!path.equals(VERSION_KEY) && !path.contains(USER_LIST_MARKER) && !defaults.contains(path, true)) {
                config.set(path, null);
            }
        }

        // Dopisz nowe klucze
        for (String path : defaults.getKeys(true)) {
            if (config.contains(path, true) || path.contains(USER_LIST_MARKER)) {
                continue;
            }
            config.set(path, defaults.get(path));
            config.setComments(path, defaults.getComments(path));
            config.setInlineComments(path, defaults.getInlineComments(path));
        }
    }

    private static YamlConfiguration readResource(Supplier<InputStream> resource) {
        try (InputStream stream = resource.get()) {
            if (stream == null) {
                return new YamlConfiguration();
            }
            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            return new YamlConfiguration();
        }
    }

    private static void copyResource(File file, Supplier<InputStream> resource, ModuleLog log) {
        try (InputStream stream = resource.get()) {
            if (stream == null) {
                log.warn("Brak pliku " + file.getName() + " w jarze modułu.");
                return;
            }
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            Files.copy(stream, file.toPath());
        } catch (IOException exception) {
            log.warn("Nie udało się zapisać pliku " + file.getName() + ": " + exception.getMessage());
        }
    }
}
