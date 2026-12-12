# Wireframe 3D rendering app

Projekt do PGRF1 - transformace a zobrazení drátového modelu 3D scény: tělesa, kamera, perspektivní a pravoúhlá projekce, ořezání, osy a kubiky (Fergusonova, Bézierova, Coonsova) včetně bikubických ploch.

## Co je potřeba

- **JDK 21** nebo novější (vyvíjeno na JDK 23)
- žádné další knihovny, není potřeba Maven ani internet

## Spuštění v IntelliJ IDEA

1. Otevřít složku projektu (File > Open). Modul je popsaný v `wireframe-3d-rendering-java.iml`.
2. Nastavit SDK na JDK 21 nebo novější (File > Project Structure > Project).
3. Spustit `src/Main.java`.

## Spuštění z příkazové řádky

Spouštět ze složky projektu:

```
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

`-sourcepath` zařídí, že se přeloží všechno, co `Main` používá.

## Ovládání

Scéna je po spuštění prázdná, tělesa se načtou tlačítkem Load Demo.

- **Kamera**
  - táhnutí myší - rozhlížení
  - **W S A D** - dopředu, dozadu, doleva, doprava
  - **Q E** - otočení doleva / doprava
  - **mezerník / Shift** - nahoru / dolů (ne Shift / Ctrl jako v zadání, Ctrl se používá pro výběr a lokální rotaci)
  - dokud je držený Ctrl, kamera se z klávesnice nehýbe
- **Výběr**
  - kliknutí na hranu tělesa - výběr, vybrané těleso je žluté
  - kliknutí do prázdna - zruší výběr
  - Ctrl + kliknutí - přidá / odebere těleso z výběru
  - Ctrl + A - vybere všechno
- **Transformace vybraných těles** (numpad, NumLock zapnutý)
  - režim se volí v liště: TRANSLATE, ROTATE nebo SCALE
  - **4 / 6** - osa X, **2 / 8** - osa Y, **1 / 9** - osa Z
  - SCALE je rovnoměrný: 8 / 9 / 6 zvětšuje, 2 / 4 / 1 zmenšuje
  - ROTATE s Ctrl otáčí kolem vlastních os tělesa, bez Ctrl kolem os světa (vždy kolem středu tělesa)
  - velikost kroku se nastavuje v liště: Move (jednotky), Rotate (stupně), Scale (násobek, musí být větší než 1)
- **P** - přepnutí perspektivní / pravoúhlé projekce
- **R** - přepnutí rasterizace úsečky (Xiaolin Wu s vyhlazováním / triviální algoritmus)
- **Lišta**
  - Import - načtení modelu `.obj`
  - Load Demo - demo scéna (smaže aktuální tělesa)
  - Clear - smaže všechna tělesa, kamera a osy zůstanou
  - Color - barva vybraných těles, po výběru tělesa ukazuje jeho barvu

## Demo scéna

Všechno stojí v jedné stěně za počátkem:

- nahoře dvacetistěn, hvězdicový hranol, torus, koule a torus knot
- uprostřed čtyřstěn, krychle, pyramida, kužel a válec
- dole kubiky a plochy, každá v šedé krychli: Bézierova, Coonsova a Fergusonova kubika, kuželová spirála, sinusovka, Bézierova a Coonsova plocha

Šipka leží v počátku podél osy X. Osy: X červená, Y zelená, Z modrá.

## Import modelu

Tlačítkem Import jde načíst model ve formátu Wavefront `.obj`. Na vyzkoušení je v `doc/cat.obj` model kočky.
Kočka má rozměry ve stovkách jednotek, takže po importu je potřeba ji vybrat a zmenšit, např. Scale nastavit na 5 a 4x zmáčknout numpad 2.

## Struktura

- `src/` - zdrojáky
  - `src/transforms/` - převzatá knihovna (matice, vektory, kamera, kubiky) z https://gitlab.com/honza.vanek/transforms
- `doc/` - autoevaluační tabulka, testovací model `cat.obj`
