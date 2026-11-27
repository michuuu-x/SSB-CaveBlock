# SSB-CaveBlock

Moduł (addon) **CaveBlock** dla **[SuperiorSkyblock2](https://github.com/BG-Software-LLC/SuperiorSkyblock2)**.
Zamienia pustkę świata wysp w lity podziemny świat: każda wyspa startuje w jaskini wydrążonej
w skale pełnej rud, a teren wyspy to obszar do kopania.

## Funkcje

- **Generator świata** – lita skała z rudami, podłoga i sklepienie z bedrocka, osobno dla świata zwykłego, netheru i endu.
- **Automatyczna instalacja** – moduł sam kopiuje swój generator do folderu `world-generator` SSB2.
- **Domyślna jaskinia** – gotowe schematy dla wszystkich wymiarów, synchronizowane do folderu `schematics` SSB2.
- **Blueprinty** – import jaskiń w formacie JSON (`*.blueprint`) jako zwykłych schematów SSB2.
- **Ochrona sklepienia** – blokada budowania i teleportu ponad sklepienie jaskini.
- **Pełna konfiguracja** – bloki, rudy, biomy i wiadomości (MiniMessage, kolory hex, PlaceholderAPI).

## Wymagania

| | Wersja |
|---|---|
| Serwer | Paper 26.3+ |
| Java | 25 |
| SuperiorSkyblock2 | 2026.3+ |
| PlaceholderAPI | opcjonalnie |

## Szybki start

1. Wgraj `SSB-CaveBlock-<wersja>.jar` do `plugins/SuperiorSkyblock2/modules/`.
2. Uruchom serwer – generator i domyślna jaskinia zainstalują się same.
3. Skopiuj `plugins/SuperiorSkyblock2/modules/ssb-caveblock/menu-island-creation.yml`
   do `plugins/SuperiorSkyblock2/menus/island-creation.yml` i wpisz `/is admin reload`.

> Generator działa tylko dla nowych chunków – zacznij na czystym serwerze albo usuń stare światy wysp SSB2.

## Dokumentacja

Pełny opis instalacji, konfiguracji, schematów, uprawnień i placeholderów: **[docs.md](docs.md)**.
Historia zmian: **[CHANGELOG.md](CHANGELOG.md)**.

## Budowanie

```bash
./gradlew clean build
```

Gotowy plik: `build/libs/SSB-CaveBlock-<wersja>.jar`.

## Licencja

[MIT](LICENSE)
