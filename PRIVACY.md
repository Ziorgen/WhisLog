# Soukromí a ukládání dat

## Lokální data

WhisLog ukládá ochutnávky, nastavení, vlastní volby a fotografie lahví do úložiště
telefonu. Tyto údaje se standardně nepřenášejí na server aplikace.

## Zálohování

Uživatel může vytvořit šifrováním nechráněný ZIP archiv obsahující ochutnávky a
fotografie. Tento archiv může být přenesen nebo uložen uživatelem na zvolené
místo. Zálohu lze obnovit z **Nastavení**.

Android může podle nastavení zařízení zálohovat databázi a soubory aplikace do
cloudové služby zařízení.

## Kamera a fotografie

Fotografie se používají k OCR rozpoznání etikety, skladování a záloze ochutnávky.
Aplikace fotografie před zpracováním OCR odesílá pouze lokálně prostřednictvím
ML Kit; nelze garantovat chování externí služby ani systémového poskytovatele.

## Open Food Facts

Pokud uživatel zadá čárový kód, může aplikace požádat veřejnou službu Open Food
Facts o metadata produktu. Při této operaci se odešle číselný čárový kód. Název,
značka a objem se po odpovědi zobrazí jen jako návrhy a uživatel je musí potvrdit.

## Analytika

Aktuální aplikace nepoužívá vlastní analytický SDK ani vlastní vzdálený server pro
sběr historie ochutnávek. Telefonní výrobce, Google Play, ML Kit nebo další systémové
služby však mohou podle vlastních podmínek provádět vlastní diagnostiku a aktualizace.
