# WhisLog

Offline Android aplikace pro evidenci ochutnávek whiskey. Její značka kombinuje
sklenku Glencairn s pergamenem a starým opeřeným perem.

## MVP

- úvodní obrazovka s minimalistickou sklenkou Glencairn, pergamenem, opeřeným perem a názvem WhisLog
- seznam ochutnávek s vyhledáváním, seskupením podle data či potvrzené země a řazením podle hodnocení
- uživatelské označení ochutnávky oddělené od názvu lahve
- odhad palírny, země a stáří oddělený od skutečných údajů z etikety
- volitelné zobrazení uživatelského označení v seznamu ochutnávek
- skóre vůně, chuti, dozvuku a celkového dojmu
- poznámky ke všem částem degustace
- závěrečné volné poznámky na konci záznamu
- lokální fotografování etikety a offline rozpoznání textu s návrhy údajů o lahvi
- volitelná ilustrace lahve v seznamu ochutnávek s nastavitelným tvarem a barvou lahve i etikety; nezávislá na fotografii
- přibalený offline katalog metadat lahví Uisge Beatha pro našeptávání při psaní názvu lahve a vyhledání kandidátů podle OCR textu etikety; správu aktualizací a informace o zdrojích najdeš v Nastavení (CC BY 4.0; zatím bez obrazových referencí)
- volitelné skenování nebo ruční zadání čárového kódu EAN/UPC a online dohledání názvu, značky a objemu přes Open Food Facts (ODbL); údaje se doplní až po potvrzení a pouze do prázdných polí, fotografie se neodesílá
- vícenásobný výběr obilí a vlivu sudu, včetně odhadovaných surovin a sudů
- chuťové značky rozdělené do vlastních aromatických skupin
- popis vzhledu, aromatu, chuti, textury a dozvuku
- závěrečné zařazení stylu, sudu a původu
- české a anglické rozhraní s degustátorskou terminologií
- čtyři nastavitelné akcentové palety
- čistě bílé plochy ve světlém režimu a volitelný tmavý režim
- rozbalitelné degustační slovníky a vlastní položky opakovaně použitelné napříč ochutnávkami
- česko-anglické tipy k hodnocení u degustačních kapitol a jednotlivých polí
- klikací postupová linka pro přímý přechod mezi hlavními kapitolami ochutnávky
- celoobrazovkový formulář ochutnávky s návratem tlačítkem zpět
- samostatné pole pro osobní označení ochutnávky a skutečný název lahve
- vytváření, úprava a mazání záznamů
- uložení i neúplné ochutnávky; otevření záznamu zobrazí jen vyplněné údaje a tlačítko Upravit zpřístupní celý formulář
- lokální ukládání přes Room

- export a obnovení zálohy ochutnávek včetně fotografií lahví (Nastavení → Vytvořit zálohu / Obnovit ze zálohy)

Záloha je archiv ZIP bez šifrování; ukládejte ji na bezpečné místo. Při obnově
lze přidat pouze chybějící záznamy, nebo nahradit všechny současné ochutnávky.
Android může navíc podle nastavení zařízení zálohovat databázi, interní soubory
včetně fotografií a předvolby; pravidla aplikace toto zahrnutí výslovně
povolují pro cloudovou zálohu i přenos mezi zařízeními.
Migrace databáze zachovávají existující záznamy a přidávají jim stabilní
identifikátory připravené pro budoucí synchronizaci.

## Testovací porovnání whisky

Režim porovnání umožňuje současně vyhodnocovat až 3 whisky:

- po spuštění pomocí tlačítka `VS` zadá uživatel označení skleniček,
- každá sklenička má vlastní kompletní ochutnávkový formulář,
- levá svislá lišta umožňuje přepínat mezi skleničkami A, B a případně C,
- pozice skrolování zůstává při přepnutí stejná, takže lze vyplnit odpovídající
  sekci u všech lahví bez opakovaného hledání,
- všechny zápisy se po potvrzení uloží jako samostatné ochutnávky.

Tento režim je v současné verzi testovacím prototypem.

## Instalace pro testery

Podrobnosti najdete v [TESTING.md](TESTING.md). Souhrn pro okamžité použití:

- stáhněte [testovací APK v0.20-test2](https://github.com/Ziorgen/WhisLog/releases/tag/v0.20-test2) v sekci Assets,
- vyzkoušejte pouze APK určené pro tuto verzi,
- povolte instalaci z neznámých zdrojů pouze pro aplikaci, kterou používáte,
- při aktualizaci vytvořte zálohu přes **Nastavení → Vytvořit zálohu**,
- nahlaste problém s modelem telefonu, verzí Androidu, kroky reprodukce a snímkem obrazovky.

## Požadavky

- Android 8.0 nebo novější (API 26+),
- Android Studio s JDK 17,
- Android SDK 35.

## Vývoj a sestavení

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Výstupní APK: `app/build/outputs/apk/debug/app-debug.apk`

Další dokumenty:

- [CHANGELOG.md](CHANGELOG.md) – historie verzí,
- [TESTING.md](TESTING.md) – testovací a instalační pokyny,
- [PRIVACY.md](PRIVACY.md) – informace o soukromí a ukládání dat,
- [PLAY_RELEASE.md](PLAY_RELEASE.md) – postup a příprava publikace v Google Play.
