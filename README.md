# KPGR1 2026-2027 - Úloha 2: 3D drátová scéna
Interaktivní program v Javě (Swing), který zobrazuje 3D scénu jako drátové modely. Tělesa, kubika i parametrická křivka se skládají z úseček, které projdou modelovou, pohledovou a projekční maticí, ořežou se a nakreslí do vlastního rasteru. Matice, kamera a kubiky pocházejí z dodaného balíčku `transform` (PGRF FIM UHK).

## Funkce
- **Tělesa** - krychle (skupina 1), kužel (skupina 2) a kubika (skupina 3).
- **Modelové transformace** - posun, rotace kolem os procházejících středem tělesa a změna měřítka. Transformuje se vždy jen aktivní těleso.
- **Aktivní těleso** - vybírá se klávesou `TAB`, vybrané těleso se kreslí žlutě.
- **Kamera** - pohyb `W` `A` `S` `D`, natočení `Q` `E`, nahoru `Shift`, dolů `Ctrl`, rozhlížení tažením myši.
- **Projekce** - perspektivní i pravoúhlá, přepíná se klávesou `P`. V pravoúhlé projekci jde přiblížení kolečkem myši.
- **Ořezání** - přísné ořezání v clip space: hrana, která má alespoň jeden bod mimo zobrazovací objem, se nekreslí.
- **Osy** - X červená, Y zelená, Z modrá. Mají jednotkovou modelovou matici, takže je ovlivňuje jen pohledová a projekční matice.
- **Kubiky** - Bézier, Ferguson a Coons zadané čtyřmi pevnými body a základními maticemi. Koncové body jsou v protilehlých vrcholech krychle, přepíná se klávesou `C`.
- **Parametrická křivka** - kuželová spirála, ve scéně jako čtvrtý objekt vedle tří těles.
- **Titulek okna** - ukazuje aktivní těleso, typ projekce a typ kubiky.

## Ovládání
 
| Vstup | Funkce |
|---|---|
| `TAB` | další těleso (aktivní je žluté) |
| Šipky `←` `→` / `↑` `↓` | posun aktivního tělesa v ose X / Y |
| `PgUp` / `PgDn` | posun aktivního tělesa v ose Z |
| `X` `Y` `Z` | rotace kolem dané osy o 10° |
| `Shift` + `X` `Y` `Z` | rotace opačným směrem |
| `R` / `F` | zvětšení / zmenšení aktivního tělesa (též numerické `+` a `-`) |
| `C` | přepnutí kubiky: Bézier, Ferguson, Coons |
| `P` | přepnutí projekce: perspektivní, pravoúhlá |
| Kolečko myši | přiblížení / oddálení v pravoúhlé projekci |
| `W` `A` `S` `D` | pohyb kamery vpřed, vlevo, vzad, vpravo |
| `Q` / `E` | natočení kamery doleva / doprava |
| `Shift` / `Ctrl` | pohyb kamery nahoru / dolů |
| Tažení myši | rozhlížení (azimut a zenit kamery) |

## Struktura projektu

```text
src/
├── Main.java
├── controller/   Controller3D
├── renderer/     Renderer
├── solid/        Solid, AxisX, AxisY, AxisZ, Square, Cone, CubicCurve ParametricCurve
├── rasterize/    LineRasterizer, LineRasterizerGraphics
├── raster/       Raster, RasterBufferedImage
├── transform/    Camera, Mat4 a odvozené matice, Cubic, Bicubic, Vec3D, Point3D ...
└── view/         Window, Panel
```

## Poznámky

- Osa Z míří nahoru, kamera se na začátku dívá ve směru osy Y.
- U Fergusona se koncové body berou z prvního a čtvrtého řídicího bodu, tečné vektory se dopočítají z řídicích bodů. Coonsova kubika je aproximační a koncovými body neprochází.
- Úsečky se do rastru kreslí přes `Graphics.drawLine` (`LineRasterizerGraphics`).
- `Shift` slouží zároveň pro opačnou rotaci a pro pohyb kamery nahoru, takže se při `Shift` + `X` `Y` `Z` kamera trochu zvedne.
- Použil jsem AI Claude (Anthropic) v chatu pro vysvětlení kubických křivek a jejich principů a pro hledání chyb v kódu.