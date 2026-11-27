package pl.dcplugins.caveblock.generator;

import pl.dcplugins.caveblock.config.CaveSettings;

/**
 * Wszystko, czego generator potrzebuje do jednego chunka. Podmieniane w całości przy przeładowaniu.
 *
 * @param islandHeight wysokość wysp z config.yml SSB2 ("island-height") - punkt spawnu świata
 */
record GeneratorState(CaveSettings settings, int islandHeight) {
}
