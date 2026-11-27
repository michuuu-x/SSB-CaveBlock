package pl.dcplugins.caveblock.util;

import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import pl.dcplugins.caveblock.config.LoggingSettings;

/**
 * Logger modułu z poziomami INFO/DEBUG/WARN przełączanymi w config.yml.
 */
public final class ModuleLog {

    private static final String LOGGER_NAME = "SSB-CaveBlock";
    private static final String DETECTED_FORMAT =
            "<#FFAC27>Detected<dark_gray>:</dark_gray> <color:#05fa11><plugin> <dark_gray>(</dark_gray><white><version><dark_gray>)</dark_gray>";

    private final ComponentLogger logger = ComponentLogger.logger(LOGGER_NAME);
    private volatile LoggingSettings levels = LoggingSettings.DEFAULT;

    public void apply(LoggingSettings levels) {
        this.levels = levels;
    }

    public void info(String message) {
        if (levels.info()) {
            logger.info(message);
        }
    }

    public void debug(String message) {
        if (levels.debug()) {
            logger.info("[DEBUG] " + message);
        }
    }

    public void warn(String message) {
        if (levels.warn()) {
            logger.warn(message);
        }
    }

    public void detected(String plugin, String version) {
        if (levels.info()) {
            logger.info(MiniMessage.miniMessage().deserialize(DETECTED_FORMAT,
                    Placeholder.unparsed("plugin", plugin),
                    Placeholder.unparsed("version", version)));
        }
    }
}
