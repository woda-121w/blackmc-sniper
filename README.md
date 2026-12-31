# BlackMC Sniper (client-side notifier)

Mod Fabric po stronie klienta. Gdy gracz sam otworzy menu AH, mod przegląda widoczne sloty i szuka przedmiotu o nazwie „Kilof Wartownika”. Jeśli tooltip zawiera cenę z symbolem `$` nie większą niż 15 000, pokazuje wiadomość i odtwarza dźwięk.

## Ważne ograniczenia
- To wersja powiadamiająca, nie automat zakupowy.
- Nie otwiera AH, nie wykonuje kliknięć, nie wysyła komend i nie omija zabezpieczeń serwera.
- Odczyt ceny zależy od formatu tooltipa używanego przez BlackMC. Jeśli serwer pokazuje cenę w innym formacie, parser trzeba dostosować.
- Używaj tylko wtedy, gdy regulamin serwera dopuszcza taki mod.

## Budowanie
Wymagane: JDK 21 i Gradle (lub dodaj Gradle Wrapper).
W katalogu projektu uruchom:
```bash
gradle build
```
Gotowy plik JAR pojawi się w `build/libs/`.

## Instalacja
Skopiuj JAR do folderu `mods` profilu Lunar/Fabric, jeśli ten profil obsługuje zewnętrzne mody. Uruchom grę i samodzielnie otwórz AH.
