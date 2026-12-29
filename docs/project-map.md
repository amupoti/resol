# Project Map

## Purpose

"ReSol - Aprèn harmonia" is an offline Android app that teaches chord symbols and harmonic
function with guided lessons, an on-screen piano, ear training and spaced review. It was
called Harmoningo until 2026-12-27; this folder keeps that name. The launcher shows "ReSol".
Personal use, V1. Package and application id: `com.amupoti.resol`. It started
from `android-app-template`, whose settings and updater it keeps.

## Stack

- Single module `app`: Kotlin, Jetpack Compose, Material 3, kotlinx.serialization
- Gradle Kotlin DSL, versions in `gradle/libs.versions.toml`
- JDK 17 or 21 (Gradle 8.13 rejects 25), compile/target SDK 36, min SDK 26

## Build And Test

- APK: `./build-apk.sh`, output `app/build/outputs/apk/debug/app-debug.apk`
- Logic, lint and build: `./gradlew test lint assembleDebug`
- UI, audio and storage: `ANDROID_SERIAL=<emulator> ./gradlew connectedDebugAndroidTest`.
  It uninstalls the app and its progress when it ends: emulators only.
- `AccessibilityTest` saves captures under
  `app/build/outputs/connected_android_test_additional_output/`.

## Main Structure

Paths under `app/src/main/java/com/amupoti/resol/`.

- `music/`: pure theory, no Android. `Note`, `Chord` (`ChordQuality` is the list of
  supported chords), `ChordBuilder`, `TonalContext` (scale, numerals, functions, V7/V),
  `Voicing` (smooth progressions between C3 and B4), `RomanNumerals` (text such as
  `iiø7/ii V7/ii ii` to chords in a key), `CircleOfFifths`, `Scales`, `VoiceLeading`.
- `learning/`: content and rules, tested without a device.
  - `Curriculum`: routes and suggested order; no lesson is ever locked. `Lessons` builds any lesson.
  - `SymbolLessons` + `ExerciseFactory`: route A. `HarmonyLessons` +
    `HarmonyExercises`: route B. The same seed always gives the same questions.
  - `AdvancedLessons`: the script of every lesson of routes C to K, written with the question
    types of `LessonMaker` and `Circle-`, `Scale-`, `Voice-` and `ChromaticQuestions`.
  - `SongQuestions`: known songs with their key, chords and YouTube link (route L). See `docs/songs.md`.
  - `Harmonization`: rules and solutions of the exercise with many right answers (K07).
  - `LessonSession`: one run, with save and restore, and the extra rounds after a lesson
    (`SessionKind.PRACTICE`: they count for mastery, but are not saved to resume). `AnswerEvaluator`: corrections.
  - `LearningProgress`: mastery by concept and modality (theory or ear).
    `ReviewScheduler`: what is due, and the review lesson.
  - `SpeedRound`: one-minute rounds. `SpeedRounds.TAUGHT` says which chords each lesson brings
    in; the clock is in `ui/SpeedRoundViewModel`. They do not count for mastery.
  - `Dictation`: progressions to recognise by ear. `DictationStep` says which lessons bring in each
    group of chords and its patterns. Three right at the first try lead to the next group
    (stored in `LearningProgress.dictations`). They do not count for mastery.
  - `PracticeMode`: silent, with sound, at the piano.
- `data/`: `LearningProgressRepository` (one JSON file, atomic writes, unreadable files
  set aside) and `SettingsRepository` (preferences). Export and import are in `ui/ProgressTransfer`.
- `audio/`: `NoteSynthesizer`, `ProgressionTimeline` and `ChordPlayer` (focus, headphones).
- `ui/`: `Theme` (colours and what each one means), home, `LessonScreen` (the activity) and
  `LessonDock` (hint, correction and main button; the answers stay fixed just above it), view models, language. `ui/components/`
  has the piano, `StaffView` (a chord on a treble staff,
  only in explanations; its geometry is in `StaffLayout`), `LessonKey` (a lesson as a key of the path), `StepBar` (progress of a route or a lesson), note buttons, progressions and the circle of fifths.
- `MainActivity.kt`: navigation between home, settings and lesson. `ReSolApplication.kt`: the single player
  and the single progress repository.
- `SettingsScreen.kt`, `AppUpdateChecker.kt`,
  `ApkUpdateInstaller.kt`: from the template. The updater is hidden while
  `appGithubRepository` is empty.

Texts: `res/values` is Catalan (the default), plus `values-es` and `values-en`.
`strings.xml` is UI, `strings_lessons.xml` is explanations, `strings_harmony.xml` is
route B questions. A test checks that the three languages have the same keys.

## Notes For Future Changes

- Code and stored data always use note letters. `NoteNaming` writes them as Do, Re, Mi on
  screen: use `musicText` for symbols, and `{C7}` in texts read with `musicResource`.
- Yellow means "lit" (pressed key, choice, current lesson). Do not use it as decoration.
- `LessonId` and `Concept` names are stored with the progress: never rename them.
- Changing the activities of a lesson: raise `CONTENT_VERSION` in its lessons file.
- New fields in `LearningProgress` need a default value.
- New version: add what changes to `changelogEntries` (`SettingsScreen.kt`), in three languages.
- New chord type: add it to `ChordQuality`; the compiler asks for its name and hint.
- New lesson: `LessonId`, `Curriculum`, its lessons file, texts in three languages and,
  for a new concept, a review question. Tests check all of them.
- A function is only ever asked inside a key and a progression.
- Source of the advanced lessons: `docs/advanced-harmony-curriculum.md`. What it asks for and
  the app does not do is in `docs/backlog.md`.
- Changing the signing key loses the progress on the phone: warn Marcel first.
- Ideas and what is still to be tested: `docs/backlog.md`. The plan, tasks and evidence of V1
  were deleted once finished; they are in the git history (`tasks/`).
