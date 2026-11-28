# Changelog

## [Unreleased]
Ukończone zadania od ostatniej wersji: 0/3

### feat
- Ratunek przed uduszeniem (`SuffocationRescueListener`): dla członków i coop wyspy obrażenia od duszenia w skale są anulowane, a wokół gracza wykopywane są 2 bloki; po teleporcie do świata wysp moduł sprawdza, czy gracz nie stoi w bloku, i go uwalnia. Nowa sekcja `suffocation-rescue` (config w wersji 6) i wiadomość `suffocation-rescued` (messages w wersji 3).

### refactor
- Drążenie miejsca na gracza wydzielone do `util/PlayerSpace`, używane przez ratunek teleportu i ratunek przed uduszeniem.

### feat
- Ratunek teleportu (`TeleportRescueListener`): gdy dom wyspy jest zasypany, SSB2 teleportował gracza na najwyższy blok kolumny, czyli na bedrockowe sklepienie. Teraz każdy teleport na sklepienie lub wyżej jest przekierowywany do domu wyspy, w którym moduł wykopuje 2 bloki na gracza (bloki wypadają jako itemy, bedrock zostaje) i stawia `main-block` pod nogami, gdy brak podłoża. Nowy klucz `teleport-rescue.enabled` (config w wersji 5) i wiadomość `teleport-rescued` (messages w wersji 2).

### docs
- Dodano `README.md` dla GitHuba: opis, funkcje, wymagania, szybki start, budowanie i linki do `docs.md` oraz `CHANGELOG.md`.

### refactor
- Dokończono zmianę nazwy na `SSB-CaveBlock`: nazwa modułu w SSB2 to `ssb-caveblock` (folder `plugins/SuperiorSkyblock2/modules/ssb-caveblock/`), uprawnienie `dccaveblock.roof.bypass` zmienione na `ssb-caveblock.roof.bypass`.

### refactor
- Usunięto obsługę starej kopii generatora `dcCaveBlock-generator.jar` (`ModuleInfo.LEGACY_GENERATOR_FILE`, `GeneratorInstaller#removeLegacyCopy`) – serwer zawsze stawiany jest od nowa.

### docs
- Usunięto z `docs.md` wzmianki o dawnej nazwie `dcCaveBlock` (aktualizacja ze starego jara i usuwanie starej kopii generatora).

### docs
- Usunięto wzmianki o starych schematach jaskiń z `config.yml`, `docs.md` i `CHANGELOG.md`.

### feat
- Schematy jaskiń w folderze modułu `modules/caveblock/schematic/`: domyślna jaskinia zapisuje się tam z jara, a przy starcie wszystkie schematy z tego folderu są kopiowane do `schematics/` SSB2, gdy ich brakuje albo się różnią (nowy klucz `blueprints.sync-schematics`, config w wersji 4).

### refactor
- `BlueprintInstaller` przemianowany na `SchematicInstaller`.

### feat
- Nowa domyślna jaskinia: schematy SSB2 `cave`, `cave_nether`, `cave_the_end` w jarze, instalowane do folderu `schematics` SSB2 (zastępują wcześniejsze jaskinie z blueprintów, usunięte z jara).
- Wzór menu `menu-island-creation.yml` z jedną pozycją „Domyślna jaskinia” (schemat `cave`).

### fix
- Schematy jaskini zawierają zapisane powietrze (1385 bloków wnętrza) – bez niego wnętrze wklejone w litą skałę zostawało zasypane. Schemat świata zwykłego ma nazwę `cave` (SSB2 nie używa sufiksu `_normal`).

### docs
- Usunięto wzmianki o BentoBox z komentarzy w kodzie, komunikatów błędów parsera i `config.yml`.

### refactor
- Usunięto tunele z szumu (`noise-caves`), ciecz w tunelach (`worlds.*.liquid`, `liquid-below-y`) i jaskinię startową (`start-cave`). Świat to lita skała z rudami, a jaskinię startową tworzy schemat wyspy. Config w wersji 3; migracja usuwa wycofane klucze ze starych plików (wpisy rud zostają).

### refactor
- Zmiana nazwy projektu z `dcCaveBlock` na `SSB-CaveBlock`: jar `SSB-CaveBlock-<wersja>.jar`, kopia generatora `SSB-CaveBlock-generator.jar` (stara `dcCaveBlock-generator.jar` jest usuwana przy starcie), nazwa loggera i nagłówki plików. Folder modułu (`modules/caveblock`) i uprawnienie `dccaveblock.roof.bypass` bez zmian.

### fix
- Świat podziurawiony tunelami zamiast litej skały: `noise-caves.enabled` domyślnie `false`, tak jak teren BentoBox CaveBlock (ok. 97% kamienia).
- Pionowy szyb od podłogi do sklepienia nad wyspą: SSB2 przy wklejaniu schematu przebudowuje chunki tylko etapem powierzchni generatora, a teren powstawał w etapie szumu. Teren, rudy, tunele i jaskinia startowa powstają teraz w `generateSurface`.
- Brak rud w chunkach wyspy: rudy są generowane w danych chunka zamiast w populatorze, którego SSB2 nie uruchamia przy przebudowie.

### feat
- Schematy jaskiń z blueprintów (z wersjami `_nether` i `_the_end`) zapisywane w folderze `schematics` SSB2.
- Parser blueprintów dla SSB2: bloki, zawartość pojemników, tabliczki, spawnery, moby i ramki; tabliczka `[spawn_here]` wyznacza dom wyspy.
- Import własnych plików `*.blueprint` wrzuconych do folderu `schematics` SSB2.
- Wzór menu wyboru jaskini `menu-island-creation.yml` w folderze modułu.
- Sekcja `blueprints` w `config.yml` (`install-defaults`, `import-blueprints`, `spawn-entities`), wersja configu 2.
- Moduł CaveBlock dla SuperiorSkyblock2: świat wysp wypełniony skałą z rudami, bedrockowa podłoga i sklepienie.
- Generator świata (`CaveChunkGenerator`) dla wymiarów normal/nether/the_end, konfigurowany w `config.yml` (bloki, biom, poziom sklepienia, ciecz, żyły rud).
- Automatyczna instalacja generatora w `plugins/SuperiorSkyblock2/world-generator/` przy starcie (z ostrzeżeniem o innych generatorach).
- Jaskinia startowa drążona w środku każdej wyspy z siatki SSB2 (oraz na 0,0), z konfigurowalną podłogą.
- Kręte tunele z szumu simplex, z cieczą w głębinach i strefą ochronną wokół wysp.
- Ochrona sklepienia: blokada stawiania bloków i teleportu perłą/chorusem ponad `roof-y` (bypass: `dccaveblock.roof.bypass`).
- `messages.yml` z kanałami message/message-list/actionbar/title/subtitle, MiniMessage i PlaceholderAPI.
- Przeładowanie przez `/is admin reload` (config, wiadomości i ustawienia generatora), migracja plików przez klucz `version`.
- Logi INFO/DEBUG/WARN przełączane w configu oraz linie `Detected: ...` dla SuperiorSkyblock2 i PlaceholderAPI.

### refactor
- `start-cave.enabled` domyślnie `false` (jaskinie z blueprintów drążą się same).

### build
- Projekt Gradle 9.9.1 (Java 25, Paper API `26.3.build.+`, SuperiorSkyblockAPI 2026.3), wersja `0.1.0-b1`.
- Podbicie wersji do `0.1.0-b2`.
- Podbicie wersji do `0.1.0-b3`.
- Podbicie wersji do `0.1.0-b4`.
- Podbicie wersji do `0.1.0-b5`.
- Podbicie wersji do `0.1.0-b6`.
