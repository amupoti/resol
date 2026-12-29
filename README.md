# ReSol - Aprèn harmonia

An Android app to learn to read and understand chords: what each symbol means
(maj7, m7b5, sus4, C/E…) and what each chord does inside a key, up to the dominant of the
dominant (V/V) and beyond: circle of fifths, minor mode, secondary dominants, modal
interchange, modulation, jazz and chromatic harmony. It is made for personal use and works
offline.

- **Reading and building chords** (A01–A10): from major and minor to inversions.
- **Understanding progressions** (B01–B06): degrees, functions, cadences and V/V.
- **Advanced harmony** (C01–K07): 51 lessons in nine routes, from easier to harder.
  No lesson is ever locked.
- **Well-known songs** (L01–L04): find the key and the degrees of a few chords from
  23 songs, each with a YouTube link.
- **Chords on a staff and on the keyboard** in the explanations; Settings lets you keep only one.
- **Three modes**: silent (on the go), with sound (includes ear training) and at the piano
  (adds practice that you assess yourself).
- **Extra practice**: when a lesson ends, go on with new questions on the same topic for as
  many rounds as you like.
- **One-minute rounds**: read as many chord symbols as you can, only from the lessons you have
  completed. They get harder as you go, and you compete only with your own record.
- **Dictations**: you hear the tonic and then a progression, and say which chords it has. You can
  compare how your answer sounds. They start with I, IV and V, and new chords come in with the
  lessons you complete.
- **Review**: concepts come back at growing intervals, from one day to two months; mistakes
  come back the next day.
- **Catalan, Spanish and English**, chosen in Settings. Catalan is the default.
- **Notes as letters or syllables**: C, D, E or Do, Re, Mi, also in Settings.

All progress is stored on the device. There are no accounts and no server. In Settings you can
export it to a file and import it on another device.

## Download

The APK of the latest version is in [Releases](https://github.com/amupoti/resol/releases/latest).
Open it on your phone and allow installing apps from that source. Requires Android 8 or later.

## Build

You need Android SDK 36 and JDK 17, which `build-apk.sh` finds by itself.

```shell
./build-apk.sh
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on a phone

With USB debugging enabled:

```shell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The `-r` option keeps your progress. The APK is signed with the debug key of the computer that
builds it (`~/.android/debug.keystore`). An APK built on another computer, or signed with another
key, requires uninstalling the app first, which deletes its progress.

## Publish a version

When a `vX.Y.Z` tag is pushed, `.github/workflows/release-apk.yml` runs the tests, builds the
signed APK and publishes it in GitHub Releases. It reads the key and the passwords from the
`RELEASE_*` secrets of the repository; they are never in the code.

Every version must be signed with the same key. The published APK cannot be installed over a
debug one: export your progress, uninstall the app and import it again.

## Tests

To call `gradlew` directly, `JAVA_HOME` must point to JDK 17 or 21.

```shell
./gradlew test lint assembleDebug
```

```shell
ANDROID_SERIAL=<emulator> ./gradlew connectedDebugAndroidTest
```

The second command **uninstalls the app when it finishes** and deletes its progress: use it only
with an emulator, never with the phone you practise on.

## Limitations

- The sound is synthetic, not a recorded piano.
- The app does not listen to a real piano: you assess that practice yourself.
- The chords of the songs are simplified, and the links need a connection.
- In K07 you can harmonize a melody as you like and every good answer counts. Free composition
  and improvisation are not corrected.
- Checking for updates inside the app only works with the published APK, not with local builds.

More detail: [project map](docs/project-map.md) and the
[backlog](docs/backlog.md) with ideas and what is still to be tested.
