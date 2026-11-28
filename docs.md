# SSB-CaveBlock

Moduł (addon) **CaveBlock** dla **SuperiorSkyblock2** (Paper 26.3+, Java 25).
Zamienia pustkę świata wysp w lity podziemny świat: skała z rudami oraz podłoga
i sklepienie z bedrocka. Każda wyspa startuje w jaskini ze schematu („domyślna
jaskinia”), a jej teren (granica wyspy SSB2) to obszar do kopania.

## Instalacja

1. Wgraj `SSB-CaveBlock-<wersja>.jar` do `plugins/SuperiorSkyblock2/modules/`.
2. Uruchom serwer. Moduł sam skopiuje się do `plugins/SuperiorSkyblock2/world-generator/SSB-CaveBlock-generator.jar`
   (SSB2 ładuje stamtąd generator świata wysp) i zadziała już przy tym starcie.
3. **Generator działa tylko dla nowych chunków.** Na istniejącym serwerze usuń stare światy wysp
   SSB2 (i dane wysp) albo zacznij na czystym serwerze.
4. W folderze `world-generator` nie może być innego generatora (np. AcidIslands) – SSB2 użyje tylko jednego.
   Moduł ostrzega o tym w konsoli.

Po aktualizacji jara modułu kopia w `world-generator` jest podmieniana automatycznie przy starcie.
Wyłączenie `auto-install-generator` = kopiujesz jar ręcznie.

5. Menu tworzenia wyspy z jedną „Domyślną jaskinią”: skopiuj `plugins/SuperiorSkyblock2/modules/ssb-caveblock/menu-island-creation.yml`
   do `plugins/SuperiorSkyblock2/menus/` pod nazwą `island-creation.yml` (zastępując oryginał) i wpisz `/is admin reload`.

## Schematy jaskiń

Schematy modułu są w **`plugins/SuperiorSkyblock2/modules/ssb-caveblock/schematic/`**. Przy starcie moduł:
1. zapisuje tam **domyślną jaskinię** z jara (jeśli plików jeszcze nie ma),
2. kopiuje wszystkie pliki `*.schematic` z tego folderu do `plugins/SuperiorSkyblock2/schematics/`,
   jeśli ich tam brakuje albo się różnią (`sync-schematics`). SSB2 wczytuje schematy tylko z tego folderu.

Aby podmienić jaskinię, wrzuć plik do `modules/ssb-caveblock/schematic/` i zrestartuj serwer –
nie edytuj kopii w `schematics/`, bo zostanie nadpisana.

Domyślna jaskinia:

| Plik | Wymiar | Zawartość |
|---|---|---|
| `cave.schematic` | świat zwykły | kamienna jaskinia z trawą i pochodniami |
| `cave_nether.schematic` | nether | jaskinia z netherracku i warped nylium |
| `cave_the_end.schematic` | end | jaskinia z end stone i purpuru |

- **Nazewnictwo SSB2:** schemat dla świata zwykłego nie ma sufiksu (`cave`), pozostałe wymiary to
  `cave_nether` i `cave_the_end`. Sufiks `_normal` nie jest używany.
- **Schemat musi zawierać powietrze.** Świat to lita skała, a SSB2 przy wklejaniu odtwarza chunki generatorem –
  wnętrze bez zapisanego powietrza zostałoby zasypane. Własne jaskinie zapisuj komendą
  `/is admin schematic <nazwa> true` (`true` = zapisz powietrze).
- Usunięty domyślny schemat wraca przy restarcie – aby tego uniknąć, ustaw `blueprints.install-defaults: false`.

### Blueprinty (JSON)
Moduł czyta też blueprinty (pliki JSON `*.blueprint`) jako zwykłe schematy SSB2:
- **Import:** wrzuć plik `nazwa.blueprint` do `plugins/SuperiorSkyblock2/schematics/` i zrestartuj serwer.
  Moduł zamieni go na schemat `nazwa` (oryginał trafi do `modules/ssb-caveblock/imported-blueprints/`).
  Wersje dla wymiarów nazwij `nazwa_nether.blueprint` i `nazwa_the_end.blueprint`.
- Tabliczka z pierwszą linią `[spawn_here]` to miejsce pojawienia się gracza (dom wyspy); sama tabliczka nie jest stawiana.
  Bez tabliczki dom trafia w najbliższe bezpieczne miejsce przy środku wyspy.
- Wklejane są też: zawartość skrzyń, tabliczki, spawnery oraz moby, wózki i ramki (`spawn-entities`).

## Jak to działa

| Element | Opis |
|---|---|
| Teren | Warstwy: `floor-block` (najniżej) → `deep-block` (poniżej `deep-below-y`) → `main-block` → `roof-block` na `roof-y`. Powyżej sklepienia powietrze. |
| Rudy | Żyły (`ores`) zastępują tylko `main-block` (`material`) i `deep-block` (`deep-material`). |
| Lita skała | Bez tuneli i jaskiń – jak w BentoBox CaveBlock. Jedyną wolną przestrzenią jest jaskinia ze schematu wyspy. |
| Schematy SSB2 | Gdy SSB2 wkleja swój schemat, przebudowuje chunki wyspy generatorem – teren i rudy są odtwarzane, więc nie powstaje pusty szyb. |
| Wymiary | `normal`, `nether`, `the_end` – osobne bloki, rudy, biom i sklepienie. Generator SSB2 obsługuje wszystkie wymiary wysp. |
| Ochrona sklepienia | Gdy `roof-y` jest niżej niż limit świata: blokada stawiania bloków i teleportu perłą/chorusem ponad sklepienie. |
| Ratunek teleportu | Gdy dom wyspy jest zasypany, SSB2 teleportuje gracza na najwyższy blok w kolumnie, czyli na bedrockowe sklepienie. Moduł przekierowuje każdy teleport na sklepienie (lub wyżej) do domu wyspy: wykopuje 2 bloki na gracza (bloki wypadają jako itemy, bedrock zostaje) i stawia `main-block` pod nogami, jeśli brak podłoża (`teleport-rescue`). |
| Ratunek przed uduszeniem | Członkowie i coop wyspy, na której stoją: obrażenia od duszenia w skale są anulowane, a wokół gracza wykopywane są 2 bloki (bloki wypadają jako itemy, bedrock zostaje). Dodatkowo `teleport-check-delay-ticks` po każdym teleporcie do świata wysp moduł sprawdza, czy gracz nie stoi w bloku, i w razie potrzeby go uwalnia (`suffocation-rescue`). |

## Komendy

Brak – moduł nie dodaje komend. Przeładowanie: globalne `/is admin reload` SSB2
(przeładowuje `config.yml`, `messages.yml` i ustawienia generatora).

| Co przeładowuje `/is admin reload` | Uwagi |
|---|---|
| `messages.yml`, `logging`, `roof-protection`, `teleport-rescue`, `suffocation-rescue` | od razu |
| `worlds.*` | tylko nowe chunki |
| `worlds.*.biome` | wymaga restartu (lista biomów świata jest ustalana przy jego tworzeniu) |
| `auto-install-generator` | przy następnym starcie |

## Uprawnienia

| Uprawnienie | Domyślnie | Opis |
|---|---|---|
| `ssb-caveblock.roof.bypass` | OP | Pomija ochronę sklepienia (stawianie bloków i teleport ponad `roof-y`). |

Moduł SSB2 nie jest osobnym pluginem Paper, więc nie ma `paper-plugin.yml` – uprawnienie nadaj
bezpośrednio w LuckPerms (`/lp group <grupa> permission set ssb-caveblock.roof.bypass true`).

## Pliki

Folder: `plugins/SuperiorSkyblock2/modules/ssb-caveblock/`

| Plik | Zawartość |
|---|---|
| `schematic/` | schematy jaskiń modułu (źródło kopii w `schematics/` SSB2) |
| `menu-island-creation.yml` | wzór menu wyboru jaskini do skopiowania do `menus/island-creation.yml` SSB2 |
| `imported-blueprints/` | oryginały zaimportowanych plików `.blueprint` |
| `config.yml` | logi, auto-instalacja generatora, `blueprints`, `roof-protection`, `teleport-rescue`, `suffocation-rescue`, `worlds.<wymiar>` (bloki, biom, sklepienie, rudy) |
| `messages.yml` | `prefix`, `roof-build-denied`, `roof-teleport-denied`, `teleport-rescued`, `suffocation-rescued` (kanały: message, message-list, actionbar, title, subtitle + czasy) |

Oba pliki mają klucz `version` – nowe klucze są dopisywane automatycznie (bez przywracania usuniętych rud).

### Rudy (`worlds.<wymiar>.ores.<nazwa>`)

| Klucz | Opis |
|---|---|
| `material` | Blok wstawiany w `main-block` (opcjonalny) |
| `deep-material` | Blok wstawiany w `deep-block` (opcjonalny) |
| `min-y` / `max-y` | Zakres wysokości żył |
| `veins` | Liczba prób żyły na chunk |
| `size` | Maksymalna liczba bloków w żyle |

## Placeholdery w wiadomościach

| Placeholder | Gdzie | Opis |
|---|---|---|
| `<roof>` | `roof-build-denied`, `roof-teleport-denied` | Poziom Y sklepienia |
| `<prefix>` | `message-list` | Prefiks modułu |

PlaceholderAPI (opcjonalnie) działa we wszystkich wiadomościach.

## Wskazówki

- Ustaw w configu SSB2 rozsądne `island-height` (np. 100) – musi być poniżej `roof-y`.
