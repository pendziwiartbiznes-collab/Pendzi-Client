# PENDZI CLIENT — Minecraft Java 1.21.11

Pierwszy, bazowy moduł Fabric klienta PENDZI. To **mod klienta**, a nie gotowy osobny launcher.

## Co działa w tej wersji
- Branding PENDZI CLIENT i ikona w metadanych moda.
- HUD z nazwą klienta, FPS i współrzędnymi.
- Włączanie/wyłączanie HUD klawiszem **Right Shift**.

## Wymagania
- Minecraft Java Edition 1.21.11
- Java JDK 21
- Fabric Loader oraz Fabric API dla 1.21.11
- Gradle (lub wrapper dodany przez IDE)

## Budowanie
W katalogu projektu uruchom:

```bash
gradle build
```

Gotowy plik JAR znajdziesz w `build/libs/pendzi-client-1.0.0.jar` (plik bez `-sources`).

Następnie wrzuć JAR do folderu `mods` profilu Fabric 1.21.11.

## Sterowanie
- `Right Shift` — pokaż/ukryj HUD.

## Następne etapy
Launcher z logowaniem Microsoft, własne menu Mods, keystrokes, CPS, armor HUD i konfiguracja motywu wymagają osobnych modułów. Nie są jeszcze zaimplementowane w tym starterze.
