# Harmoningo — Estat i represa

Última actualització: 2026-12-27.

## Estat actual

- Fase: implementació.
- Aprovació d'implementació: **aprovada el 2026-12-27**. L'usuari no ha llegit el pla
  i vol iterar sobre l'app; fer les tasques seguides, sense aturar-se entre elles.
- Tasca en curs: cap.
- Següent tasca: **cap; falta l'escolta real (T05) i les proves en mòbil**.
- Tasques d'aplicació completades: **21 de 22**; T02 inclou les subtasques d'idiomes T02a/T02b.
- Git local inicialitzat a `main`; sense remot.
- Entorn: JDK 21 (Temurin, `~/Library/Java`) i JDK 17 (Homebrew, `openjdk@17`), tots dos
  vàlids; el JDK per defecte és el 25, que Gradle 8.13 no admet. SDK 36 a
  `~/Library/Android/sdk`.
- Emulador `Medium_Phone` (API 37): és el d'en Marcel; no hi passis els tests
  d'instrumentació, perquè desinstal·len l'app. No hi ha imatges d'API 26 ni 36.

## Context que no s'ha de perdre

- App Android nativa sobre `android-app-template`, no una web.
- Ús principal al mòbil pel carrer o davant del piano.
- Símbols com a Tabs (A–G); entendre maj7, dim, aug i després funcions com V/V.
- Recorregut guiat, opcions + piano en pantalla + oïda.
- Piano real amb autoavaluació, sense micròfon/MIDI.
- Idiomes confirmats: **català per defecte, castellà i anglès**; primera obertura
  en català independentment de l'idioma del dispositiu, selector persistent
  previst als ajustos i tot el contingut localitzat, mantenint A–G.
- Decidit el 2026-12-27: V1 d'ús personal; clau debug del Mac; còpia de seguretat
  d'Android opcional; un commit local per tasca, sense push.
- El pla aprovat inclou: sense connexió, progrés local, nom i paquet, abast de la V1 i
  criteris de repàs.

## Fonts consultades

- Entrevista en aquest xat, confirmada abans de demanar el pla Android.
- Plantilla local: `../android-app-template`.
- Commit observat: `eb0ef90d5aac9cd10f51c6b2b8bc416b35e281d6`.
- Fitxers llegits: `AGENTS.md`, `README.md`, `docs/project-map.md`,
  `scripts/new-app.sh`, Gradle/catàleg/wrapper i repositori de preferències/ViewModel.
- La plantilla tenia el directori de treball net; no s'ha modificat.

## Documents de treball

- El pla i `docs/verification.md` es van esborrar en acabar la V1; són a l'historial de git.
  El que quedava pendent és a `docs/backlog.md`.
- [todo.md](todo.md): T01–T22, dependències, acceptació, fitxers i comprovacions.
- Aquest fitxer: estat real, evidència i següent acció.

## Verificació feta en aquesta sessió

- Lectura de la plantilla i comprovació de la carpeta de destí inicialment buida.
- Creació de documents de planificació; revisió d'estructura i enllaços locals.
- Actualització dels tres documents amb el requisit de ca/es/en i català per
  defecte; tasques de catàlegs, selector i verificació afegides sense iniciar codi.
- Tests d'aplicació: **no executats; no hi ha codi d'app encara**.
- Build, lint i emulador: **no executats**.
- La compilació i la compatibilitat de versions de la plantilla encara no s'han validat.

## Evidència per tasca

### T01 i T01b — 2026-12-27, verificades

- Plantilla importada del commit `eb0ef90`; arbre idèntic comprovat al primer commit.
- Plantilla sense canvis: 6 tests passats, build correcte i **2 errors de lint
  heretats** (`windowLightNavigationBar` amb min SDK 26 i conversió de context a
  Activity). Corregits aquí; la plantilla original no s'ha tocat.
- `./gradlew test lint assembleDebug`: 7 tests passats, 0 fallats, 0 omesos; lint
  0 errors i 18 avisos; build correcte. Instal·lada i oberta a l'emulador API 37.
- Actualitzador buit i desactivat, amb test.

### T02 — 2026-12-27, verificada

- `test lint assembleDebug`: 10 tests passats; lint 0 errors, 16 avisos.
- Emulador API 37 en anglès: primera obertura en català, canvi a castellà i tornada,
  elecció conservada després de matar el procés, enrere des d'Ajustos i des d'Aprendre.
- No provat a API 26 ni 36: no hi ha imatges instal·lades.

### T03 — 2026-12-27, verificada

- `test lint assembleDebug`: suite completa passada (15 tests); lint 0 errors.
- Notes esperades escrites a mà sobre C, D, F, Bb, A, Eb, G#, Gb i B.

### T04 — 2026-12-27, verificada

- 18 tests unitaris i 2 d'instrumentació passats a l'emulador API 37; lint 0 errors.
- Comprovat amb captura i amb amplada de 328 dp: C7 i Bmaj7 hi caben sencers.
- Espresso 3.7.0 fixat: el que porta Compose falla a API 37 (`InputManager.getInstance`).

### T05 — 2026-12-27, implementada, comprovació pendent

- 22 tests unitaris i 4 d'instrumentació passats; lint 0 errors.
- Freqüències de C7 comprovades contra valors de referència; cinc veus sense saturació;
  30 pulsacions seguides, aturada immediata i aturada en passar a segon pla.
- **Pendent:** qualitat sonora, volum i desconnexió d'auriculars en un mòbil real.

### T06 — 2026-12-27, verificada

- 28 tests unitaris i 4 d'instrumentació passats; lint 0 errors.
- Recorregut a l'emulador: explicació, pista, error amb explicació, correcció i sortida
  amb enrere cap a Aprendre. 300 llavors comprovades: una resposta i opcions diferents.

### T07 — 2026-12-27, verificada

- 42 tests unitaris i 5 d'instrumentació passats; lint 0 errors.
- Provats: fitxer malmès, buit, de format futur i antic, escriptura interrompuda, error
  de disc, rotació, mort del procés a mitja lliçó i obertura des d'un recordatori.
- Els 5 nivells i dates de repàs (0–3; 1, 3 i 7 dies) ja s'apliquen en respondre.
- Les suites s'executen en un emulador temporal aïllat (360 dp, API 37, adb al port
  5038), perquè l'usuari fa servir `Medium_Phone` des d'Android Studio i la suite hi
  desinstal·laria l'app.

### T08 — 2026-12-27, verificada

- 46 tests unitaris i 7 d'instrumentació passats; lint 0 errors.
- S'accepta qualsevol octava i notes doblades; marcar-ho tot és incorrecte. En fallar
  es diu quin paper falta («setena») i quines tecles sobren, sense donar la nota.
- Tecles de resposta de 48 dp (32 dp les negres), amb desplaçament.

### T09 — 2026-12-27, verificada

- Tests unitaris i d'instrumentació passats (vegeu el recompte a T10); lint 0 errors.
- El piano, el símbol i la pista de l'acord no apareixen fins que s'encerta; res no
  sona sol; la llavor reprodueix el mateix so; fonamentals i registre variats (F3–C6).

### T10 — 2026-12-27, verificada

- Tots els tests unitaris (54) i d'instrumentació (8) passats; lint 0 errors.
- Sense so: cap activitat auditiva i lliçó completable; l'oïda queda pendent i es
  recupera amb una sessió només d'oïda. L'autoavaluació al piano no compta mai.
- El selector és a la pantalla Aprendre, no a Ajustos, per poder-lo canviar de pressa.

### T11 — 2026-12-27, verificada

- 59 tests unitaris i 8 d'instrumentació passats; lint 0 errors.
- Ordre sense cicles, progrés per ID i no per posició, oïda pendent que no bloqueja,
  lliçó interrompuda recomanada primer. Inclou ja la lliçó A01.
- No cal `LearningViewModel`: la pantalla llegeix el repositori i una política pura.

### T12 — 2026-12-27, verificada

- 62 tests unitaris i 8 d'instrumentació passats; lint 0 errors.
- Notes de referència escrites a mà, inclosos G# a Caug i Bbb a Cdim7. Cada lliçó
  validada amb 151 llavors: IDs únics, opcions diferents, una resposta i arrels variades.

### T13 — 2026-12-27, verificada

- 63 tests unitaris i 9 d'instrumentació passats; lint 0 errors.
- La novena queda una octava per sobre de la segona i Badd9 (fins a C#6) es veu sencer
  a 328 dp. Les lliçons contrasten add9 amb sus2 i maj7.

### T14 — 2026-12-27, verificada

- 66 tests unitaris i 9 d'instrumentació passats; lint 0 errors.
- C/E amb E al baix és correcte; les mateixes notes amb C al baix, no, i es diu que falla
  el baix. El repàs cobreix sempre els nou conceptes de l'itinerari A.

### T15 — 2026-12-27, verificada

- 73 tests unitaris i 11 d'instrumentació passats; lint 0 errors.
- Errors primer, després els encerts amb ajuda. En mode sense so els errors d'oïda queden
  pendents. Cua buida, mesos sense obrir l'app, rellotge avançat o endarrerit i claus
  desconegudes provats. El camp nou (`pendingMistake`) té valor per defecte: sense migració.
- Un repàs té com a mínim 4 preguntes i com a màxim 8 conceptes.

### T16 — 2026-12-27, verificada

- 80 tests unitaris i 11 d'instrumentació passats; lint 0 errors.
- Escales i tríades de C, G, D, A, F, Bb i Eb comparades amb taules escrites a mà.
  Cada enunciat diu la tonalitat i només una opció és aliena a la tonalitat.
- `Lessons.kt` crea qualsevol lliçó a partir de l'itinerari; el repàs inclou els graus.

### T17 — 2026-12-27, verificada

- 84 tests unitaris i 13 d'instrumentació passats; lint 0 errors.
- L'acord que sona és el que s'il·lumina; tocar-ne un altre atura el so i el mostra en
  silenci. Tots els tipus d'acord amb qualsevol fonamental caben entre C3 i B4.
- Revisió visual de B02 a 360 dp. L'escolta real amb altaveu i auriculars segueix pendent.
- El test de rotació esperava 45 s en tancar una activitat aturada; ara triga segons.

### T18 — 2026-12-27, verificada

- 88 tests unitaris i 13 d'instrumentació passats; lint 0 errors.
- Cap pregunta de funció surt sense progressió ni tonalitat; el mateix acord canvia de
  funció en canviar de tonalitat; tot exercici d'oïda comença per la tònica.
- Corregit abans de tancar: la taula d'acords de B02 ensenyava G7 on el text diu G.

### T19 — 2026-12-27, verificada

- 90 tests unitaris i 13 d'instrumentació passats; lint 0 errors.
- V7/V i la seva nota cromàtica en set tonalitats, amb taula escrita a mà. El mateix acord
  és V7 una quinta més amunt. Els errors de V/V entren al repàs existent.
- Una asserció de T16 deia que G no té grau en F major; ara és V/V i s'ha actualitzat.

### T20 — 2026-12-27, verificada

- 90 tests unitaris i 17 d'instrumentació passats; lint 0 errors.
- Pantalles principals revisades a 360 dp: català amb text al 200 %, castellà fosc al
  150 % i anglès fosc. Corregit: el botó principal quedava aixafat amb text gran.
- Àrees tàctils de 48 dp i contrast mínim de 4,5:1 en els textos. Les tecles negres són
  més estretes; com a alternativa, les notes es poden triar amb botons.
- Pendent: sessió real amb TalkBack; només s'ha comprovat la semàntica.

### T21 — 2026-12-27, verificada

- 90 tests unitaris i 26 d'instrumentació passats, també sense xarxa; lint 0 errors.
- La primera passada en mode avió no era vàlida: l'emulador encara tenia connexió. Es va
  repetir amb wifi i dades desactivats i sense cap xarxa activa.
- Pendent, detallat a `docs/backlog.md`: mòbil real, TalkBack i API 26 i 36.

### T22 — 2026-12-27, verificada

- 90 tests unitaris i 26 d'instrumentació passats; lint 0 errors.
- APK generat amb `./build-apk.sh` a
  `app/build/outputs/apk/debug/app-debug.apk`.
- Actualitzar amb `adb install -r` conserva el fitxer de progrés, idèntic byte a byte.
- Sense push ni publicació; `android-app-template` sense canvis.

### Notes en lletres o en síl·labes — 2026-12-27, verificada

- Demanat després de T22. Ajustos permet triar entre C, D, E i Do, Re, Mi; per defecte, lletres.
- El codi i el progrés desat continuen en lletres: `NoteNaming` només canvia el text en pantalla.
- 96 proves unitàries i 27 instrumentades passen; lint sense errors. Captura en anglès,
  fosca i amb Do-Re-Mi revisada.

### Treure els recordatoris — 2026-12-27, verificada

- Demanat per l'usuari: fora la programació, el permís de notificacions, WorkManager,
  la targeta d'Ajustos i els textos. On `plan.md` i `todo.md` en parlen, ja no aplica.
- 95 proves unitàries (una menys, la dels recordatoris) i 27 instrumentades passen; lint sense errors.

### Disseny nou i UX revisada — 2026-12-27, verificada

- Demanat per l'usuari: que no s'assembli a les seves altres apps i que la UX tingui sentit.
- Idea visual: blanc, negre i un sol color, el groc de la tecla encesa. Les lliçons són
  tecles d'un teclat vist de costat.
- Inici: una sola acció principal, amb el mode de pràctica al costat; repàs just a sota;
  llista compacta amb progrés per ruta. Fora la barra inferior: Ajustos és una icona.
- Lliçó: la correcció surt sempre a la vista, al costat del botó; «Torna-ho a provar» funciona
  i conserva les tecles bones; els acords de la pregunta queden ressaltats.
- Ajustos sense descripcions sobreres; les actualitzacions només es mostren si estan configurades.
- 95 proves unitàries i 28 instrumentades passen; lint sense errors. Captures revisades en
  clar i fosc, amb text al 100, 150 i 200 %, i una lliçó sencera recorreguda a l'emulador.

### Totes les lliçons obertes — 2026-12-27, verificada

- Demanat per l'usuari: algunes lliçons li són massa fàcils. Cap lliçó es bloqueja; on el
  pla parla de requisits, ja no aplica.
- La lliçó suggerida és la següent a la més avançada que s'ha completat. Les saltades es
  tornen a suggerir només al final.
- 95 proves unitàries i 29 instrumentades passen; lint sense errors. Comprovat a l'emulador.

### Harmonia avançada: 46 lliçons noves, de C01 a K05 — 2026-12-27, verificada

- Demanat per l'usuari: integrar `docs/advanced-harmony-curriculum.md` amb dificultat
  progressiva. Abast: totes les etapes, C a K, en nou itineraris. Cap lliçó es bloqueja.
- Cada itinerari és més difícil que l'anterior, i dins de cada lliçó primer es llegeix,
  després es construeix i al final s'escolta.
- Els itineraris de l'inici s'obren i es tanquen; només surt obert el de la lliçó suggerida.
- El que només s'explica o no hi és, a `docs/backlog.md`.
- 118 proves unitàries i 32 instrumentades passen; lint sense errors. Pantalles mirades en
  clar i fosc, amb text al 100 i 200 %. Falta escoltar-ho en un mòbil real.

### Canviar el nom a ReSol - Aprèn harmonia i els packages a com.amupoti.resol — 2026-12-27, verificada

- Demanat per l'usuari. Sota la icona es veu "ReSol"; el nom sencer, a l'inici i als
  ajustos d'Android. La carpeta del projecte conserva el nom.
- Per a Android és una app nova: no hereta el progrés de `com.marcel.harmoningo`, que
  queda instal·lada fins que l'usuari la tregui.
- 118 proves unitàries i 32 instrumentades passen; lint sense errors.

### Lliçons del que faltava del currículum avançat — 2026-12-27, verificada

- Demanat per l'usuari: continuar amb el backlog. Quatre lliçons noves: J07 acords alt,
  J08 una escala per a cada acord, J09 variants del blues i K06 tipus de sexta augmentada.
- J07 i J08 van abans del blues i K06 després de K02: l'ordre suggerit és el de `Curriculum`.
- 119 proves unitàries passen; lint sense errors. Les instrumentades, al final de la tanda.

### Harmonitzar una melodia amb més d'una resposta bona — 2026-12-27, verificada

- K07: es tria un acord per a cada nota i s'escolta mentre es fa. Regles: cada nota és dins
  del seu acord, l'acord canvia sempre i s'acaba a I després de V, IV o iv.
- `HarmonizeExercise` és un tipus d'exercici nou; `Harmonization` en té les regles.
- Una prova compara totes les combinacions possibles amb les solucions calculades.
- 124 proves unitàries passen; lint sense errors. Les instrumentades, al final de la tanda.

### Exportar i importar el progrés — 2026-12-27, verificada

- A Ajustos. L'exportació és el mateix JSON que desa l'app. Importar demana confirmació,
  diu quantes lliçons hi ha a cada banda i rebutja qualsevol altre fitxer sense tocar res.
- La correcció de K07 mostra com a molt dos problemes a la vegada.
- 126 proves unitàries i 34 instrumentades passen (inclouen les dues tasques anteriors);
  lint sense errors.

### Preparar la publicació a GitHub — 2026-12-27, verificada

- Clau de signatura pròpia, fora del repositori. L'APK de release compila i la signatura
  es verifica en local. El README explica com es publica una versió.
- Historial i fitxers revisats: cap secret. Fora les rutes locals dels documents.

### Corregir el que ha trobat la revisió — 2026-12-27, verificada

- Cap altra resolució bona surt com a error (G02, G04, J04 i la resta); G04 parla de cadena.
- A10 i J01 només ofereixen el que ja s'ha ensenyat. A i B no repeteixen preguntes.
- El baix escrit per graus sona per graus; el teclat s'eixampla fins a F2 quan cal.
- Cada lliçó a mitges es conserva encara que se n'obri una altra.
- Repàs: intervals de 14, 30 i 60 dies, i com a màxim un nivell perdut al dia.
- Avís quan Android no cedeix l'àudio; un error de lectura no tanca l'app ni esborra res.
- `ReviewFindingsTest` comprova cada cas en moltes versions. 137 proves unitàries i 34
  instrumentades passen; lint sense errors.

### Explicar com es baixa ReSol — 2026-12-27, verificada

- README: enllaç a l'última versió publicada.

### Fer passar les proves en compilar la versió publicada — 2026-12-27, verificada

- Una prova exigia que l'actualitzador estigués desactivat, i a la versió publicada no ho està.

### Deixar les respostes sempre a la vista — 2026-12-27, verificada

Demanat per Marcel després de provar la 1.0.0: calia massa scroll per respondre. Les opcions i els acords per harmonitzar queden fixos a baix, sobre el botó, i les respostes curtes van de dues en dues. Les progressions i el cercle ocupen menys. Mesurat en les 518 preguntes a 360x720 dp: cap resposta queda fora de la pantalla. Amb lletra molt gran o finestres baixes tornen a anar dins de l'scroll. `AnswersInSightTest` ho comprova. 137 proves unitàries i 35 instrumentades correctes, lint 0 errors.

### Afegir anàlisi de cançons conegudes — 2026-12-27, verificada

Demanat per Marcel: ruta L amb 4 lliçons i 19 cançons (major, menor, dominants secundàries, acords prestats). Per a cada cançó: tonalitat, paper d'un acord i tots els graus, amb enllaç a YouTube. Només títol, artista i una progressió curta. Títol i canal de cada enllaç comprovats amb YouTube; acords i to contrastats amb fonts publicades, no d'oïda (`docs/songs.md`). 141 proves unitàries i 35 instrumentades correctes, lint 0 errors. Vist a l'emulador: la lliçó L03 i l'enllaç, que obre YouTube.

## Següent acció exacta

1. Continuar amb cap; falta l'escolta real (T05) i les proves en mòbil.

## Protocol d'actualització al final d'una tasca

Actualitzar aquest fitxer i la casella corresponent de `todo.md` amb:

```text
Data i tasca:
Estat: pendent / en curs / verificada / bloquejada
Abast aprovat i decisions noves:
Fitxers modificats:
Comandes executades:
Resultats: passats / fallats / omesos; lint; build
Entorn i dispositius comprovats:
Comprovació visual/sonora feta:
Limitacions o comprovacions pendents:
Commit local de la tasca (hash) i estat Git, sense push:
Següent acció exacta:
```

Si s'interromp una tasca, registrar també el problema concret, el test que falla,
el fitxer o línia rellevant i les ordres pendents; no marcar-la com a completada.
Si un pla aprovat ja autoritza la següent tasca, continuar dins d'aquell abast
sense repetir una petició de permís, respectant les instruccions de la sessió.

## Missatge per reprendre en un altre xat

> Continua Harmoningo llegint docs/project-map.md, tasks/progress.md i docs/backlog.md;
> comprova l'aprovació registrada i reprèn la primera tasca pendent amb
> dependències completes, executa les proves, actualitza l'estat i fes un commit
> local per tasca, sense push.
