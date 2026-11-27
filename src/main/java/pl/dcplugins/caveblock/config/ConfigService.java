package pl.dcplugins.caveblock.config;

import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.configuration.file.YamlConfiguration;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.File;

/**
 * Pliki modułu: config.yml i messages.yml (zapis domyślnych, migracja, przeładowanie).
 */
public final class ConfigService {

    private final PluginModule module;
    private final ModuleLog log;
    private volatile CaveSettings settings;
    private volatile YamlConfiguration messages;

    public ConfigService(PluginModule module, ModuleLog log) {
        this.module = module;
        this.log = log;
        reload();
    }

    public void reload() {
        YamlConfiguration config = load(ModuleInfo.CONFIG_FILE);
        settings = CaveSettings.parse(config, log::warn);
        log.apply(settings.logging());
        messages = load(ModuleInfo.MESSAGES_FILE);
    }

    public CaveSettings settings() {
        return settings;
    }

    public YamlConfiguration messages() {
        return messages;
    }

    private YamlConfiguration load(String fileName) {
        File file = new File(module.getModuleFolder(), fileName);
        return YamlFiles.loadAndMigrate(file, () -> module.getResource(fileName), log);
    }
}
