package pl.dcplugins.caveblock.install;

import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Kopiuje jar modułu do plugins/SuperiorSkyblock2/world-generator/. SSB2 szuka tam klasy
 * generatora (rozszerzającej ChunkGenerator) i używa jej przy tworzeniu światów wysp.
 * Moduł ładuje się przed tworzeniem światów, więc kopia działa już przy tym samym starcie.
 */
public final class GeneratorInstaller {

    private static final String JAR_SUFFIX = ".jar";

    private final PluginModule module;
    private final ModuleLog log;

    public GeneratorInstaller(PluginModule module, ModuleLog log) {
        this.module = module;
        this.log = log;
    }

    public void install() {
        File source = module.getModuleFile();
        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        if (source == null || ssb == null) {
            log.warn("Nie można zlokalizować pliku modułu - skopiuj go ręcznie do plugins/"
                    + ModuleInfo.SSB_PLUGIN_NAME + "/" + ModuleInfo.GENERATOR_FOLDER + "/.");
            return;
        }

        File folder = new File(ssb.getDataFolder(), ModuleInfo.GENERATOR_FOLDER);
        File target = new File(folder, ModuleInfo.GENERATOR_FILE);
        warnAboutOtherGenerators(folder);

        try {
            Files.createDirectories(folder.toPath());
            if (target.exists() && Files.mismatch(source.toPath(), target.toPath()) == -1L) {
                log.debug("Generator w " + ModuleInfo.GENERATOR_FOLDER + " jest aktualny.");
                return;
            }
            Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            log.info("Zainstalowano generator CaveBlock w " + ModuleInfo.GENERATOR_FOLDER + "/" + ModuleInfo.GENERATOR_FILE + ".");
        } catch (IOException exception) {
            log.warn("Nie udało się skopiować generatora do " + ModuleInfo.GENERATOR_FOLDER
                    + " (" + exception.getMessage() + "). Skopiuj jar modułu ręcznie i zrestartuj serwer.");
        }
    }

    private void warnAboutOtherGenerators(File folder) {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(JAR_SUFFIX) && !name.equals(ModuleInfo.GENERATOR_FILE));
        if (files == null) {
            return;
        }
        for (File file : files) {
            log.warn("W folderze " + ModuleInfo.GENERATOR_FOLDER + " jest inny generator: " + file.getName()
                    + ". SSB2 użyje tylko jednego - usuń go, aby działał CaveBlock.");
        }
    }
}
