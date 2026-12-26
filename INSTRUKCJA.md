# Pety jako moby z Minecrafta

Nazwy w kodzie to mapowania Mojang (1.21.11). Skopiuj folder `src` do projektu moda.

## 1. Render3D.java
- Usuń linię `WorldRenderEvents.BEFORE_TRANSLUCENT.register(Render3D::drawPet);` i metodę `drawPet`.
- W `tick(...)` w pierwszym warunku zamień `Models.PETS.containsKey(...)` na
  `PetMobs.TYPES.containsKey(PendziClient.config.pet)`, a w tym bloku przed `return` dodaj:
  `PetMobs.update(mc, null, 0);`
- Na samym końcu `tick(...)` dodaj: `PetMobs.update(mc, pet, petYaw);`
- W `flies(...)` dopisz `"pszczola"` do listy.

## 2. WardrobeScreen.java
- Lista w zakładce Pety:
  `for (var p : PetMobs.TYPES.entrySet()) list.add(new Entry(p.getKey(), p.getValue().name(), p.getKey().equals(c.pet)));`
- Przy rysowaniu kart zamień ostatni `else {` (ten z ikoną) na `else if (tab != 4) {`
  i zostaw w nim `Models.Item item = Models.ITEMS.get(e.id());`.
- Usuń dwie linie z podglądem peta (`Models.Item pet = ...` oraz `if (pet != null) ...icon(...)`).

## 3. pendzi.mixins.json
Dodaj `"PetPickMixin"` do listy `client`.

## 4. Zbuduj i sprawdź
`./gradlew build`, potem w grze: H -> Pety -> Kurczak.
