package pl.dcplugins.caveblock.schematic;

import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.config.BlueprintSettings;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPOutputStream;

/**
 * Schematy jaskiń modułu. Źródłem jest folder modułu (modules/ssb-caveblock/schematic/), a SSB2 wczytuje
 * schematy tylko z plugins/SuperiorSkyblock2/schematics/, więc moduł:
 * <ul>
 *     <li>zapisuje domyślną jaskinię z jara do folderu modułu,</li>
 *     <li>synchronizuje schematy z folderu modułu do folderu SSB2,</li>
 *     <li>zamienia surowe pliki *.blueprint w folderze SSB2 na schematy (SSB2 czyta tylko pliki GZIP).</li>
 * </ul>
 */
public final class SchematicInstaller {

    private static final String SSB_SCHEMATICS_FOLDER = "schematics";
    private static final String MODULE_SCHEMATICS_FOLDER = "schematic";
    private static final String SCHEMATIC_SUFFIX = ".schematic";
    private static final String BLUEPRINT_SUFFIX = ".blueprint";
    private static final String RESOURCE_FOLDER = "schematics/";
    private static final String IMPORTED_FOLDER = "imported-blueprints";
    private static final String MENU_EXAMPLE = "menu-island-creation.yml";

    /**
     * Domyślna jaskinia (schematy SSB2 w jarze, zapisane z powietrzem). Bez sufiksu = świat zwykły,
     * _nether / _the_end = pozostałe wymiary (konwencja SSB2).
     */
    private static final List<String> DEFAULT_SCHEMATICS = List.of("cave", "cave_nether", "cave_the_end");

    private final PluginModule module;
    private final ModuleLog log;

    public SchematicInstaller(PluginModule module, ModuleLog log) {
        this.module = module;
        this.log = log;
    }

    public void install(BlueprintSettings settings) {
        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        if (ssb == null) {
            return;
        }
        File moduleFolder = new File(module.getModuleFolder(), MODULE_SCHEMATICS_FOLDER);
        File ssbFolder = new File(ssb.getDataFolder(), SSB_SCHEMATICS_FOLDER);

        try {
            Files.createDirectories(moduleFolder.toPath());
            Files.createDirectories(ssbFolder.toPath());
            if (settings.installDefaults()) {
                saveDefaults(moduleFolder);
            }
            if (settings.syncSchematics()) {
                syncSchematics(moduleFolder, ssbFolder);
            }
            if (settings.importBlueprints()) {
                importBlueprints(ssbFolder);
            }
            saveMenuExample();
        } catch (IOException exception) {
            log.warn("Nie udało się przygotować schematów jaskiń: " + exception.getMessage());
        }
    }

    /** Zapisuje domyślną jaskinię z jara do folderu modułu (tylko brakujące pliki). */
    private void saveDefaults(File moduleFolder) throws IOException {
        int saved = 0;
        for (String name : DEFAULT_SCHEMATICS) {
            File target = new File(moduleFolder, name + SCHEMATIC_SUFFIX);
            if (target.exists()) {
                continue;
            }
            try (InputStream source = module.getResource(RESOURCE_FOLDER + name + SCHEMATIC_SUFFIX)) {
                if (source == null) {
                    log.warn("Brak schematu " + name + " w jarze modułu.");
                    continue;
                }
                Files.copy(source, target.toPath());
                saved++;
            }
        }
        if (saved > 0) {
            log.info("Zapisano " + saved + " domyślnych schematów jaskini w modules/" + ModuleInfo.MODULE_NAME
                    + "/" + MODULE_SCHEMATICS_FOLDER + "/.");
        }
    }

    /** Kopiuje schematy z folderu modułu do folderu SSB2, gdy ich tam brakuje albo się różnią. */
    private void syncSchematics(File moduleFolder, File ssbFolder) throws IOException {
        File[] schematics = moduleFolder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(SCHEMATIC_SUFFIX));
        if (schematics == null) {
            return;
        }

        int synced = 0;
        for (File schematic : schematics) {
            Path target = new File(ssbFolder, schematic.getName().toLowerCase(Locale.ROOT)).toPath();
            if (Files.exists(target) && Files.mismatch(schematic.toPath(), target) == -1L) {
                continue;
            }
            Files.copy(schematic.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Zsynchronizowano schemat " + schematic.getName() + " do " + SSB_SCHEMATICS_FOLDER + "/.");
            synced++;
        }
        if (synced > 0) {
            log.info("Zsynchronizowano " + synced + " schematów jaskiń do " + SSB_SCHEMATICS_FOLDER + "/ SuperiorSkyblock2.");
        }
    }

    private void importBlueprints(File ssbFolder) throws IOException {
        File[] blueprints = ssbFolder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(BLUEPRINT_SUFFIX));
        if (blueprints == null || blueprints.length == 0) {
            return;
        }

        Path imported = new File(module.getModuleFolder(), IMPORTED_FOLDER).toPath();
        Files.createDirectories(imported);
        for (File blueprint : blueprints) {
            String fileName = blueprint.getName();
            String schematicName = fileName.substring(0, fileName.length() - BLUEPRINT_SUFFIX.length()).toLowerCase(Locale.ROOT);
            try (InputStream source = Files.newInputStream(blueprint.toPath())) {
                writeGzip(source, new File(ssbFolder, schematicName + SCHEMATIC_SUFFIX).toPath());
            }
            Files.move(blueprint.toPath(), imported.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            log.info("Zaimportowano blueprint " + fileName + " jako schemat '" + schematicName + "'.");
        }
    }

    private void saveMenuExample() throws IOException {
        File target = new File(module.getModuleFolder(), MENU_EXAMPLE);
        if (target.exists()) {
            return;
        }
        try (InputStream source = module.getResource(MENU_EXAMPLE)) {
            if (source != null) {
                Files.createDirectories(module.getModuleFolder().toPath());
                Files.copy(source, target.toPath());
            }
        }
    }

    private static void writeGzip(InputStream source, Path target) throws IOException {
        try (OutputStream output = new GZIPOutputStream(Files.newOutputStream(target))) {
            source.transferTo(output);
        }
    }
}
