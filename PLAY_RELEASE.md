# Příprava distribuce přes Google Play

## Aktuální stav

- Projekt je verzovaný jako `0.20` / `versionCode 20`.
- Testovací Release obsahuje APK pro distribuci testerům.
- Soubor `app-release.aab` je připravený jako sestavení pro Google Play.
- Aktuální AAB není vhodné označit jako finální produkční vydání, pokud nebyl
  vytvořen samostatný produkční release-key.

## Co vlastníkem Play distribučního účtu

1. Dokončit registraci Google Play Developer účtu.
2. Vytvořit aplikaci a nastavit název **WhisLog**.
3. Vybrat českou a anglickou obchodní lokalizaci.
4. Odeslat privacy policy dostupnou z veřejné URL.
5. Vyplnit formuláře App access, Ads, Content rating, Target audience,
   Data safety, Content declarations a Financial features.
6. Nahrát alespoň jeden APK nebo AAB do Internal testing.

## Podpisové klíče

Pro produkční vydání se doporučuje:

- vytvořit nový soukromý upload keystore,
- uložit ho mimo zdrojový repozitář,
- uložit hesla do spravovaného password manageru,
- uložit zálohu keystoru na zabezpečené oddělené místo,
- do Play zaregistrovat aplikaci u Play App Signing,
- nahrávat pouze upload podepsaný upload keystem,
- nikdy necommitovat `.jks`, `.keystore`, heslo ani podpisový soubor.

Google Play může přebírat finální podpis pomocí Play App Signing. Přístup k
produkčnímu signing key má Google.

## Povinné obchody

- krátký popis,
- úplný popis,
- aplikace se nemá nazývat whiskey bez přesných jazykových variant,
- ikona 512×512,
- feature graphic 1024×500,
- minimálně 2 screenshoty telefonu,
- volitelně screenshoty tabletu,
- kontakt e-mailem,
- policy URL,
- číslovaná verze pro každou aktualizaci.

## Data a soukromí

Před odesláním Play formuláře:

- potvrdit, že ochutnávky se ukládají lokálně,
- potvrdit, že zálohy jsou šifrováním nechráněné ZIP soubory,
- uvést použití kamery a externího skeneru,
- uvést Open Food Facts jako síťovou službu pouze při explicitním čárovém skenování,
- uvést, že aplikace neodesílá vlastní analytiku,
- ověřit, zda Android backup a systémová Google Play diagnosta přenášejí telemetrii,
- ověřit oprávnění a účel každého použití kamery.

## Doporučená postupová cesta

1. Internal testing.
2. Dva až pět závazných testerů a kontrola crash reportů.
3. Closed testing.
4. Pre-launch report Play Console.
5. Po opravení případných problémů přechod na Production.
