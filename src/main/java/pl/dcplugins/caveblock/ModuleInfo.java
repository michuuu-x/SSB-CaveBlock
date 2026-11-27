package pl.dcplugins.caveblock;

/**
 * Stałe wspólne dla modułu i generatora świata (który działa w osobnym class loaderze SSB2).
 */
public final class ModuleInfo {

    /** Nazwa modułu w SSB2 = nazwa folderu plugins/SuperiorSkyblock2/modules/&lt;nazwa&gt;. */
    public static final String MODULE_NAME = "ssb-caveblock";
    public static final String AUTHOR = "DcPlugins";
    public static final String CONFIG_FILE = "config.yml";
    public static final String MESSAGES_FILE = "messages.yml";
    public static final String SSB_PLUGIN_NAME = "SuperiorSkyblock2";
    /** Folder SSB2, z którego ładowany jest generator świata wysp. */
    public static final String GENERATOR_FOLDER = "world-generator";
    /** Nazwa kopii modułu w folderze world-generator. */
    public static final String GENERATOR_FILE = "SSB-CaveBlock-generator.jar";
    /** Folder modułów SSB2 (względem folderu pluginu). */
    public static final String MODULES_FOLDER = "modules";

    private ModuleInfo() {
    }
}
