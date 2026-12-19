# Testování a instalace APK

## Podporované prostředí

- Android 8.0 nebo novější,
- minimálně 2 GB RAM je doporučené,
- přístup ke internetu není nutný pro základní funkce,
- skenování čárového kódu a OCR mohou vyžadovat Google Play services.

## Instalace testovacího APK

1. Stáhněte přílohu `.apk` z GitHub Release.
2. Na telefonu otevřete stažený soubor.
3. Povolte instalaci z tohoto zdroje pouze tehdy, pokud instalaci důvěřujete.
4. Ověřte název aplikace **WhisLog** a pokračujte instalací.
5. Před instalací nové verze vytvořte zálohu přes **Nastavení → Vytvořit zálohu**.

APK určené pro testery není vhodné pro publikaci do Google Play. Aktivní APK pro
Play musí být podepsané produkčním klíčem a distribuované jako `.aab`.

## Kontrolní seznam testování

### Základní provoz

- vytvoření, úprava a smazání ochutnávky,
- vyhledávání, seskupení a řazení,
- změna jazyka, motivu a akcentové barvy,
- tvorba a obnovení zálohy,
- otočení zařízení při formuláři ochutnávky.

### Porovnání whisky

- spuštění režimu pomocí tlačítka `VS`,
- zadání označení A a B,
- přidání volitelné třetí skleničky,
- přepínání na Nose, Palate, Finish a Finální poznámky,
- zachování pozice skrolování při přepnutí lahve,
- neztráta vyplněných polí při přepnutí,
- úspěšné uložení všech ochutnávek.

### Fotografie a skenování

- přidání fotografie lahve,
- OCR etikety,
- ruční nebo skenovaný čárový kód,
- ověření, že doplnění dat nezmění jiná neprázdná pole,
- obnovení zálohy obsahující fotografie.

## Jak nahlásit chybu

Přiložte ideálně:

- verzi aplikace,
- model telefonu,
- verzi Androidu,
- svislou nebo vodorovnou orientaci,
- kroky reprodukce,
- očekávaný výsledek,
- skutečný výsledek,
- snímek obrazovky nebo krátké video.

U kritické chyby přiložte také zálohu, ale nijak v ní nesdílejte soukromé údaje,
které nejsou pro reprodukci potřeba.

## Bezpečnost testovacího APK

- ověřte SHA-256 checksum uvedený u Release,
- stahujte APK pouze z oficiálního GitHub Release,
- neinstalujte neověřený build získaný mimo uvedený zdroj,
- neinstalujte produkční vydání, pokud je potřeba, aby byl vývojový klíč použitelný.
