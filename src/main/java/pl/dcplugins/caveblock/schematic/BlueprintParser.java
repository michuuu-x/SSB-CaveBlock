package pl.dcplugins.caveblock.schematic;

import com.bgsoftware.superiorskyblock.api.schematic.Schematic;
import com.bgsoftware.superiorskyblock.api.schematic.parser.SchematicParseException;
import com.bgsoftware.superiorskyblock.api.schematic.parser.SchematicParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.util.ModuleLog;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Parser schematów SSB2 rozpoznający blueprinty (JSON spakowany GZIP-em w folderze schematics).
 * Dla innych plików rzuca {@link SchematicParseException}, więc SSB2 próbuje swoich parserów.
 */
public final class BlueprintParser implements SchematicParser {

    private static final String BLOCKS_KEY = "blocks";

    private final ModuleLog log;
    private final BlueprintPaster paster;

    public BlueprintParser(ConfigService config, ModuleLog log) {
        this.log = log;
        this.paster = new BlueprintPaster(config, log);
    }

    @Override
    public Schematic parseSchematic(DataInputStream inputStream, String schematicName) throws SchematicParseException {
        String json = readJson(inputStream);

        JsonObject root;
        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject() || !element.getAsJsonObject().has(BLOCKS_KEY)) {
                throw new SchematicParseException("To nie jest blueprint.");
            }
            root = element.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            throw new SchematicParseException("Nieprawidłowy JSON blueprintu: " + exception.getMessage());
        }

        Blueprint blueprint = new BlueprintReader(log).read(schematicName, root);
        log.debug("Wczytano blueprint " + schematicName + " (" + blueprint.blocks().size() + " bloków).");
        return new BlueprintSchematic(schematicName, blueprint, paster);
    }

    private static String readJson(DataInputStream inputStream) throws SchematicParseException {
        byte[] bytes;
        try {
            bytes = inputStream.readAllBytes();
        } catch (IOException exception) {
            throw new SchematicParseException("Nie można odczytać pliku: " + exception.getMessage());
        }

        int first = 0;
        while (first < bytes.length && Character.isWhitespace(bytes[first])) {
            first++;
        }
        if (first >= bytes.length || bytes[first] != '{') {
            throw new SchematicParseException("To nie jest blueprint.");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
