# ReSol - Aprèn harmonia

App Android per aprendre a llegir i entendre acords: què vol dir cada símbol
(maj7, m7b5, sus4, C/E…) i què fa cada acord dins d'una tonalitat, fins a la dominant
de la dominant (V/V), i més enllà: cercle de quintes, mode menor, dominants secundàries,
intercanvi modal, modulació, jazz i harmonia cromàtica. És per a ús personal i funciona sense connexió.

- **Llegir i construir acords** (A01–A10): de major i menor a inversions.
- **Entendre progressions** (B01–B06): graus, funcions, cadències i V/V.
- **Harmonia avançada** (C01–K07): 51 lliçons en nou itineraris, ordenades de menys a
  més difícil. Cap lliçó es bloqueja.
- **Tres modes**: sense so (pel carrer), amb so (inclou l'oïda) i al piano (afegeix
  pràctica que valores tu mateix).
- **Repàs**: els conceptes tornen cada vegada més tard, d'un dia a dos mesos; els errors, l'endemà.
- **Català, castellà i anglès**, amb selector a Ajustos.
- **Notes en lletres o en síl·labes**: C, D, E o Do, Re, Mi, també a Ajustos.

Tot el progrés es desa al dispositiu. No hi ha comptes ni servidor. A Ajustos es pot
exportar a un fitxer i importar-lo en un altre dispositiu.

## Baixar-la

L'APK de l'última versió és a [Releases](https://github.com/amupoti/resol/releases/latest).
Obre'l al mòbil i permet instal·lar apps d'aquesta font. Cal Android 8 o posterior.

## Compilar

Cal l'SDK d'Android 36 i el JDK 17, que `build-apk.sh` busca tot sol.

```shell
./build-apk.sh
```

L'APK de prova queda a `app/build/outputs/apk/debug/app-debug.apk`.

## Instal·lar al mòbil

Amb la depuració USB activada:

```shell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

L'opció `-r` conserva el progrés. Va signat amb la clau debug d'aquest Mac
(`~/.android/debug.keystore`). Un APK compilat en un altre ordinador, o amb una altra
clau, obliga a desinstal·lar l'app, i això n'esborra el progrés.

## Publicar una versió

En pujar una etiqueta `vX.Y.Z`, `.github/workflows/release-apk.yml` passa les proves,
compila l'APK signat i el publica a GitHub Releases. Llegeix la clau i les contrasenyes
dels secrets `RELEASE_*` del repositori; no són mai al codi.

Totes les versions han d'anar signades amb la mateixa clau. L'APK publicat no es pot
instal·lar sobre un de prova: exporta el progrés, desinstal·la l'app i torna'l a importar.

## Proves

Per cridar `gradlew` directament, `JAVA_HOME` ha d'apuntar a un JDK 17 o 21.

```shell
./gradlew test lint assembleDebug
```

```shell
ANDROID_SERIAL=<emulador> ./gradlew connectedDebugAndroidTest
```

La segona ordre **desinstal·la l'app en acabar** i n'esborra el progrés: fes-la servir
només amb un emulador, mai amb el mòbil on practiques.

## Limitacions

- El so és sintètic, no és un piano gravat.
- L'app no escolta el piano real: la pràctica al piano la valores tu.
- A K07 pots harmonitzar una melodia com vulguis i totes les respostes bones compten.
  Compondre i improvisar lliurement no es corregeix.
- Buscar actualitzacions des de l'app només funciona amb l'APK publicat, no amb els que
  es compilen en local.

Més detall: [mapa del projecte](docs/project-map.md),
[verificació](docs/verification.md) i [pla](tasks/plan.md).
