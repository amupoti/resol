# Harmoningo — Pla d'implementació V1

Data: 2026-12-27. Estat: **proposat; pendent d'aprovació per implementar**.

Aquest document conserva els requisits i les decisions del projecte; les tasques
executables són a [todo.md](todo.md) i el punt de represa a
[progress.md](progress.md).

## 1. Intenció confirmada

Crear una aplicació Android per aprendre harmonia, basada en
`android-app-template`, amb un recorregut guiat de lliçons curtes tipus Duolingo.
L'usuari coneix les notes del piano, la tercera i la quinta, i sap interpretar
acords majors, menors i C7; li costa Cmaj7 i vol entendre els símbols més enllà de
copiar el dibuix de les tecles.

Requisits confirmats a l'entrevista i en les concrecions posteriors:

- Començar pels símbols i la construcció d'acords; continuar amb progressions i
  funcions harmòniques, incloent-hi la dominant de la dominant.
- Dos itineraris diferenciats, tots dos guiats.
- Notació com a Tabs: A–G, sostinguts/bemolls i símbols com Cmaj7 o Bdim.
- Poder escoltar els acords i veure les tecles que els formen.
- Exercicis d'opcions, selecció de tecles i reconeixement d'oïda.
- Ús al mòbil pel carrer i davant d'un piano real.
- Pràctica opcional amb el piano real i autoavaluació, sense micròfon ni MIDI.
- Tres idiomes: català per defecte, castellà i anglès.

Èxit: llegir un símbol conegut i construir l'acord sense dependre del dibuix;
explicar les alteracions dels seus intervals; reconèixer la funció d'un acord
quan se'n proporciona la tonalitat i el context.

## 2. Decisions proposades per completar el que faltava

Aquestes decisions són propostes, no respostes atribuïdes a l'usuari, excepte les
marcades com a «Decidit» o «Confirmat»:

| Tema | Proposta V1 |
| --- | --- |
| Nom i identificador | Harmoningo; `com.marcel.harmoningo` |
| Idioma | **Confirmat (2026-12-27):** català per defecte, castellà i anglès; primera obertura en català independentment de l'idioma del dispositiu, selector persistent als ajustos; símbols sempre A–G |
| Durada | Lliçons de 3–5 minuts, aproximadament 5–8 activitats |
| Connexió | Tot l'aprenentatge, el so i el progrés funcionen sense internet |
| Compte | Sense registre ni servidor propi; progrés local al dispositiu. **Decidit (2026-12-27):** còpia de seguretat d'Android permesa i opcional, segons la configuració del mòbil; l'app no en depèn ni hi afegeix cap control |
| Progrés | Completar activitats amb correcció i explicació; mostrar exactitud del primer intent per separat |
| Errors | Pistes i repàs; cap límit de vides ni càstig per equivocar-se |
| Context d'ús | «Sense so», «Amb so» i «Davant del piano», seleccionables i recordats |
| Oïda | Introduir-la després del concepte visual; guardar el domini auditiu separat del teòric |
| Gamificació | Recorregut, lliçons completades i domini per concepte; ratxes, XP i lligues queden per més endavant |
| Distribució inicial | APK de prova local; publicar o configurar una release és una acció posterior. **Decidit (2026-12-27):** signar amb la clau debug del Mac, sense clau pròpia |

En mode sense so s'ofereixen activitats visuals equivalents, però no es dona
per superada una habilitat auditiva; l'oïda pendent es pot reprendre després
sense bloquejar l'avanç teòric. Les activitats amb el piano real són opcionals
i l'autoavaluació no compta com una resposta comprovada per l'app.

## 3. Base tècnica comprovada

La carpeta Harmoningo estava buida en preparar aquest pla: encara no hi ha app,
repositori Git ni tests propis executats.

Plantilla local llegida:

- Directori: `../android-app-template`.
- Origen: `https://github.com/amupoti/android-app-template.git`.
- Commit observat: `eb0ef90d5aac9cd10f51c6b2b8bc416b35e281d6`.
- Documentació: `README.md`, `AGENTS.md` i `docs/project-map.md` de la plantilla.
- Kotlin, Jetpack Compose, Material 3, mòdul únic `app` i Gradle Kotlin DSL.
- JDK 17; min SDK 26, compile/target SDK 36; wrapper Gradle 8.13.
- Versions fixades al catàleg: AGP 8.13.2, Kotlin 2.2.21,
  Compose BOM 2026.06.00 i JUnit 4.13.2; són les versions del fitxer local,
  no una afirmació sobre les últimes disponibles ni sobre una compilació feta.
- Inclou temes, ajustos, recordatoris, changelog, actualitzacions des de GitHub
  Releases, recursos en català/anglès i tests unitaris.
- `SettingsRepository` desa preferències amb `SharedPreferences`;
  `AppViewModel` utilitza `StateFlow`.
- `scripts/new-app.sh` canvia paquet, nom i repositori d'actualitzacions.

Reutilitzar aquesta base i les seves versions; no afegir backend, framework
d'injecció ni mòduls Gradle addicionals per a aquesta V1. La compatibilitat real
es comprovarà amb la compilació inicial. Qualsevol problema preexistent de la
plantilla es registrarà separat de les regressions d'Harmoningo.

## 4. Precisió musical i criteris pedagògics

### Símbols i notes

- Separar fonamental de l'acord i tònica de la tonalitat: no sempre coincideixen.
- Separar classe de nota, nom escrit i octava; el motor conserva les tres coses.
- Fer servir una sola definició musical per a la resposta, el dibuix i el so.
- Distingir la tercera major/menor de la setena major/menor.
- Mostrar explícitament les fórmules: Cmaj7 = 1–3–5–7 i C7 = 1–3–5–b7.
- Distingir disminuït, semidisminuït i disminuït de setena; no tractar `dim`
  i `dim7` com a sinònims.
- Ensenyar `sus` com a substitució de la tercera, `add9` com a nota afegida
  sense setena implícita, i la nota després de `/` com a baix.
- Començar amb disposicions compactes en estat fonamental; introduir inversions
  explícitament abans d'exigir un baix concret.
- L'enharmonia pot donar les mateixes tecles sense donar el mateix nom teòric:
  p. ex. una quinta augmentada sobre C s'escriu G#, no Ab.
- El motor ha de poder representar dobles alteracions quan calgui; no cal
  exigir-les a les primeres lliçons.

Exemples de referència per a proves independents del motor:

| Símbol | Notes | Fórmula |
| --- | --- | --- |
| C | C E G | 1 3 5 |
| Cm | C Eb G | 1 b3 5 |
| C7 | C E G Bb | 1 3 5 b7 |
| Cmaj7 | C E G B | 1 3 5 7 |
| Cm7 | C Eb G Bb | 1 b3 5 b7 |
| Bdim | B D F | 1 b3 b5 |
| Bm7b5 | B D F A | 1 b3 b5 b7 |
| Bdim7 | B D F Ab | 1 b3 b5 bb7 |
| Caug | C E G# | 1 3 #5 |
| Csus2 / Csus4 | C D G / C F G | 1 2 5 / 1 4 5 |
| Cadd9 | C E G D | 1 3 5 9 |
| C/E | E al baix; C E G | mateixa tríada, primera inversió |

### Funcions i oïda

- Una funció harmònica requereix tonalitat i context; no preguntar «és dominant?»
  reproduint un acord aïllat sense cap referència.
- Un acord amb símbol 7 no té necessàriament funció dominant en qualsevol context.
- Presentar primer el centre tonal i després la progressió; en oïda funcional,
  donar també la tonalitat o un context sonor suficient.
- En tonalitat major, diferenciar graus, acords diatònics i funcions bàsiques;
  no presentar les funcions com a propietats absolutes de cada símbol.
- Explicar V/V com la dominant del grau V, amb resolució escoltable cap a V i
  després cap a I; l'alteració cromàtica forma part de l'explicació.
- Practicar oïda amb canvis de fonamental i registre dins d'un rang còmode perquè
  no es memoritzi només una altura; les opcions han de correspondre a conceptes
  ja introduïts i a una resposta inequívoca en aquell exercici.
- Avaluar classe de nota en exercicis que no exigeixen octava; avaluar baix i
  ordre només quan l'enunciat ho demana, com en una inversió.

Només s'utilitzaran acords i exercicis pedagògics bàsics propis; no calen
cançons, transcripcions ni contingut importat de Tabs.

## 5. Recorregut proposat

### Itinerari A — Llegir i construir acords

| ID estable | Lliçó | Resultat observable |
| --- | --- | --- |
| A01 | Fonamental, tercera i quinta; major/menor | Relacionar símbol, intervals i tecles |
| A02 | C7 i Cmaj7 | Canviar i explicar la setena correcta |
| A03 | Acords menors de setena | Construir m7 sense confondre'l amb maj7 |
| A04 | Disminuïts | Construir dim i identificar la quinta disminuïda |
| A05 | Augmentats | Construir aug/+ i identificar la quinta augmentada |
| A06 | Semidisminuït i disminuït de setena | Distingir m7b5/ø7 i dim7/°7 |
| A07 | Suspensions | Distingir sus2 i sus4 de major/menor |
| A08 | Notes afegides | Entendre add9 i diferenciar-lo d'un acord amb setena |
| A09 | Baix i inversions | Interpretar un símbol senzill com C/E |
| A10 | Repàs de lectura | Resoldre exemples dels conceptes anteriors en diverses arrels |

A01 serà breu, perquè el nivell indicat permet arribar aviat al problema real,
Cmaj7; no afegir un curs llarg de lectura de notes com a requisit.

### Itinerari B — Entendre progressions

| ID estable | Lliçó | Resultat observable |
| --- | --- | --- |
| B01 | Tonalitat major i graus | Distingir fonamental, tònica i número de grau |
| B02 | Acords diatònics | Relacionar graus amb qualitats major/menor/disminuïda |
| B03 | Tònica, predominant i dominant | Interpretar repòs, preparació i tensió en context |
| B04 | Resolucions i cadències bàsiques | Reconèixer V–I i ii–V–I amb centre tonal establert |
| B05 | Dominant de la dominant | Reconèixer i explicar V/V i la seva resolució |
| B06 | Repàs contextual | Relacionar símbol, grau, funció i so en exemples nous |

L'itinerari B es desbloqueja després d'A06; dins de cada itinerari l'ordre és
guiat i es poden repetir lliçons ja completades. La prerequisició es basa en el
progrés conceptual; les activitats auditives pendents es mantenen separades.
La V1 de funcions se centra en tonalitats majors; tonalitats menors i altres
dominants secundàries es deixen per a una ampliació.

### Estructura d'una lliçó

1. Explicació breu amb un exemple i la seva fórmula.
2. Exploració: símbol, piano i botó per escoltar acord o notes successives.
3. Pràctica guiada: opcions i selecció de tecles, segons el concepte.
4. Activitat auditiva quan el mode ho permet, sense revelar la resposta abans.
5. Correcció específica: què faltava o sobrava i quin interval ha canviat.
6. Resum i proposta opcional de tocar-ho al piano real.

## 6. Pantalles i comportament

- **Aprendre:** dues rutes, següent lliçó recomanada, prerequisits clars i repàs
  pendent; accés a les lliçons completades.
- **Lliçó:** progrés de la sessió, explicació, activitat, resposta i feedback.
- **Piano reutilitzable:** tecles blanques/negres amb selecció, noms contextuals
  i símbol; modes demostració i resposta; àudio només sota una acció explícita.
- **Repàs:** preguntes dels conceptes amb errors, separant teoria i oïda.
- **Ajustos:** reutilitzar tema i recordatoris de la plantilla; afegir context
  d'ús i selector d'idioma amb «Català», «Español» i «English»; recordar l'elecció
  entre sessions i aplicar-la sense perdre progrés ni la lliçó en curs.

El piano no pot quedar reduït a tecles impossibles de tocar: provar el rang
necessari per a add9 i inversions en pantalles estretes, amb desplaçament o
canvi de registre si cal. Identificar seleccions amb una marca a més del color,
afegir semàntica per lector de pantalla i una alternativa accessible per escollir
notes quan no hi càpiguen objectius tàctils adequats. Verificar fonts ampliades,
contrast i mode fosc.

**Navegació enrere:** estat de navegació propi a `MainActivity` amb `BackHandler`,
sense afegir cap llibreria. Des d'una lliçó o des d'Ajustos, enrere torna a
«Aprendre»; només des d'«Aprendre» surt de l'app. Sortir d'una lliçó conserva la
sessió. Es decideix i es prova a T02 i T06, no al final.

### Idiomes i contingut localitzat

- Traduir tota la interfície i el contingut educatiu: títols, explicacions,
  preguntes, opcions textuals, pistes, correccions, resum, ajustos, recordatoris
  i descripcions accessibles.
- Incloure els tres idiomes a l'APK, disponibles sense connexió; el català és
  també l'idioma de reserva si falta una traducció durant el desenvolupament.
- Separar IDs de lliçó, concepte i resposta dels textos traduïts: canviar
  d'idioma no canvia la correcció, el domini, el repàs ni els desbloquejos.
- Utilitzar terminologia musical coherent en cada idioma; no traduir símbols
  com Cmaj7, Bdim o V/V, ni les notes A–G.
- Validar que els tres catàlegs són complets abans de l'entrega; la reserva en
  català no substitueix una traducció pendent.

## 7. Arquitectura i fitxers previstos

Mantenir un únic mòdul Android i separació per paquets, amb noms orientatius que
es concretaran en la primera tasca que els necessiti:

```text
app/src/main/java/com/marcel/harmoningo/
  MainActivity.kt                  entrada i shell existent
  model/                          models de la plantilla
  music/                          notes, intervals, acords i context tonal purs
  learning/                       lliçons, respostes, desbloqueig i repàs purs
  audio/                          generació de notes i reproducció Android
  data/                           preferències, progrés i contingut local
  ui/                             ViewModels i pantalles Compose
  ui/components/                  piano i components d'exercicis
app/src/main/res/values*/          textos ca/es/en; reserva en català
app/src/test/java/com/marcel/harmoningo/
app/src/androidTest/java/com/marcel/harmoningo/
tasks/                            pla, tasques i estat de represa
docs/project-map.md                mapa del projecte derivat de la plantilla
```

### Límits entre components

- `music`: càlcul determinista de notes, intervals, símbols suportats i graus;
  sense dependències Android ni lectura de cadenes arbitràries de Tabs.
- `learning`: consumeix `music`; contingut curat, identificadors estables,
  correcció d'exercicis, prerequisits i estat de sessió.
- `audio`: consumeix les notes amb octava; no reinterpreta símbols ni respostes.
- `data`: desa progrés i preferències; no decideix si una resposta és correcta.
- `ui`: mostra l'estat i recull interaccions; el ViewModel coordina els components.

### Àudio

Proposta: síntesi local determinista de notes per als exercicis educatius,
amb un timbre suau i envolupant d'atac/decaïment, i sortida PCM amb `AudioTrack`.
No dependre d'un servei generatiu ni de descàrregues durant l'ús. El timbre és
sintètic i no s'ha de presentar com un piano mostrejat realista.

La prova de so arriba aviat: comprovar polifonia, afinació, volum, resposta en
un mòbil real i auriculars; limitar/sumar veus sense saturació i alliberar l'àudio
en sortir, en perdre focus o en passar a segon pla. Verificar el comportament
en desconnectar auriculars. Si la qualitat fos insuficient, valorar mostres de
notes amb una llicència adequada en una decisió posterior documentada.

### Persistència

Mantenir les preferències existents; per al progrés petit de V1, un document
local versionat amb escriptura atòmica i repositori injectat al ViewModel.
Incloure IDs de lliçó/concepte, versió de contingut, intents, primer encert,
errors pendents, estat teòric/auditiu i sessió interrompuda; guardar després de
cada resposta, no només al final de la lliçó.

- **Format:** JSON amb `kotlinx.serialization`, que també funciona als tests JVM
  (`org.json` i `android.util.AtomicFile` hi són stubs d'Android). Escriure en un
  fitxer temporal del mateix directori i substituir l'original amb un moviment atòmic.
- **Dades de repàs, des de T07:** per concepte i modalitat, nivell, data de l'últim
  intent, data de l'últim augment de nivell, data del proper repàs i ús d'ajudes.
  Així T15 no necessita cap migració.
- **Sessió interrompuda:** desar l'ID estable de l'activitat, la pregunta concreta
  generada i les respostes fetes, no només la posició. Si la versió de contingut de
  la lliçó ha canviat, reiniciar la sessió i conservar el progrés per concepte.
- **Diverses sessions:** cada lliçó a mitges conserva la seva; obrir-ne una altra no
  l'esborra.
- **Una sola font d'escriptura:** un únic repositori per procés que serialitza les
  escriptures. `MainActivity` és `singleTop` i l'intent del recordatori reutilitza
  la instància oberta, perquè dues pantalles no se sobreescriguin el progrés.

Afegir valors per defecte compatibles en ampliar el contingut; verificar migració
del format, lectura de dades desconegudes i gestió d'un fitxer malmès sense
sobreescriure silenciosament l'original. Les rotacions i la mort del procés no
han de duplicar respostes ni desbloquejos. Sense sincronització entre dispositius
ni exportació en V1. Mantenir `allowBackup="true"` de la plantilla: una còpia
restaurada, encara que sigui antiga, s'ha de llegir com qualsevol altre fitxer desat.

### Progrés i repàs

Una lliçó conceptual es completa quan s'han resolt totes les activitats
obligatòries després de la correcció; exactitud del primer intent i ajudes
s'enregistren separadament perquè «completat» no equivalgui a «dominat».

Cada concepte té un nivell separat per a teoria i oïda. Una «sessió» de
consolidació és un dia natural local: el nivell puja com a màxim un cop al dia.

| Nivell | Significat | Proper repàs en arribar-hi |
| --- | --- | --- |
| 0 | Nou o amb errors pendents | L'endemà |
| 1 | Un encert | Al cap d'1 dia |
| 2 | Dos encerts en dies diferents | Al cap de 3 dies |
| 3 | Consolidada | Al cap de 7 dies |
| 4, 5 i 6 | Consolidada i repassada | Al cap de 14, 30 i 60 dies |

- **Encert sense ajuda:** puja un nivell si el concepte és nou o el repàs ja toca;
  si s'encerta abans de la data, no canvia ni el nivell ni la data. Al nivell 6
  es manté i es torna a programar al cap de 60 dies.
- **Encert amb ajuda:** no canvia el nivell; repàs l'endemà.
- **Error al primer intent:** baixa un nivell com a màxim un cop al dia, amb mínim 0; repàs l'endemà amb
  prioritat. Corregir-lo tot seguit no torna a pujar el nivell.
- **Canvi de data o zona horària:** si la data actual no és posterior a la de
  l'últim augment, el nivell no puja.

Fer servir un rellotge injectable per provar-ho; no cal un algoritme adaptatiu
complex.

## 8. Ordre d'entrega

| Fase | Tasques | Resultat comprovable |
| --- | --- | --- |
| 0 | T01–T02 | Base Harmoningo compilable i navegable |
| 1 | T03–T07 | Primera lliçó real: C7 vs Cmaj7, amb piano, so i progrés recuperable |
| 2 | T08–T11 | Exercicis interactius i ruta guiada persistent |
| 3 | T12–T15 | Itinerari complet de símbols i repàs |
| 4 | T16–T19 | Progressions, funcions i dominant de la dominant |
| 5 | T20–T22 | Accessibilitat, verificació final i APK de prova |

Cada tasca té dependències, fitxers previstos, acceptació i verificació a
`todo.md`. Fer-les seqüencialment; aquesta planificació no requereix subagents.
La importació mecànica inicial de la plantilla és l'única tasca que incorpora
molts fitxers de cop; les tasques de funcionalitat es parteixen en peces de
fins a cinc fitxers de codi aproximadament, amb excepcions mecàniques documentades.

## 9. Verificació i definició de fet

Ordres de la plantilla, des de l'arrel d'Harmoningo un cop importada, amb JDK 17
i SDK 36 configurats:

```sh
./gradlew test
./gradlew lint
./gradlew assembleDebug
```

També existeix `./build-apk.sh` per preparar l'entorn i generar l'APK. Quan hi
hagi dependències i proves d'instrumentació configurades i un emulador/mòbil:

```sh
./gradlew connectedDebugAndroidTest
```

**Només en emulador.** Aquesta ordre s'executa a tots els dispositius connectats i,
per defecte, desinstal·la l'app en acabar, cosa que n'esborra el progrés. Desconnectar
el mòbil personal o fixar l'emulador amb `ANDROID_SERIAL`. Al mòbil real, instal·lar
l'APK amb `adb install -r` i fer-hi només comprovacions manuals.

- Després de qualsevol canvi de lògica, refactor o canvi en diversos fitxers:
  executar la suite unitària completa; no substituir-la pel test enfocat.
- Executar les proves d'instrumentació rellevants després de canvis d'UI,
  persistència Android o cicle de vida; suite instrumental completa als checkpoints.
- Conservar els tests de temes, recordatoris i actualitzacions de la plantilla.
- Comparar notes esperades amb taules de referència explícites, no amb resultats
  generats pel mateix algoritme que es prova.
- Provar també respostes incorrectes, claus negres, enharmonia, inversions,
  canvi de tonalitat, mode sense so i interrupcions.
- Comprovar català inicial amb el dispositiu configurat en català, castellà,
  anglès i un idioma no admès; elecció ca/es/en persistent després de reiniciar,
  traduccions completes i canvi d'idioma durant una lliçó sense perdre l'estat.
- Registre d'evidència: comanda exacta, data, entorn/dispositiu, tests passats,
  fallats i omesos, estat de lint/build i cobertura si està instrumentada;
  mai donar una cobertura o un nombre de tests per suposat.
- La qualitat sonora i la comoditat del piano requereixen comprovació real;
  tests automàtics de freqüències o semàntica no les substitueixen.
- No donar per completa una tasca amb comprovacions fallides o no executades;
  si falta un dispositiu o una dependència, deixar el bloqueig explícit.

Al final de cada tasca: actualitzar `todo.md`, `progress.md` i el mapa del projecte
si cal, revisar el diff i fer **un commit local per tasca** (decidit el 2026-12-27),
amb l'ID de la tasca al missatge i només quan les comprovacions passen. No cal
demanar permís per a cada commit. A T01, fer primer un commit amb la plantilla
importada sense modificar i després el de la tasca. Les subtasques (T01b, T02a,
T07a…) tenen commit propi.
No fer push ni publicar cap release automàticament.

## 10. Fora de V1

- Importació, cerca o descàrrega de cançons de Tabs.
- Reconeixement de micròfon, MIDI i avaluació automàtica del piano real.
- Comptes, núvol, backend, monetització i xarxes socials.
- Partitures, solfeig complet o detecció d'altura absoluta.
- Harmonia de jazz avançada, extensions 11/13 i acords alterats complexos.
- Funcions en tonalitats menors, modulacions i dominants secundàries diferents
  de V/V; el motor no ha de bloquejar una ampliació futura.
- Publicació a Google Play, signatura de producció i GitHub Release pública.

## 11. Riscos i punts pendents

| Risc o pendent | Com es resol |
| --- | --- |
| So i tecles no concorden | Model de notes compartit i primera lliçó completa molt aviat |
| Confondre qualitat amb funció | Context tonal explícit i preguntes amb resposta única |
| Piano massa petit | Prova en mòbil estret abans d'ampliar el catàleg |
| Pèrdua de progrés | Persistència per resposta, escriptura atòmica i proves de reinici |
| Exercicis auditius impossibles pel carrer | Mode sense so amb progrés auditiu separat |
| Versions de la plantilla no compilen aquí | Build inicial i registre de l'error sense actualitzacions massives |
| Actualitzador apuntant a `OWNER/REPOSITORY` (valor per defecte de la plantilla) | Buidar `appGithubRepository` a mà, perquè `new-app.sh` no ho fa, i desactivar el control mentre sigui buit (T01b) |
| Canvi de signatura (un altre ordinador, clau debug nova o release) | Risc acceptat per l'usuari: caldrà desinstal·lar i es pot perdre el progrés; avisar-lo abans de fer-ho |
| Tests instrumentals que esborren l'app del mòbil personal | Executar-los només en emulador |
| Canvi de conversa o límit de context | IDs de tasca, evidència i següent acció sempre en fitxers |

Els tres idiomes i el català per defecte ja estan confirmats; per aprovar el
pla, revisar les propostes de l'apartat 2: nom/paquet, ús offline i abast.
El repositori remot de destí encara no està
confirmat i no és necessari per començar ni per generar un APK local.

## 12. Protocol de represa

1. Llegir les instruccions aplicables i, després de la importació, `docs/project-map.md`.
2. Llegir `tasks/progress.md`, aquest pla i només la tasca següent de `tasks/todo.md`.
3. Comprovar `git status` i el diff abans de tocar fitxers; no trepitjar treball aliè.
4. Si el pla no està aprovat, presentar-lo i esperar aprovació d'implementació.
5. Si està aprovat, reprendre la tasca en curs o la primera pendent amb dependències
   completes; fer una breu previsió de fitxers, passos i verificació abans d'editar.
6. Implementar una peça verificable, executar les comprovacions i registrar-ne
   l'evidència abans de passar a la següent tasca.
7. Abans d'esgotar el context: deixar fitxers desats, estat real, errors, ordres
   pendents i la següent acció exacta; no marcar parcialitats com a completes.

Missatge per a un xat nou:

> Continua Harmoningo a partir de tasks/progress.md, tasks/plan.md i
> tasks/todo.md; comprova l'aprovació registrada, reprèn la primera tasca pendent
> amb dependències completes, executa les proves corresponents i actualitza
> l'estat i fes un commit local per tasca, sense push.
