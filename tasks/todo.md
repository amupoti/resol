# Harmoningo — Tasques executables V1

El pla es va esborrar en acabar la V1 i és a l'historial de git. Estat d'execució: [progress.md](progress.md).

**Implementació aprovada el 2026-12-27.** L'estat de cada tasca és a progress.md.
Una casella només es marca quan hi ha evidència de verificació.

## Convencions de lectura

- `M` = `app/src/main/java/com/marcel/harmoningo`.
- `U` = `app/src/test/java/com/marcel/harmoningo`.
- `I` = `app/src/androidTest/java/com/marcel/harmoningo`.
- `R` = `app/src/main/res`.
- Els fitxers són previstos, no una afirmació que ja existeixen.
- Tot text nou d'interfície o contingut educatiu s'afegeix en català, castellà
  i anglès dins de la mateixa tasca; català per defecte, símbols musicals A–G.
- **V** = executar `./gradlew test`, `./gradlew lint` i `./gradlew assembleDebug`;
  registrar passats/fallats/omesos i resultat de build/lint a `progress.md`.
- **UI** = executar `./gradlew connectedDebugAndroidTest` quan la infraestructura
  estigui creada, **només en emulador** (desinstal·la l'app i n'esborra el progrés),
  més comprovació manual en emulador/mòbil de l'activitat indicada.
- Cada canvi de lògica o de diversos fitxers requereix la suite unitària completa.
- Si una tasca necessita més de cinc fitxers de funcionalitat aproximadament,
  partir-la en subtasques amb sufixos `a`, `b`, etc. abans d'editar; no ampliar
  silenciosament l'abast. Les actualitzacions mecàniques de recursos i seguiment
  es poden identificar separadament.
- **Commit:** un de local per tasca o subtasca, amb l'ID al missatge, quan les
  comprovacions passen; mai push.

## Fase 0 — Base Android

### [x] T01 — Importar i identificar la plantilla

- **Objectiu:** crear la base d'Harmoningo preservant els documents d'aquest pla.
- **Dependències:** aprovació del pla.
- **Passos:** copiar els fitxers versionats del commit de la plantilla registrat
  al pla, sense `.git`, secrets, builds ni configuració local; executar el script
  de canvi d'identitat amb Harmoningo i el paquet acordat; configurar SDK/JDK;
  inicialitzar Git local preservant aquestes instruccions; fer un commit amb la
  plantilla sense modificar, abans del canvi d'identitat, i un altre en acabar.
- **Fitxers:** importació mecànica de la plantilla; canvis d'identitat a
  `app/build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, paquets Kotlin
  i recursos `app_name`; no modificar el repositori font.
- **Acceptació:** l'app instal·lada té nom/paquet propis; els tests heretats passen;
  cap consulta d'actualització pot apuntar a `android-app-template` (repositori
  d'actualitzacions buit i control desactivat fins a configurar-ne un de real).
- **Verificació:** V, instal·lació de l'APK i registre del commit font, entorn
  i estat Git; revisar que no s'han inclòs fitxers secrets ni resultats de build.
- **T01b — Desactivar l'actualitzador:** buidar `appGithubRepository` a
  `gradle.properties` (el script no ho fa) i desactivar el control a
  `M/SettingsScreen.kt` quan sigui buit; provar la condició amb un test unitari i
  comprovar que no es fa cap petició a `OWNER/REPOSITORY`.
- **Mida:** importació inicial excepcional; T01b és petita i separada.

### [x] T02 — Preparar navegació, identitat i idiomes d'Harmoningo

- **Objectiu:** disposar d'una entrada «Aprendre» i conservar els ajustos existents.
- **Dependències:** T01.
- **Fitxers:** `M/MainActivity.kt`, `M/ui/LearningHomeScreen.kt`, `R/drawable/app_icon.xml`,
  `R/values/strings.xml`, `R/values-es/strings.xml`, `R/values-en/strings.xml`; actualització documental
  separada de `README.md` i `docs/project-map.md`.
- **Idioma:** un cop executat `new-app.sh` a T01, que espera l'estructura original,
  moure l'anglès de `R/values/` a `R/values-en/` i el català de `R/values-ca/` a
  `R/values/`; eliminar `R/values-ca/`. Només es mou `strings.xml`; `themes.xml` es queda
  a `R/values/`. Afegir el castellà a `R/values-es/strings.xml`.
- **Acceptació:** nom i icona coherents; navegació Aprendre/Ajustos usable;
  temes i recordatoris heretats continuen funcionant i no s'activen sols;
  amb `BackHandler`, enrere des d'Ajustos torna a Aprendre i des d'Aprendre surt;
  la primera obertura és en català amb qualsevol idioma del mòbil i el selector
  permet escollir català, castellà o anglès, conservant l'elecció després de reiniciar.
- **Verificació:** V i prova d'obertura, canvi de tema, anada/tornada dels ajustos
  i absència de pantalles o textos que facin passar la plantilla per l'app final.
- **Mida:** M.

Subtasques d'idiomes que també han d'estar verificades abans de completar T02:

- [x] **T02a — Catàlegs ca/es/en.** Depèn de la navegació inicial de T02;
  preparar `R/values/strings.xml` en català com a reserva, `R/values-es/strings.xml`
  i `R/values-en/strings.xml`; comprovar claus, paràmetres i plurals equivalents
  amb `U/LocalizationResourcesTest.kt`; executar V i revisar les pantalles existents
  en tots tres idiomes, amb els símbols musicals intactes.
- [x] **T02b — Selecció persistent.** Depèn de T02a; fitxers previstos:
  `M/ui/AppLanguageController.kt`, `M/MainActivity.kt`, `M/SettingsScreen.kt`,
  `M/data/SettingsRepository.kt` i `U/ui/AppLanguageControllerTest.kt`;
  primera instal·lació en català amb qualsevol idioma del dispositiu, selector
  «Català / Español / English» i elecció conservada després de reiniciar;
  executar V i comprovar manualment els canvis en SDK 26 i API 36 quan hi hagi
  dispositius/emuladors, amb limitacions pendents registrades.

### Checkpoint C0 — Base

- [x] T01–T02, incloses T02a/T02b, verificades; APK instal·lable i proves heretades conservades.
- [x] Català inicial i selector dels tres idiomes comprovats; les traduccions
  futures s'afegeixen amb cada lliçó, no només al final del projecte.
- [x] Entorn i incidències inicials registrats a `progress.md`.

## Fase 1 — Primera lliçó completa

### [x] T03 — Representar i construir els acords inicials

- **Objectiu:** una base musical pura per a major, menor, 7 i maj7.
- **Dependències:** T01.
- **Fitxers:** `M/music/Note.kt`, `M/music/Chord.kt`, `M/music/ChordBuilder.kt`,
  `U/music/ChordBuilderTest.kt`.
- **Acceptació:** separar nom, classe i octava; construir les notes correctes
  sobre arrels diferents, incloent-hi b/#; C7 i Cmaj7 només difereixen en la
  setena i produeixen fórmules i noms coherents.
- **Verificació:** V amb casos de referència escrits explícitament, transposició,
  límits de registre i alteracions; no reutilitzar el constructor per calcular
  les respostes esperades dels tests.
- **Mida:** M.

### [x] T04 — Mostrar els acords al piano

- **Objectiu:** un piano Compose de demostració per veure i relacionar les notes.
- **Dependències:** T02, T03.
- **Fitxers:** `M/ui/components/PianoKeyboard.kt`, `M/ui/LearningHomeScreen.kt`,
  `I/ui/PianoKeyboardTest.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`.
- **Acceptació:** C7/Cmaj7 il·luminen les tecles correctes, incloses les negres;
  hi ha noms i semàntica; el rang no trunca notes i el component és llegible
  en un mòbil de 360 dp d'amplada.
- **Verificació:** V + UI; incorporar només les dependències de testing Android/
  Compose necessàries i versions compatibles amb el catàleg existent.
- **Mida:** M.

### [ ] T05 — Escoltar exactament les notes mostrades

> Implementada; **pendent de comprovar:** escolta real de C7/Cmaj7 en un mòbil i amb auriculars.

- **Objectiu:** validar aviat l'àudio offline d'acords i notes successives.
- **Dependències:** T03, T04.
- **Fitxers:** `M/audio/NoteSynthesizer.kt`, `M/audio/ChordPlayer.kt`,
  `M/ui/LearningHomeScreen.kt`, `U/audio/NoteSynthesizerTest.kt`,
  `I/audio/ChordPlayerTest.kt`.
- **Acceptació:** la mateixa llista de notes alimenta so i dibuix; polifonia sense
  saturació ni creació acumulativa de reproductors; aturada en sortir/perdre focus
  i cap reproducció automàtica inesperada.
- **Verificació:** V + UI, proves PCM de durada/freqüència/valors vàlids i escolta
  real de C7/Cmaj7; comprovar pulsacions ràpides, segon pla i auriculars.
- **Mida:** M; separar backend Android de síntesi en T05a/T05b si excedeix l'abast.

### [x] T06 — Completar una lliçó de C7 i Cmaj7

- **Objectiu:** primer recorregut d'aprenentatge de principi a fi.
- **Dependències:** T04, T05.
- **Fitxers:** `M/learning/Lesson.kt`, `M/learning/LessonSession.kt`,
  `M/ui/LessonScreen.kt`, `M/ui/LessonViewModel.kt`, `U/learning/LessonSessionTest.kt`;
  textos localitzats i connexió de navegació com a actualitzacions mecàniques.
- **Acceptació:** explicació breu, demostració, pregunta d'opcions i resum;
  l'error explica 7/b7 i permet tornar-ho a provar; el resum diferencia
  encert inicial d'encert després d'una pista; enrere a mitja lliçó torna a
  Aprendre sense tancar l'app.
- **Verificació:** V + UI; recorregut amb encert, error, pista, repetició i sortida;
  garantir que tornar a prémer «Comprovar» no duplica el resultat.
- **Mida:** M; dividir integració de pantalla i motor si cal.

### [x] T07 — Recuperar una lliçó interrompuda

- **Objectiu:** progrés local segur des de la primera lliçó útil.
- **Dependències:** T06.
- **T07a — Format i repositori:** `M/data/LearningProgressRepository.kt`,
  `M/learning/LearningProgress.kt`, `U/data/LearningProgressRepositoryTest.kt`,
  `app/build.gradle.kts`, `gradle/libs.versions.toml` (`kotlinx.serialization`).
- **T07b — Integració i instància única:** `M/ui/LessonViewModel.kt`,
  `M/MainActivity.kt`, `M/ReminderScheduler.kt`, `app/src/main/AndroidManifest.xml`,
  `I/data/LearningProgressPersistenceTest.kt`.
- **Acceptació:** guardar cada resposta i la sessió; recuperar després de tancar
  el procés sense duplicar intents; format versionat i fitxer malmès tractat
  amb recuperació explícita sense sobreescriptura silenciosa de l'original;
  incloure des d'ara les dades de repàs i la pregunta concreta descrites al pla;
  obrir l'app des d'un recordatori reutilitza la pantalla i la sessió obertes.
- **Verificació:** V + UI; rotació, segon pla, tancament/reobertura, dades antigues
  i fitxer interromput o invàlid; canvi de versió de contingut a mitja sessió;
  tocar el recordatori a mitja lliçó; obrir amb un fitxer antic restaurat d'una
  còpia i sense cap còpia disponible; verificar manteniment dels ajustos heretats.
- **Mida:** M per a cada subtasca.

### Checkpoint C1 — Primera entrega útil

- [x] T03–T07 verificades i suite instrumental completa passada.
- [x] Es pot aprendre i practicar C7/Cmaj7 amb so i piano i reprendre la sessió.
- [ ] Qualitat sonora i piano petit comprovats abans d'ampliar contingut.

## Fase 2 — Modalitats i recorregut guiat

### [x] T08 — Respondre marcant tecles

- **Objectiu:** construir acords amb el piano en pantalla.
- **Dependències:** T07.
- **Fitxers:** `M/learning/AnswerEvaluator.kt`, `M/ui/components/PianoKeyboard.kt`,
  `M/ui/LessonScreen.kt`, `U/learning/AnswerEvaluatorTest.kt`,
  `I/ui/PianoAnswerTest.kt`.
- **Acceptació:** seleccionar/desseleccionar tecles; corregir notes absents i
  sobrants sense mostrar la solució abans d'enviar; criteri explícit sobre
  octava/enharmonia i cap resposta correcta per seleccionar totes les notes.
- **Verificació:** V + UI; respostes buides, tecles negres, duplicats, mateix
  conjunt en una altra octava i interacció accessible en pantalla estreta.
- **Mida:** M.

### [x] T09 — Practicar oïda sense pistes visuals

- **Objectiu:** identificar qualitats d'acord a partir del so.
- **Dependències:** T07, T08.
- **Fitxers:** `M/learning/EarExerciseFactory.kt`, `M/learning/Lesson.kt`,
  `M/ui/LessonScreen.kt`, `U/learning/EarExerciseFactoryTest.kt`,
  `I/ui/EarExerciseTest.kt`.
- **Acceptació:** reproduir/repetir sense revelar símbol ni tecles de resposta;
  opcions diferents i vàlides segons conceptes apresos; revelar explicació
  i piano després de respondre, amb progrés auditiu separat.
- **Verificació:** V + UI; generació reproduïble amb llavor en tests, arrels
  variades i absència de revelació de resposta en text o descripcions accessibles.
- **Mida:** M.

### [x] T10 — Adaptar la sessió al carrer o al piano real

- **Objectiu:** implementar els contextos d'ús acordats.
- **Dependències:** T09.
- **Fitxers:** `M/learning/PracticeMode.kt`, `M/ui/LessonViewModel.kt`,
  `M/SettingsScreen.kt`, `M/data/SettingsRepository.kt`,
  `U/learning/PracticeModeTest.kt`; recursos localitzats com a canvi mecànic.
- **Acceptació:** el mode sense so no reprodueix ni bloqueja per activitats
  auditives; conserva l'oïda pendent; el mode piano real ofereix autoavaluació
  identificada com a tal i sense micròfon/MIDI.
- **Verificació:** V + UI; canviar de mode entre activitats i després de reprendre
  una sessió, reiniciar l'app i comprovar que cap autoavaluació altera el domini
  verificat o completa falsament una habilitat auditiva.
- **Mida:** M.

### [x] T11 — Guiar el progrés entre lliçons

- **Objectiu:** mapa de lliçons, prerequisits i següent pas recomanat.
- **Dependències:** T07, T10.
- **Fitxers:** `M/learning/Curriculum.kt`, `M/learning/ProgressionPolicy.kt`,
  `M/ui/LearningHomeScreen.kt`, `M/ui/LearningViewModel.kt`,
  `U/learning/ProgressionPolicyTest.kt`.
- **Acceptació:** ruta A i ruta B amb bloquejos explicats; repetir lliçons
  completades sense perdre progrés; les activitats auditives pendents no
  bloquegen prerequisits conceptuals i els IDs no depenen de la posició a la llista.
- **Verificació:** V + UI; comprovar ordre, absència de cicles i persistència;
  afegir una lliçó a la definició no ha d'invalidar les anteriors.
- **Mida:** M.

### Checkpoint C2 — Mecànica d'aprenentatge

- [x] T08–T11 verificades; suite instrumental completa passada.
- [x] Opcions, tecles, oïda i mode sense so funcionen amb el mateix progrés.

## Fase 3 — Itinerari de símbols i repàs

### [x] T12 — Ensenyar menors, disminuïts i augmentats

- **Objectiu:** completar les lliçons A01–A06, conservant A02 ja funcional.
- **Dependències:** T11.
- **Fitxers:** `M/music/Chord.kt`, `M/music/ChordBuilder.kt`,
  `M/learning/SymbolLessons.kt`, `U/music/ChordBuilderTest.kt`,
  `U/learning/SymbolLessonsTest.kt`; explicacions localitzades separades.
- **Acceptació:** m7, dim, aug, m7b5 i dim7 correctes; diferenciar dim/dim7 i
  maj7/m7; exemples amb feedback específic, pràctica visual i auditiva adequada
  al nivell, i fórmules escrites correctament.
- **Verificació:** V + UI; taules del pla, diverses arrels i enharmonia;
  validació de contingut: IDs únics, opcions no duplicades, resposta única.
- **Mida:** M; separar A01–A03 i A04–A06 si el contingut supera una sessió.

### [x] T13 — Ensenyar suspensions i notes afegides

- **Objectiu:** lliçons A07–A08.
- **Dependències:** T12.
- **Fitxers:** `M/music/Chord.kt`, `M/music/ChordBuilder.kt`,
  `M/learning/SymbolLessons.kt`, `U/music/ChordBuilderTest.kt`,
  `U/learning/SymbolLessonsTest.kt`; recursos localitzats separats.
- **Acceptació:** sus2/sus4 substitueixen la tercera; add9 no implica setena;
  notes al registre correcte i totes visibles al piano.
- **Verificació:** V + UI, incloent una novena fora del rang inicial de pantalla
  i contrast explícit entre afegir una nota i substituir-ne una.
- **Mida:** M.

### [x] T14 — Ensenyar inversions i completar el repàs de símbols

- **Objectiu:** lliçons A09–A10 amb criteri de baix explícit.
- **Dependències:** T13.
- **Fitxers:** `M/music/ChordBuilder.kt`, `M/learning/AnswerEvaluator.kt`,
  `M/learning/SymbolLessons.kt`, `U/learning/AnswerEvaluatorTest.kt`,
  `U/learning/SymbolLessonsTest.kt`.
- **Acceptació:** C/E manté les notes de C però exigeix E al baix; no confondre
  baix i fonamental; repàs barrejat només amb tipus ensenyats i disposicions
  que el teclat pot representar.
- **Verificació:** V + UI; mateixa col·lecció de notes amb baix correcte/incorrecte,
  tecles fora de registre i repàs complet A01–A10.
- **Mida:** M.

### [x] T15 — Repassar els errors en sessions posteriors

- **Objectiu:** un repàs curt que prioritzi els conceptes encara no consolidats.
- **Dependències:** T11, T14.
- **Fitxers:** `M/learning/ReviewScheduler.kt`, `M/learning/LearningProgress.kt`,
  `M/ui/LearningHomeScreen.kt`, `M/ui/LessonViewModel.kt`,
  `U/learning/ReviewSchedulerTest.kt`.
- **Acceptació:** guardar errors per concepte i modalitat; aplicar la taula de
  nivells 0–3 del pla sense migrar el format de T07; repassar encerts amb ajuda no
  compta com a domini independent i el mode sense so no esborra errors auditius.
- **Verificació:** V + UI; cada transició de nivell, dos encerts el mateix dia i
  encert abans de la data; rellotge controlable, dies sense obrir l'app, canvi de
  data/zona horària, reinici i cua buida sense bucles ni preguntes impossibles.
- **Mida:** M.

### Checkpoint C3 — Símbols complets

- [x] T12–T15 verificades, suite instrumental completa passada i ruta A completa.
- [ ] Prova pràctica: interpretar maj7, dim, aug, sus i un acord amb baix indicat
  sense mostrar primer el dibuix de resposta.

## Fase 4 — Progressions i funcions

### [x] T16 — Relacionar tonalitats, graus i acords diatònics

- **Objectiu:** lliçons B01–B02 i model de context tonal major.
- **Dependències:** T12, T15.
- **Fitxers:** `M/music/TonalContext.kt`, `M/learning/HarmonyLessons.kt`,
  `M/learning/Curriculum.kt`, `U/music/TonalContextTest.kt`,
  `U/learning/HarmonyLessonsTest.kt`; recursos localitzats separats.
- **Acceptació:** tonalitat explícita en cada activitat; graus amb qualitats
  correctes i lletres romanes coherents; distingir tònica i fonamental amb exemples.
- **Verificació:** V + UI; casos en C i almenys dues tonalitats addicionals amb
  alteracions, sense tractar només C com a cas especial.
- **Mida:** M.

### [x] T17 — Escoltar i seguir una progressió

- **Objectiu:** reproductor seqüencial pedagògic integrat en les lliçons.
- **Dependències:** T05, T16.
- **Fitxers:** `M/audio/ProgressionPlayer.kt`, `M/ui/components/ProgressionView.kt`,
  `M/ui/LessonScreen.kt`, `U/audio/ProgressionTimelineTest.kt`,
  `I/ui/ProgressionPlaybackTest.kt`.
- **Acceptació:** acord actiu, piano i so sincronitzats; repetir o aturar la
  seqüència; context tonal presentat abans i àudio alliberat en abandonar-la.
- **Verificació:** V + UI; temporització, pulsacions repetides, interrupció,
  canvi de mode i escolta real de resolucions pedagògiques bàsiques.
- **Mida:** M.

### [x] T18 — Ensenyar funcions i resolucions bàsiques

- **Objectiu:** lliçons B03–B04.
- **Dependències:** T16, T17.
- **Fitxers:** `M/learning/HarmonyLessons.kt`, `M/learning/AnswerEvaluator.kt`,
  `U/learning/HarmonyLessonsTest.kt`, `U/learning/AnswerEvaluatorTest.kt`,
  `I/ui/HarmonyLessonTest.kt`.
- **Acceptació:** tònica, predominant i dominant presentades dins d'una tonalitat;
  reconèixer V–I i ii–V–I; les preguntes distingeixen «tipus d'acord» de
  «funció», i cap exercici requereix atribuir una funció absoluta a un acord aïllat.
- **Verificació:** V + UI; contrast del mateix símbol en contextos diferents,
  pregunta funcional amb centre tonal audible i alternativa visual sense so.
- **Mida:** M.

### [x] T19 — Ensenyar la dominant de la dominant

- **Objectiu:** lliçons B05–B06 i final de l'itinerari B.
- **Dependències:** T18.
- **Fitxers:** `M/music/TonalContext.kt`, `M/learning/HarmonyLessons.kt`,
  `U/music/TonalContextTest.kt`, `U/learning/HarmonyLessonsTest.kt`,
  `I/ui/SecondaryDominantLessonTest.kt`.
- **Acceptació:** construir V/V en diverses tonalitats; explicar l'alteració que
  el diferencia d'un acord diatònic; practicar la resolució V/V–V–I i integrar
  els errors en el repàs existent.
- **Verificació:** V + UI; taules teòriques independents, opcions amb resposta
  única i recorregut B01–B06 amb i sense àudio.
- **Mida:** M.

### Checkpoint C4 — Objectiu educatiu complet

- [x] T16–T19 verificades i suite instrumental completa passada.
- [x] Es poden aprendre símbols i explicar V/V amb context visual i sonor.

## Fase 5 — Validació per a ús quotidià

### [x] T20 — Validar accessibilitat i ús en mòbil

- **Objectiu:** assegurar que el piano i les lliçons són còmodes i accessibles.
- **Dependències:** T19.
- **Fitxers:** `M/ui/components/PianoKeyboard.kt`, `M/ui/LessonScreen.kt`,
  `M/ui/LearningHomeScreen.kt`, `I/ui/AccessibilityTest.kt` i recursos localitzats;
  partir la remediació per component si l'auditoria troba més fitxers afectats.
- **Acceptació:** mode fosc i fonts grans sense retalls; tecles i accions tenen
  semàntica i selecció no basada només en color; ús amb una mà i alternativa
  accessible de selecció de notes en pantalla estreta.
- **Verificació:** V + UI; TalkBack, 360 dp, fonts ampliades, contrast i revisió
  visual en català/castellà/anglès; confirmar que les solucions auditives continuen ocultes.
- **Mida:** M per cada subtasca de remediació.

### [x] T21 — Provar el recorregut complet i les interrupcions

- **Objectiu:** verificar l'app completa amb contingut i dades reals locals.
- **Dependències:** T20.
- **Fitxers:** `I/ui/LearningJourneyTest.kt`, `I/data/ProgressRecoveryTest.kt`,
  `I/audio/AudioLifecycleTest.kt`, `docs/verification.md`; qualsevol correcció
  trobada es registra com a subtasca amb causa, prova i fitxers concrets.
- **Acceptació:** ruta curta fins a V/V, repàs i recuperació sense perdre intents;
  funcionament en mode avió sense peticions de xarxa de l'aprenentatge;
  regressions de la plantilla i problemes de cicle de vida resolts.
- **Verificació:** V + suite instrumental completa en emulador; prova en min SDK 26 i
  API 36 quan hi hagi emuladors, més telèfon real per àudio/ergonomia; registrar
  dispositius efectivament provats i qualsevol cobertura pendent sense inventar-la.
  Incloure una lliçó, correcció i repàs en cada idioma, canvi d'idioma amb sessió
  en curs i reinici sense pèrdua de progrés; comprovar també els textos accessibles
  i els recordatoris en l'idioma escollit.
- **Mida:** M; correccions per separat.

### [x] T22 — Preparar APK i documentació de continuïtat

- **Objectiu:** entregar una versió de prova instal·lable i el projecte documentat.
- **Dependències:** T21.
- **Fitxers:** `README.md`, `docs/project-map.md`, `docs/verification.md`,
  `M/SettingsScreen.kt` per al changelog i recursos de text si cal.
- **Acceptació:** APK debug identificat com a prova; instruccions d'instal·lació
  i limitacions reals; resultats finals documentats i tasques marcades d'acord
  amb l'evidència, sense publicar ni signar una release de producció.
- **Verificació:** V + suite instrumental completa si hi ha canvis des de T21;
  instal·lar l'APK final i comprovar que una reinstal·lació com a actualització
  signada amb la mateixa clau debug conserva el progrés;
  revisar el diff i fer el commit local.
- **Mida:** M.

### Checkpoint C5 — Entrega

- [ ] T20–T22 verificades; evidència de tests/build/lint i prova real registrada.
- [x] APK generat i ruta absoluta indicada a l'entrega.
- [x] Pla, estat i mapa reflecteixen exactament el que s'ha implementat.
- [x] Un commit local per tasca; cap push, publicació ni canvi al repositori font fet
  sense instrucció.
