# Galatan Diana - Laborator SO Android

Proiect Android in Java, pachet `ro.so.android.galatandiana`. Un joc Snake construit pas cu pas, de la un meniu simplu pana la un joc complet, cu record, istoric salvat in baza de date si teste automate.

## Laborator 2 - Meniu si navigare

- `MainActivity`: meniul, cu butoanele Start joc si Instructiuni.
- `GameActivity`: ecranul jocului, cu butonul de revenire la meniu.
- `InstructionsActivity`: ecranul cu regulile jocului.
- Activitatile noi sunt declarate in `AndroidManifest.xml`, iar navigarea se face cu Intent-uri explicite.

Verificat in Logcat (`tag:Lab02`): metodele lifecycle (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`) apar in ordinea corecta la navigarea intre ecrane.

## Laborator 3 - Tabla Snake

- `Cell`: o pozitie pe tabla (col, row).
- `GameState`: sarpele (3 celule) si obstacolele.
- `BoardView`: View personalizat care deseneaza tabla 10 x 10, sarpele si obstacolele si citeste atingerile.

Obstacole: (7, 2) si (1, 8).

Verificat in Logcat (`tag:Lab03`):
- `MainActivity` si `GameActivity` afiseaza acelasi PID, deci ruleaza in acelasi proces.
- Atingerea celulei de pe a doua coloana si al doilea rand afiseaza `col=1, row=1`.
- Atingerea in afara tablei afiseaza `atingere in afara tablei`.

## Laborator 4 - Input si miscarea sarpelui

- `GameLoop`: fisier nou; muta sarpele cu un pas la un interval fix, folosind un `Handler`.
- Am inlocuit `GameState`, `BoardView`, `GameActivity` si `activity_game.xml` si am adaugat `strings_lab04.xml`.
- Sarpele se misca singur, isi schimba directia cu butoanele (sensul opus este refuzat) si trece prin margini. Butoanele Lent (300 ms) si Rapid (150 ms) schimba viteza.

Verificat in Logcat (`tag:Lab04`):
- La intrarea in joc apar `VITEZA: interval=300 ms`, un singur `START`, apoi `TICK 1`, `TICK 2`...
- La Home apare `STOP`, iar la revenire un singur `START`, cu `TICK`-urile continuand numerotarea.
- La Rapid apare `interval=150 ms`, iar la Lent revine la `300 ms`.

## Laborator 5 - Reguli si prima partida

- Fisiere noi: `GameSounds.java`, `dialog_game_over.xml`, `strings_lab05.xml`, `colors_lab05.xml`.
- Am modificat `GameState`, `BoardView`, `GameActivity` si `activity_game.xml`.
- Jocul are hrana, scor afisat sub titlu, perete, obstacole si coliziune cu propriul corp. La final apare un dialog cu scorul si butoanele Restart si Meniu, cu sunet la mancare si la final.

Verificat in Logcat (`tag:Lab05`): la perete apar `STOP` si `FINAL: GAME_OVER, scor=0`, iar la Restart apar `RESTART`, `STOP` si `START`, cu aceeasi viteza.

## Laborator 6 - Record si setari persistente

- Fisiere noi: `GamePrefs.java`, `strings_lab06.xml`.
- Am modificat `GameActivity`, `MainActivity`, `activity_main.xml` si `dialog_game_over.xml`.
- Recordul apare in meniu si in dialogul de final. Viteza aleasa (Lent/Rapid) ramane salvata. Ambele sunt pastrate in SharedPreferences (cheile `best_score` si `interval_ms`).

Verificat in Logcat (`tag:Lab06`):
- `RECORD NOU: X` apare doar cand scorul bate recordul.
- `SETARE salvata: interval=150 ms` la apasarea butonului Rapid.
- Dupa Stop + Run, `MainActivity PID=` are alt numar, dar recordul si viteza raman.
- In `shared_prefs/snake.xml` (Device Explorer) apar `best_score` si `interval_ms`.

## Laborator 7 - Istoricul partidelor

- Am adaugat Room si RecyclerView in Gradle.
- Fisiere noi: `GameResult`, `GameResultDao`, `GameDatabase`, `GameResultAdapter`, `HistoryActivity`, `activity_history.xml`, `item_game_result.xml`, `strings_lab07.xml`.
- Am modificat `AndroidManifest.xml`, `activity_main.xml`, `MainActivity`, `dialog_game_over.xml` si `GameActivity`.
- Fiecare partida terminata se salveaza in baza de date `snake_history.db` (tabela `game_results`), cu un `roundId` unic, si apare in ecranul Istoric, cele mai noi primele.

Verificat (`tag:Lab07`):
- `SALVARE confirmata: rowId=...` la finalul fiecarei runde.
- `ISTORIC citit: N partide` apare cu alt TID decat `HistoryActivity onCreate` (fir de lucru).
- Dupa Stop + Run, istoricul ramane, iar PID-ul este altul.
- In Database Inspector, tabela `game_results` are cate un rand pentru fiecare partida.

## Laborator 8 - Organizarea aplicatiei

- `GameState` a devenit `GameEngine`: regulile jocului, fara importuri Android.
- `BoardView` doar deseneaza; primeste motorul prin `setEngine()`.
- `GameActivity` creeaza `GameEngine`, il da tablei si apeleaza `engine.update()` la fiecare tick.
- Fisiere noi: `HistoryFragment.java`, `fragment_history.xml`. Lista din istoric s-a mutat in fragment, iar `HistoryActivity` doar il gazduieste prin `FragmentContainerView`.

Verificat in Logcat (`tag:Lab08`):
- jocul merge ca la Lab 7: `FINAL`, `SALVARE confirmata`, `RESTART`, `RUNDA NOUA`;
- la Istoric apar `HistoryFragment onViewCreated` si `ISTORIC citit: N partide`;
- la rotire apar `onDestroyView` si `onViewCreated`, iar numarul de partide ramane acelasi.

## Laborator 9 - Teste si debugging

- In `GameEngine` regula marginii este acum metoda separata `isInside()`, folosita in `update()`.
- Teste locale (JUnit): `GameEngineTest`, in `app/src/test`. Ruleaza pe calculator, fara emulator: 13 tests passed.
- Test instrumentat (Espresso): `MainActivityTest`, in `app/src/androidTest`. Apasa Start joc si verifica ca apare tabla: 1 passed.

Exercitiul de debugging:
- Am schimbat `col < cols` in `col <= cols`: au picat 2 teste (`columnEqualToWidth_isOutside`, `movingRight_hitsWallAfterSixSteps`).
- Cu un breakpoint in `isInside`, la `col = 10, cols = 10`: `col <= cols` = true, `col < cols` = false.
- Am pus inapoi `col < cols`, iar testele au trecut din nou (test de regresie).