# E-ORGANISTA TV (Odbiornik na Android TV)

Dedykowana aplikacja rzutnika tekstów na telewizory z systemem **Android TV / Google TV**.

## Jak zbudować plik `.apk` (Android Studio)
1. Zainstaluj i uruchom **Android Studio** (darmowe).
2. Wybierz **Open** i wskaż folder `e-organista-tv`.
3. Poczekaj chwilę, aż Gradle pobierze zależności.
4. Z górnego menu wybierz: **Build ➔ Build Bundle(s) / APK(s) ➔ Build APK(s)**.
5. Gotowy plik instalacyjny pojawi się w `app/build/outputs/apk/debug/app-debug.apk`.

## Jak wgrać na telewizor i uruchomić
1. Prześlij plik `.apk` na telewizor (pendrive'em lub darmową aplikacją *Send Files to TV* ze sklepu Google Play) i zainstaluj go.
2. Otwórz aplikację **E-ORGANISTA TV** z ekranu głównego telewizora.
3. Przy pierwszym uruchomieniu wpisz pilotem:
   - **Adres serwera:** np. `https://twoja-strona.pl`
   - **Kod pokoju:** `parafia` (taki sam jak w zakładce *Rzutnik Tekstu* na tablecie/laptopie).
4. Zaznacz **„Uruchamiaj automatycznie po włączeniu TV”** i kliknij **„Zapisz i połącz”**.

## Obsługa pilotem podczas pracy
- Ekran nigdy nie zgaśnie ani nie przełączy się w wygaszacz podczas Mszy.
- Aby wrócić do ustawień i zmienić adres serwera lub kod pokoju: naciśnij przycisk **MENU** na pilocie lub naciśnij **WSTECZ** dwukrotnie w ciągu 1,5 sekundy.
