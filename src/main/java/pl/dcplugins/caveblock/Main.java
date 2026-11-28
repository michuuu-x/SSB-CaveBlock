package pl.dcplugins.caveblock;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.commands.SuperiorCommand;
import com.bgsoftware.superiorskyblock.api.modules.ModuleLoadTime;
import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.hook.PlaceholderApiHook;
import pl.dcplugins.caveblock.install.GeneratorBridge;
import pl.dcplugins.caveblock.install.GeneratorInstaller;
import pl.dcplugins.caveblock.listener.RoofListener;
import pl.dcplugins.caveblock.listener.SuffocationRescueListener;
import pl.dcplugins.caveblock.listener.TeleportRescueListener;
import pl.dcplugins.caveblock.message.MessagesService;
import pl.dcplugins.caveblock.schematic.SchematicInstaller;
import pl.dcplugins.caveblock.schematic.BlueprintParser;
import pl.dcplugins.caveblock.util.ModuleLog;

/**
 * Moduł CaveBlock dla SuperiorSkyblock2 (plugins/SuperiorSkyblock2/modules/).
 */
public final class Main extends PluginModule {

    private static final SuperiorCommand[] NO_COMMANDS = new SuperiorCommand[0];

    private final ModuleLog log = new ModuleLog();
    private ConfigService config;
    private PlaceholderApiHook placeholderApi;
    private GeneratorBridge generatorBridge;
    private Listener[] listeners;
    private boolean integrationsLogged;

    public Main() {
        super(ModuleInfo.MODULE_NAME, ModuleInfo.AUTHOR);
    }

    /**
     * Przed tworzeniem światów - generator musi być w world-generator, zanim SSB2 go wczyta.
     */
    @Override
    public ModuleLoadTime getLoadTime() {
        return ModuleLoadTime.BEFORE_WORLD_CREATION;
    }

    @Override
    public void onEnable(SuperiorSkyblock plugin) {
        config = new ConfigService(this, log);
        placeholderApi = new PlaceholderApiHook();
        generatorBridge = new GeneratorBridge(log);

        if (config.settings().autoInstallGenerator()) {
            new GeneratorInstaller(this, log).install();
        }

        // Przed wczytaniem schematów przez SSB2 (to dzieje się po tworzeniu światów)
        new SchematicInstaller(this, log).install(config.settings().blueprints());
        plugin.getSchematics().registerSchematicParser(new BlueprintParser(config, log));

        MessagesService messages = new MessagesService(config, placeholderApi);
        listeners = new Listener[]{
                new RoofListener(plugin, config, messages),
                new TeleportRescueListener(plugin, config, messages),
                new SuffocationRescueListener(plugin, config, messages)
        };
    }

    /**
     * Wywoływane po utworzeniu światów i wczytaniu danych SSB2.
     */
    @Override
    public void loadData(SuperiorSkyblock plugin) {
        if (integrationsLogged) {
            return;
        }
        integrationsLogged = true;
        logDetectedIntegrations();
        generatorBridge.verifyActive(plugin);
    }

    @Override
    public void onReload(SuperiorSkyblock plugin) {
        config.reload();
        generatorBridge.reloadGenerators();
    }

    @Override
    public void onDisable(SuperiorSkyblock plugin) {
        // Brak zadań i zasobów do zamknięcia
    }

    @Override
    public Listener[] getModuleListeners(SuperiorSkyblock plugin) {
        return listeners;
    }

    @Override
    public SuperiorCommand[] getSuperiorCommands(SuperiorSkyblock plugin) {
        return NO_COMMANDS;
    }

    @Override
    public SuperiorCommand[] getSuperiorAdminCommands(SuperiorSkyblock plugin) {
        return NO_COMMANDS;
    }

    private void logDetectedIntegrations() {
        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        if (ssb != null) {
            log.detected(ssb.getName(), ssb.getPluginMeta().getVersion());
        }
        if (placeholderApi.available()) {
            log.detected(PlaceholderApiHook.PLUGIN_NAME, placeholderApi.version());
        }
    }
}
