package pl.dcplugins.caveblock.config;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Sekcja "blueprints": schematy jaskiń modułu i import blueprintów (JSON).
 *
 * @param installDefaults  zapis domyślnej jaskini z jara do modules/ssb-caveblock/schematic/
 * @param syncSchematics   kopiowanie schematów z folderu modułu do folderu schematics SSB2
 * @param importBlueprints zamiana plików *.blueprint w folderze schematics SSB2 na schematy
 * @param spawnEntities    przywoływanie bytów zapisanych w blueprincie
 */
public record BlueprintSettings(boolean installDefaults, boolean syncSchematics, boolean importBlueprints,
                                boolean spawnEntities) {

    static BlueprintSettings parse(ConfigurationSection section) {
        return new BlueprintSettings(
                section.getBoolean("install-defaults"),
                section.getBoolean("sync-schematics"),
                section.getBoolean("import-blueprints"),
                section.getBoolean("spawn-entities"));
    }
}
