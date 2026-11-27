package pl.dcplugins.caveblock.install;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import pl.dcplugins.caveblock.generator.CaveChunkGenerator;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Łączy moduł z aktywnym generatorem. Generator żyje w class loaderze SSB2 (folder world-generator),
 * więc jest rozpoznawany po nazwie klasy, a przeładowywany refleksją.
 */
public final class GeneratorBridge {

    private final ModuleLog log;

    public GeneratorBridge(ModuleLog log) {
        this.log = log;
    }

    /**
     * Ostrzega, jeśli żaden świat wysp nie używa generatora CaveBlock.
     */
    public void verifyActive(SuperiorSkyblock plugin) {
        boolean active = Bukkit.getWorlds().stream()
                .filter(world -> plugin.getGrid().isIslandsWorld(world))
                .anyMatch(world -> isCaveGenerator(world.getGenerator()));
        if (!active) {
            log.warn("Generator CaveBlock nie jest aktywny w świecie wysp. Upewnij się, że jest w folderze "
                    + "world-generator SSB2 i zrestartuj serwer.");
        }
    }

    /**
     * Przeładowuje ustawienia generatora po /is admin reload.
     */
    public void reloadGenerators() {
        Set<ChunkGenerator> reloaded = Collections.newSetFromMap(new IdentityHashMap<>());
        for (World world : Bukkit.getWorlds()) {
            ChunkGenerator generator = world.getGenerator();
            if (isCaveGenerator(generator) && reloaded.add(generator)) {
                reload(generator);
            }
        }
    }

    private void reload(ChunkGenerator generator) {
        try {
            generator.getClass().getMethod(CaveChunkGenerator.RELOAD_METHOD).invoke(generator);
            log.debug("Przeładowano ustawienia generatora CaveBlock.");
        } catch (ReflectiveOperationException exception) {
            log.warn("Nie udało się przeładować generatora CaveBlock: " + exception.getMessage());
        }
    }

    private static boolean isCaveGenerator(ChunkGenerator generator) {
        return generator != null && generator.getClass().getName().equals(CaveChunkGenerator.class.getName());
    }
}
