package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.learning.LessonMaker.Companion.ALL
import com.amupoti.resol.learning.LessonMaker.Companion.ALL_MINOR
import com.amupoti.resol.learning.LessonMaker.Companion.A_MINOR
import com.amupoti.resol.learning.LessonMaker.Companion.BORROWING
import com.amupoti.resol.learning.LessonMaker.Companion.C
import com.amupoti.resol.learning.LessonMaker.Companion.EASY
import com.amupoti.resol.learning.LessonMaker.Companion.EASY_MINOR
import com.amupoti.resol.learning.LessonMaker.Companion.MEDIUM
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.Scale
import com.amupoti.resol.music.TonalContext
import kotlin.random.Random

/**
 * Routes C to K, from docs/advanced-harmony-curriculum.md, and L with known songs. Every lesson starts with an
 * example in C major or A minor and ends in other keys, by ear or at the piano.
 */
object AdvancedLessons {
    /** Raise it when activities change: interrupted sessions of older versions restart. */
    const val CONTENT_VERSION = 1

    fun activities(id: LessonId, random: Random): List<Activity> {
        val (concept, hint, script) = SCRIPTS.getValue(id)
        return LessonMaker(concept, res(hint), random).apply(script).activities
    }

    /** One review question, taken from the lessons that teach the concept. */
    fun question(id: String, skill: Skill, random: Random): Exercise? {
        val lessons = SCRIPTS.filterValues { it.concept == skill.concept }.keys.shuffled(random)
        return lessons.firstNotNullOfOrNull { lesson ->
            activities(lesson, random).filterIsInstance<Exercise>()
                .filter { it.modality == skill.modality }.randomOrNull(random)
        }?.let {
            when (it) {
                is ChoiceExercise -> it.copy(id = id)
                is KeysExercise -> it.copy(id = id)
                is HarmonizeExercise -> it.copy(id = id)
            }
        }
    }

    private data class Script(val concept: Concept, val hint: Int, val write: LessonMaker.() -> Unit)

    private val HARD_KEYS = listOf("F", "Bb", "Eb", "Ab", "Db").map { TonalContext(NoteName.parse(it)) }

    private val SCRIPTS: Map<LessonId, Script> = mapOf(
        // C · Circle of fifths
        LessonId.C01 to Script(Concept.FIFTHS, R.string.c01_hint) {
            explain(R.string.c01_intro_title, R.string.c01_intro_body)
            distance(fifth = true, up = true)
            distance(fifth = true, up = true)
            distance(fifth = false, up = true)
            explain(R.string.c01_same_title, R.string.c01_same_body)
            distance(fifth = false, up = false)
            distance(fifth = true, up = false)
            distance(fifth = random.nextBoolean(), up = random.nextBoolean())
            earDistance()
            earDistance()
        },
        LessonId.C02 to Script(Concept.FIFTHS, R.string.c02_hint) {
            explain(R.string.c02_intro_title, R.string.c02_intro_body, circle = true)
            around(1)
            around(1)
            around(-1)
            missingKey()
            explain(R.string.c02_enharmonic_title, R.string.c02_enharmonic_body, circle = true)
            around(-1)
            around(2)
            around(-2)
            missingKey()
        },
        LessonId.C03 to Script(Concept.KEY_SIGNATURES, R.string.c03_hint) {
            explain(R.string.c03_intro_title, R.string.c03_intro_body, circle = true)
            countAccidentals(2)
            changedNote(1)
            countAccidentals(3)
            keyWithAccidentals(2)
            changedNote(3)
            keyWithAccidentals(5)
            countAccidentals(5)
            changedNote(4)
        },
        LessonId.C04 to Script(Concept.RELATIVE_KEYS, R.string.c04_hint) {
            explain(R.string.c04_intro_title, R.string.c04_intro_body, show(A_MINOR, "i iv V i", showNumerals = true))
            relative(EASY, askMinor = true)
            relative(EASY, askMinor = false)
            relative(ALL, askMinor = true)
            tonicOfRelatives(EASY)
            relative(ALL, askMinor = false)
            tonicOfRelatives(ALL)
            earRelative(EASY)
            earRelative(ALL)
        },
        LessonId.C05 to Script(Concept.RELATED_KEYS, R.string.c05_hint) {
            explain(R.string.c05_intro_title, R.string.c05_intro_body, circle = true)
            neighbour(1)
            changedNote(2)
            sharedChord(1, askShared = true)
            neighbour(4)
            sharedChord(1, askShared = false)
            sharedChord(3, askShared = true)
            sharedChord(4, askShared = false)
        },
        LessonId.C06 to Script(Concept.DIATONIC_FIFTHS, R.string.c06_hint) {
            explain(
                R.string.c06_intro_title, R.string.c06_intro_body,
                show(C, DIATONIC_CIRCLE.joinToString(" "), showNumerals = true),
            )
            nextInSequence(EASY)
            tritoneStep(EASY)
            nextInSequence(MEDIUM)
            romans(EASY, SEQUENCES)
            nextInSequence(ALL)
            tritoneStep(ALL)
            chords(ALL, SEQUENCES)
            ear(EASY, listOf("vi ii V I", "I IV V I", "I V vi IV"))
            piano(C, "vi ii V I")
        },
        LessonId.C07 to Script(Concept.TRANSPOSITION, R.string.c07_hint) {
            explain(R.string.c07_intro_title, R.string.c07_intro_body, show(C, "I vi ii V", showNumerals = true))
            transpose(EASY, listOf("I IV V I", "I vi ii V"))
            chordOf(EASY, listOf("ii", "iii", "vi", "IV"))
            transpose(MEDIUM, LOOPS)
            play(MEDIUM, listOf("ii", "iii", "vi", "IV"))
            transpose(ALL, LOOPS)
            earTransposed(EASY, listOf("I IV V I", "I V vi IV"))
            earTransposed(ALL, listOf("I IV V I", "I vi ii V"))
            piano(EASY[1], "I vi ii V")
        },

        // D · Progressions
        LessonId.D01 to Script(Concept.LOOPS, R.string.d01_hint) {
            explain(R.string.d01_intro_title, R.string.d01_intro_body, show(C, "I V vi IV", showNumerals = true))
            numeral(EASY, LOOPS, listOf("vi", "IV", "V"))
            romans(EASY, LOOPS)
            explain(R.string.d01_start_title, R.string.d01_start_body, show(C, "vi IV I V", showNumerals = true))
            chords(MEDIUM, LOOPS)
            romans(MEDIUM, LOOPS)
            transpose(ALL, LOOPS)
            ear(EASY, listOf("I IV V I", "I V vi IV", "vi IV I V"))
            ear(ALL, LOOPS)
            piano(C, "I V vi IV")
        },
        LessonId.D02 to Script(Concept.TURNAROUNDS, R.string.d02_hint) {
            explain(R.string.d02_intro_title, R.string.d02_intro_body, show(C, "I vi ii V", showNumerals = true))
            numeral(EASY, TURNAROUNDS, listOf("ii", "IV", "vi", "iii"))
            romans(EASY, TURNAROUNDS)
            chords(MEDIUM, TURNAROUNDS)
            transpose(MEDIUM, TURNAROUNDS)
            romans(ALL, TURNAROUNDS)
            ear(EASY, listOf("I vi ii V", "I IV V I", "iii vi ii V"))
            ear(ALL, listOf("I vi IV V", "iii vi ii V", "I V vi IV"))
            piano(C, "I vi ii V")
        },
        LessonId.D03 to Script(Concept.ENDINGS, R.string.d03_hint) {
            explain(R.string.d03_intro_title, R.string.d03_intro_body, show(C, "I IV V vi", showNumerals = true))
            classify(EASY, R.string.ask_ending, ENDINGS)
            classify(EASY, R.string.ask_ending, ENDINGS)
            romans(MEDIUM, ENDINGS.map { it.first })
            classify(ALL, R.string.ask_ending, ENDINGS)
            chords(ALL, ENDINGS.map { it.first })
            classify(EASY, R.string.ask_ear_which_ending, ENDINGS.take(2), listen = true)
            classify(ALL, R.string.ask_ear_which_ending, ENDINGS, listen = true)
            piano(C, "I IV V vi")
        },
        LessonId.D04 to Script(Concept.SUBSTITUTION, R.string.d04_hint) {
            explain(R.string.d04_intro_title, R.string.d04_intro_body, show(C, "I ii V vi", showNumerals = true))
            substitute(EASY)
            substitute(EASY)
            romans(MEDIUM, listOf("I IV V I", "I ii V I", "I IV vii° I", "I ii V vi"))
            substitute(MEDIUM)
            substitute(ALL)
            ear(EASY, listOf("I IV V I", "I IV V vi"))
            ear(ALL, listOf("I ii V I", "I ii V vi", "I IV I V"))
        },
        LessonId.D05 to Script(Concept.DIATONIC_FIFTHS, R.string.d05_hint) {
            explain(R.string.d05_intro_title, R.string.d05_intro_body, show(C, "iii vi ii V I", showNumerals = true))
            nextInSequence(MEDIUM)
            romans(MEDIUM, LONG)
            transpose(MEDIUM, LONG)
            numeral(ALL, LONG, listOf("iii", "vi", "ii", "vii°"))
            chords(ALL, LONG)
            transpose(ALL, LONG)
            ear(EASY, listOf("iii vi ii V I", "I IV I V I", "I V vi IV I"))
            ear(ALL, listOf("iii vi ii V I", "I vi IV V I", "I IV vii° iii vi"))
            piano(C, "iii vi ii V I")
        },

        // E · Minor keys
        LessonId.E01 to Script(Concept.MINOR_SCALES, R.string.e01_hint) {
            val forms = listOf(Scale.NATURAL_MINOR, Scale.HARMONIC_MINOR, Scale.MELODIC_MINOR)
            explain(R.string.e01_intro_title, R.string.e01_intro_body)
            minorNote(EASY_MINOR, forms.take(2))
            scaleName(forms)
            minorNote(EASY_MINOR, forms)
            scaleName(forms)
            minorNote(ALL_MINOR, forms)
            minorNote(ALL_MINOR, forms)
            earScale(forms.take(2))
            earScale(forms)
        },
        LessonId.E02 to Script(Concept.MINOR_CHORDS, R.string.e02_hint) {
            val patterns = listOf("i VII VI VII", "i iv v i", "i VI III VII", "i iv VII III")
            val degrees = listOf("III", "iv", "VI", "VII", "v", "ii°")
            explain(
                R.string.e02_intro_title, R.string.e02_intro_body,
                show(A_MINOR, "i ii° III iv v VI VII", showNumerals = true),
            )
            chordOf(EASY_MINOR, degrees)
            numeral(EASY_MINOR, patterns, listOf("III", "iv", "VI", "VII"))
            play(EASY_MINOR, degrees)
            romans(ALL_MINOR, patterns)
            chordOf(ALL_MINOR, degrees)
            transpose(ALL_MINOR, patterns)
            ear(EASY_MINOR, listOf("i iv v i", "i VI III VII"))
            ear(ALL_MINOR, patterns.take(3))
            piano(A_MINOR, "i VII VI VII")
        },
        LessonId.E03 to Script(Concept.MINOR_CADENCES, R.string.e03_hint) {
            val patterns = listOf("i iv v i", "i iv V i", "i VI V i", "i VI v i")
            explain(R.string.e03_intro_title, R.string.e03_intro_body, show(A_MINOR, "i iv v i", showNumerals = true))
            explain(R.string.e03_raised_title, R.string.e03_raised_body, show(A_MINOR, "i iv V i", focus = 2, showNumerals = true))
            numeral(EASY_MINOR, patterns, listOf("v", "V"))
            foreignNote(EASY_MINOR, listOf("V", "V7"))
            resolve(EASY_MINOR, listOf("V7" to "i", "vii°7" to "i"))
            play(EASY_MINOR, listOf("V", "V7"))
            foreignNote(ALL_MINOR, listOf("V", "V7"))
            chords(ALL_MINOR, patterns)
            ear(EASY_MINOR, patterns.take(2))
            ear(ALL_MINOR, patterns.take(2))
        },
        LessonId.E04 to Script(Concept.MINOR_CADENCES, R.string.e04_hint) {
            val patterns = listOf("iiø7 V7 i", "iv V7 i", "VI V7 i", "i iv i")
            explain(R.string.e04_intro_title, R.string.e04_intro_body, show(A_MINOR, "iiø7 V7 i", showNumerals = true))
            numeral(EASY_MINOR, patterns, listOf("iiø7", "V7", "iv"))
            chordOf(EASY_MINOR, listOf("iiø7", "V7", "iv"))
            play(EASY_MINOR, listOf("iiø7", "V7"))
            romans(ALL_MINOR, patterns)
            play(ALL_MINOR, listOf("iiø7", "V7"))
            transpose(ALL_MINOR, patterns)
            ear(EASY_MINOR, listOf("iiø7 V7 i", "i iv i"))
            ear(ALL_MINOR, listOf("iiø7 V7 i", "VI V7 i", "i iv i"))
            piano(A_MINOR, "iiø7 V7 i")
        },

        // F · Voice leading
        LessonId.F01 to Script(Concept.VOICE_LEADING, R.string.f01_hint) {
            explain(R.string.f01_intro_title, R.string.f01_intro_body, show(C, "I vi IV I", showNumerals = true))
            commonNote(EASY, ONE_COMMON)
            countCommon(EASY, ANY_COMMON)
            commonNote(MEDIUM, ONE_COMMON)
            countCommon(MEDIUM, ANY_COMMON)
            commonNote(ALL, ONE_COMMON)
            countCommon(ALL, ANY_COMMON)
        },
        LessonId.F02 to Script(Concept.VOICE_LEADING, R.string.f02_hint) {
            val f = Chord(NoteName.parse("F"), ChordQuality.MAJOR, NoteName.parse("C"))
            explain(R.string.f02_intro_title, R.string.f02_intro_body, chords = listOf(C.triad(1), f))
            nearest(EASY, ONE_COMMON)
            voiceGoesTo(EASY, ONE_COMMON)
            playNearest(EASY, ONE_COMMON)
            nearest(MEDIUM, MOVING)
            voiceGoesTo(MEDIUM, MOVING)
            nearest(ALL, MOVING)
            playNearest(ALL, MOVING)
            piano(C, "I IV64 I V6")
        },
        LessonId.F03 to Script(Concept.MOTION, R.string.f03_hint) {
            explain(R.string.f03_intro_title, R.string.f03_intro_body)
            motion(EASY, listen = false)
            motion(EASY, listen = false)
            motion(MEDIUM, listen = false)
            motion(ALL, listen = false)
            motion(EASY, listen = true)
            motion(ALL, listen = true)
        },
        LessonId.F04 to Script(Concept.GUIDE_TONES, R.string.f04_hint) {
            val pairs = listOf("ii7 V7", "V7 Imaj7", "vi7 ii7", "iii7 vi7")
            val sevenths = listOf("ii7", "V7", "Imaj7", "vi7", "IVmaj7")
            explain(R.string.f04_intro_title, R.string.f04_intro_body, show(C, "ii7 V7 Imaj7", showNumerals = true))
            guidePair(EASY, sevenths.take(3))
            guideMove(EASY, pairs.take(2))
            guideStays(EASY, pairs.take(2))
            guidePair(ALL, sevenths)
            guideMove(ALL, pairs)
            guideStays(ALL, pairs)
            ear(ALL, listOf("ii7 V7 Imaj7", "IVmaj7 ii7 Imaj7", "ii7 V7 vi7"))
            piano(C, "ii7 V7 Imaj7")
        },
        LessonId.F05 to Script(Concept.BASS_LINES, R.string.f05_hint) {
            val lines = listOf("I V6 vi", "I V vi")
            explain(R.string.f05_intro_title, R.string.f05_intro_body, show(C, "I V6 vi V", showNumerals = true))
            bassLine(EASY, BASS_LINES)
            numeral(EASY, BASS_LINES, listOf("V6", "I6", "V64"))
            bassLine(MEDIUM, BASS_LINES)
            explain(R.string.f05_open_title, R.string.f05_open_body)
            spacing(EASY)
            spacing(ALL)
            play(ALL, listOf("V6", "I6", "V64", "IV6"))
            classify(
                EASY, R.string.ask_ear_bass,
                listOf(lines[0] to R.string.bass_steps, lines[1] to R.string.bass_leaps), listen = true,
            )
            classify(
                ALL, R.string.ask_ear_bass,
                listOf("vi V6 I" to R.string.bass_steps, "vi V I" to R.string.bass_leaps, "I V6 vi" to R.string.bass_steps),
                listen = true,
            )
            piano(C, "I V6 vi V")
        },

        // G · Secondary dominants
        LessonId.G01 to Script(Concept.APPLIED_DOMINANTS, R.string.g01_hint) {
            val patterns = listOf("I V7/ii ii V7", "I V7/vi vi IV", "I V7/V V7 I")
            val about = listOf("V7/ii", "V7/vi", "V7/V")
            explain(
                R.string.g01_intro_title, R.string.g01_intro_body,
                show(C, "I V7/ii ii V7 I", focus = 1, showNumerals = true),
            )
            resolve(EASY, about.map { it to it.substringAfter('/') })
            foreignNote(EASY, about)
            numeral(EASY, patterns, about)
            chordOf(MEDIUM, about)
            play(MEDIUM, about)
            resolve(ALL, about.map { it to it.substringAfter('/') })
            ear(EASY, listOf("I V7/ii ii V7", "I vi ii V7"))
            ear(ALL, listOf("I V7/ii ii V7", "I V7/vi vi IV", "I IV V7 I"))
            piano(C, "I V7/ii ii V7 I")
        },
        LessonId.G02 to Script(Concept.APPLIED_DOMINANTS, R.string.g02_hint) {
            val patterns = listOf("I V7/iii iii IV", "I V7/IV IV V7", "I V7/vi IV V7", "I V7/ii ii V7")
            val about = listOf("V7/iii", "V7/IV", "V7/ii", "V7/vi")
            explain(R.string.g02_intro_title, R.string.g02_intro_body, show(C, "I V7/IV IV V7 I", focus = 1, showNumerals = true))
            chordOf(EASY, about)
            foreignNote(EASY, about)
            explain(R.string.g02_deceptive_title, R.string.g02_deceptive_body, show(C, "I V7/vi IV V7 I", focus = 1, showNumerals = true))
            numeral(MEDIUM, patterns, about)
            resolve(ALL, about.map { it to it.substringAfter('/') })
            romans(ALL, patterns)
            play(ALL, about)
            ear(EASY, listOf("I V7/vi vi IV", "I V7/vi IV V7"))
            ear(ALL, patterns)
        },
        LessonId.G03 to Script(Concept.RELATED_TWO_FIVE, R.string.g03_hint) {
            val patterns = listOf("iiø7/ii V7/ii ii", "ii7/IV V7/IV IV", "iiø7/vi V7/vi vi", "ii7/V V7/V V")
            val about = listOf("iiø7/ii", "ii7/IV", "iiø7/vi")
            explain(R.string.g03_intro_title, R.string.g03_intro_body, show(C, "I iiø7/ii V7/ii ii V7", showNumerals = true))
            numeral(EASY, patterns, about)
            chordOf(EASY, about)
            romans(MEDIUM, patterns)
            resolve(MEDIUM, listOf("iiø7/ii" to "V7/ii", "ii7/IV" to "V7/IV", "iiø7/vi" to "V7/vi"))
            chords(ALL, patterns)
            play(ALL, about)
            ear(EASY, listOf("iiø7/ii V7/ii ii", "ii7 V7 I"))
            ear(ALL, patterns.take(3))
            piano(C, "iiø7/ii V7/ii ii")
        },
        LessonId.G04 to Script(Concept.DOMINANT_CHAINS, R.string.g04_hint) {
            val patterns = listOf("V7/vi V7/ii V7/V V7 I", "vi V7/ii V7/V V7 I", "vi ii V7/V V7 I")
            explain(
                R.string.g04_intro_title, R.string.g04_intro_body,
                show(C, "V7/vi V7/ii V7/V V7 I", showNumerals = true),
            )
            resolve(EASY, CHAIN, R.string.ask_chain_next)
            numeral(EASY, patterns, listOf("V7/vi", "V7/ii", "V7/V"))
            resolve(MEDIUM, CHAIN, R.string.ask_chain_next)
            chords(MEDIUM, patterns)
            transpose(ALL, patterns)
            romans(ALL, patterns)
            ear(EASY, listOf("V7/vi V7/ii V7/V V7 I", "iii vi ii V7 I"))
            ear(ALL, listOf("V7/vi V7/ii V7/V V7 I", "iii vi ii V7 I", "I V vi IV I"))
            piano(C, "V7/vi V7/ii V7/V V7 I")
        },
        LessonId.G05 to Script(Concept.APPLIED_DIMINISHED, R.string.g05_hint) {
            val patterns = listOf("I vii°7/ii ii V7", "I vii°7/V V I", "I vii°7/vi vi IV")
            val about = listOf("vii°7/ii", "vii°7/V", "vii°7/vi")
            explain(R.string.g05_intro_title, R.string.g05_intro_body, show(C, "I vii°7/ii ii V7 I", focus = 1, showNumerals = true))
            resolve(EASY, about.map { it to it.substringAfter('/') })
            chordOf(EASY, about)
            numeral(MEDIUM, patterns, about)
            bassLine(MEDIUM, listOf("I vii°7/ii ii", "IV vii°7/V V", "V vii°7/vi vi"))
            resolve(ALL, about.map { it to it.substringAfter('/') })
            play(ALL, about)
            ear(EASY, listOf("I vii°7/ii ii V7", "I vi ii V7"))
            ear(ALL, patterns)
            piano(C, "I vii°7/ii ii V7 I")
        },

        // H · Borrowed chords and modes
        LessonId.H01 to Script(Concept.MINOR_PLAGAL, R.string.h01_hint) {
            val patterns = listOf("I IV iv I", "I vi iv I", "I IV V I", "I iv V I")
            explain(R.string.h01_intro_title, R.string.h01_intro_body, show(C, "I IV iv I", focus = 2, showNumerals = true))
            foreignNote(EASY, listOf("iv"))
            numeral(EASY, patterns, listOf("iv", "IV"))
            outsider(BORROWING, listOf("I IV iv I", "I vi iv I", "I iv V I"))
            play(BORROWING, listOf("iv"))
            chords(BORROWING, patterns)
            foreignNote(BORROWING, listOf("iv"))
            ear(EASY, listOf("I IV iv I", "I IV V I"))
            ear(BORROWING, patterns.take(3))
            piano(C, "I IV iv I")
        },
        LessonId.H02 to Script(Concept.BORROWED_CHORDS, R.string.h02_hint) {
            val patterns = listOf("I bVII IV I", "I bVI bVII I", "I IV bVII I", "I V IV I")
            explain(R.string.h02_intro_title, R.string.h02_intro_body, show(C, "I bVII IV I", focus = 1, showNumerals = true))
            foreignNote(EASY, listOf("bVII"))
            chordOf(EASY, listOf("bVII", "bVI"))
            explain(R.string.h02_six_title, R.string.h02_six_body, show(C, "I bVI bVII I", showNumerals = true))
            numeral(BORROWING, patterns, listOf("bVII", "bVI"))
            outsider(BORROWING, listOf("I bVII IV I", "I IV bVII I", "I V bVII IV"))
            play(BORROWING, listOf("bVII", "bVI"))
            romans(BORROWING, patterns)
            ear(EASY, listOf("I bVI bVII I", "I V IV I"))
            ear(BORROWING, listOf("I bVII IV I", "I bVI bVII I", "I V IV I"))
            piano(C, "I bVI bVII I")
        },
        LessonId.H03 to Script(Concept.BORROWED_CHORDS, R.string.h03_hint) {
            val patterns = listOf("I bIII IV I", "I bIII bVII IV", "I bVI iv I", "I iii IV I")
            val about = listOf("bIII", "bVI", "bVII", "iv")
            explain(R.string.h03_intro_title, R.string.h03_intro_body, show(C, "I bIII IV I", focus = 1, showNumerals = true))
            lender(EASY, about)
            chordOf(BORROWING, about)
            numeral(BORROWING, patterns, about)
            outsider(BORROWING, listOf("I bIII IV I", "I bVI IV I", "I V bIII IV"))
            transpose(BORROWING, patterns)
            play(BORROWING, about)
            ear(EASY, listOf("I bIII IV I", "I iii IV I"))
            ear(BORROWING, patterns.take(3))
            piano(C, "I bIII IV I")
        },
        LessonId.H04 to Script(Concept.MODES, R.string.h04_hint) {
            val modes = listOf(Scale.DORIAN, Scale.MIXOLYDIAN)
            explain(R.string.h04_intro_title, R.string.h04_intro_body)
            modeColour(modes)
            scaleName(modes + Scale.MAJOR + Scale.NATURAL_MINOR)
            modeParent(modes)
            modeColour(modes)
            scaleName(modes + Scale.MAJOR + Scale.NATURAL_MINOR)
            earScale(listOf(Scale.DORIAN, Scale.NATURAL_MINOR))
            earScale(listOf(Scale.MIXOLYDIAN, Scale.MAJOR))
        },
        LessonId.H05 to Script(Concept.MODES, R.string.h05_hint) {
            val modes = listOf(Scale.PHRYGIAN, Scale.LYDIAN)
            val all = modes + Scale.DORIAN + Scale.MIXOLYDIAN
            explain(R.string.h05_intro_title, R.string.h05_intro_body)
            modeColour(modes)
            scaleName(all)
            modeParent(modes)
            modeColour(all)
            scaleName(all)
            modeParent(all)
            earScale(listOf(Scale.PHRYGIAN, Scale.NATURAL_MINOR))
            earScale(listOf(Scale.LYDIAN, Scale.MAJOR))
            earScale(all)
        },

        // I · Modulation
        LessonId.I01 to Script(Concept.TONICIZATION, R.string.i01_hint) {
            val back = listOf("I V7/V V V7 I" to "I", "I V7/ii ii V7 I" to "I")
            val away = listOf("I V7/V V V7/V V" to "V", "I V7/vi vi V7/vi vi" to "vi")
            val labels = back.map { it.first to R.string.key_returns } + away.map { it.first to R.string.key_changes }
            explain(R.string.i01_intro_title, R.string.i01_intro_body, show(C, back[0].first, showNumerals = true))
            explain(R.string.i01_stay_title, R.string.i01_stay_body, show(C, "I vi V7/V V IV/V V7/V V", showNumerals = true))
            restingKey(EASY, back + away)
            classify(EASY, R.string.ask_key_change, labels)
            restingKey(MEDIUM, back + away)
            classify(ALL, R.string.ask_key_change, labels)
            restingKey(ALL, back + away)
            classify(EASY, R.string.ask_ear_key_change, listOf(labels[0], labels[2]), listen = true)
            classify(ALL, R.string.ask_ear_key_change, labels, listen = true)
        },
        LessonId.I02 to Script(Concept.PIVOT_CHORDS, R.string.i02_hint) {
            val patterns = listOf("I vi=ii V7/V V", "I ii=vi V7/IV IV", "I IV=VI V7/vi vi")
            explain(R.string.i02_intro_title, R.string.i02_intro_body, show(C, "I vi=ii V7/V V ii/V V7/V V", focus = 1, showNumerals = true))
            pivotDegree(EASY, listOf("V"))
            sharedChord(1, askShared = true)
            newDominant(EASY, listOf("V", "IV"))
            pivotDegree(MEDIUM, listOf("V", "IV"))
            chords(MEDIUM, patterns)
            newDominant(ALL, listOf("V", "IV", "vi"))
            pivotDegree(ALL, listOf("V", "IV", "vi"))
            val labels = listOf("I vi=ii V7/V V" to R.string.key_changes, "I vi ii V7 I" to R.string.key_returns)
            classify(EASY, R.string.ask_ear_key_change, labels, listen = true)
            classify(ALL, R.string.ask_ear_key_change, labels + ("I IV=VI V7/vi vi" to R.string.key_changes), listen = true)
            piano(C, "I vi V7/V V")
        },
        LessonId.I03 to Script(Concept.DISTANT_KEYS, R.string.i03_hint) {
            val direct = listOf("I IV V7 I II V/II II" to "II", "I IV V7 I bII V/bII bII" to "bII")
            val prepared = listOf("I IV I V7/II II" to "II", "I IV I V7/bII bII" to "bII", "I IV I V7/bIII bIII" to "bIII")
            val labels = direct.map { it.first to R.string.change_direct } + prepared.map { it.first to R.string.change_prepared }
            val near = listOf("C", "G", "F", "D").map { TonalContext(NoteName.parse(it)) }
            explain(R.string.i03_intro_title, R.string.i03_intro_body, show(C, direct[0].first, showNumerals = true))
            restingKey(EASY, direct)
            explain(R.string.i03_prepared_title, R.string.i03_prepared_body, show(C, prepared[2].first, showNumerals = true))
            newDominant(near, listOf("II", "bII", "bIII"))
            classify(near, R.string.ask_change_kind, labels)
            restingKey(near, direct + prepared)
            newDominant(near, listOf("II", "bII", "bIII", "III"))
            classify(near, R.string.ask_change_kind, labels)
            classify(near, R.string.ask_ear_key_change, listOf("I IV I V7/II II" to R.string.key_changes, "I IV I V7 I" to R.string.key_returns), listen = true)
            classify(near, R.string.ask_ear_key_change, listOf("I IV I V7/bII bII" to R.string.key_changes, "I IV ii V7 I" to R.string.key_returns, "I vi IV V7 I" to R.string.key_returns), listen = true)
        },
        LessonId.I04 to Script(Concept.ENHARMONIC, R.string.i04_hint) {
            val near = listOf("C", "G", "D", "A").map { TonalContext(NoteName.parse(it)) }
            val journeys = listOf("I V7/bVI bVI +6 V7 I", "I V7/vi vi iv V7 I", "I V7/ii ii iv V7 I")
            explain(R.string.i04_intro_title, R.string.i04_intro_body, show(C, "I bVI +6 V I", focus = 2, showNumerals = true))
            respelledDominant(HARD_KEYS)
            explain(R.string.i04_dim_title, R.string.i04_dim_body, chords = listOf(Chord(NoteName.parse("B"), ChordQuality.DIMINISHED_SEVENTH)))
            diminishedDoor(EASY)
            respelledDominant(HARD_KEYS)
            diminishedDoor(EASY + near)
            explain(R.string.i04_return_title, R.string.i04_return_body, show(C, journeys[0], showNumerals = true))
            numeral(near, journeys, listOf("+6", "V7/bVI", "bVI"))
            romans(near, journeys)
            ear(near, listOf("I V7/bVI bVI +6 V7 I", "I IV vi ii V7 I"))
        },

        // J · Jazz harmony
        LessonId.J01 to Script(Concept.TENSIONS, R.string.j01_hint) {
            val patterns = listOf("ii7 V7 Imaj7", "ii9 V13 Imaj9", "ii9 V9 Imaj7")
            explain(R.string.j01_intro_title, R.string.j01_intro_body, show(C, "ii9 V13 Imaj9", showNumerals = true))
            tension(EASY, altered = false, askName = false)
            chordOf(EASY, listOf("ii9", "V9", "Imaj9"))
            play(EASY, listOf("ii9", "V9", "Imaj9"))
            tension(ALL, altered = false, askName = true)
            chords(ALL, patterns)
            play(ALL, listOf("ii9", "V9", "Imaj9"))
            val sounds = listOf("ii7 V7 Imaj7" to R.string.sound_sevenths, "ii9 V13 Imaj9" to R.string.sound_tensions)
            classify(EASY, R.string.ask_ear_tensions, sounds, listen = true)
            classify(ALL, R.string.ask_ear_tensions, sounds, listen = true)
            piano(C, "ii9 V13 Imaj9")
        },
        LessonId.J02 to Script(Concept.ALTERED_DOMINANTS, R.string.j02_hint) {
            explain(R.string.j02_intro_title, R.string.j02_intro_body, show(C, "ii7 V7b9 Imaj7", focus = 1, showNumerals = true))
            tension(EASY, altered = true, askName = false)
            tension(EASY, altered = true, askName = true)
            foreignNote(EASY, listOf("V7b9"))
            tension(ALL, altered = true, askName = false)
            play(ALL, listOf("V7b9"))
            tension(ALL, altered = true, askName = true)
            val sounds = listOf("ii7 V7 Imaj7" to R.string.sound_plain_dominant, "ii7 V7b9 Imaj7" to R.string.sound_altered_dominant)
            classify(EASY, R.string.ask_ear_altered, sounds, listen = true)
            classify(ALL, R.string.ask_ear_altered, sounds, listen = true)
            piano(C, "ii7 V7b9 Imaj7")
        },
        LessonId.J03 to Script(Concept.TRITONE_SUBSTITUTION, R.string.j03_hint) {
            val patterns = listOf("ii7 V7 Imaj7", "ii7 subV7 Imaj7", "ii7 V7 vi7")
            explain(R.string.j03_intro_title, R.string.j03_intro_body, show(C, "ii7 subV7 Imaj7", focus = 1, showNumerals = true))
            sharedGuides(EASY)
            chordOf(EASY, listOf("subV7"))
            bassLine(BORROWING, listOf("ii7 subV7 Imaj7"))
            sharedGuides(BORROWING)
            chords(BORROWING, patterns)
            play(BORROWING, listOf("subV7"))
            ear(EASY, patterns.take(2))
            ear(BORROWING, patterns)
            piano(C, "ii7 subV7 Imaj7")
        },
        LessonId.J04 to Script(Concept.BACKDOOR, R.string.j04_hint) {
            val patterns = listOf("iv7 bVII7 Imaj7", "ii7 V7 Imaj7", "ii7 subV7 Imaj7")
            val passing = listOf("Imaj7 #i°7 ii7", "ii7 #ii°7 iii7", "Imaj7 vi7 ii7")
            explain(R.string.j04_intro_title, R.string.j04_intro_body, show(C, "Imaj7 iv7 bVII7 Imaj7", showNumerals = true))
            chordOf(EASY, listOf("bVII7", "iv7"))
            resolve(EASY, listOf("bVII7" to "Imaj7", "V7" to "Imaj7", "iv7" to "bVII7"))
            explain(R.string.j04_passing_title, R.string.j04_passing_body, show(C, "Imaj7 #i°7 ii7 V7", focus = 1, showNumerals = true))
            bassLine(EASY, passing.take(2))
            numeral(EASY, patterns + passing, listOf("#i°7", "#ii°7", "bVII7"))
            chords(BORROWING, patterns)
            play(EASY, listOf("#i°7", "bVII7", "iv7"))
            ear(EASY, patterns.take(2))
            ear(BORROWING, patterns)
            piano(C, "iv7 bVII7 Imaj7")
        },
        LessonId.J05 to Script(Concept.ROOTLESS, R.string.j05_hint) {
            explain(R.string.j05_intro_title, R.string.j05_intro_body, show(C, "ii9 V9 Imaj9", showNumerals = true))
            guidePair(EASY, listOf("ii7", "V7", "Imaj7"))
            rootlessNotes(EASY)
            rootlessName(EASY)
            rootlessNotes(MEDIUM)
            rootlessName(ALL)
            rootlessNotes(ALL)
            piano(C, "ii9 V9 Imaj9")
        },
        LessonId.J07 to Script(Concept.ALT_DOMINANTS, R.string.j07_hint) {
            explain(R.string.j07_intro_title, R.string.j07_intro_body, show(C, "ii7 V7alt Imaj7", focus = 1, showNumerals = true))
            altNotes(EASY)
            altOutsider(EASY)
            explain(R.string.j07_trick_title, R.string.j07_trick_body)
            altScale(EASY)
            altNotes(MEDIUM_FLAT)
            altScale(MEDIUM_FLAT)
            altOutsider(MEDIUM_FLAT)
            val sounds = listOf("ii7 V7 Imaj7" to R.string.sound_plain_dominant, "ii7 V7alt Imaj7" to R.string.sound_alt_dominant)
            classify(EASY, R.string.ask_ear_altered, sounds, listen = true)
            classify(MEDIUM_FLAT, R.string.ask_ear_altered, sounds, listen = true)
            piano(C, "ii7 V7alt Imaj7")
        },
        LessonId.J08 to Script(Concept.CHORD_SCALES, R.string.j08_hint) {
            explain(R.string.j08_intro_title, R.string.j08_intro_body, show(C, "ii7 V7 Imaj7", showNumerals = true))
            chordScale(EASY, listOf("ii7", "V7", "Imaj7"))
            chordScale(EASY, listOf("ii7", "V7", "Imaj7"))
            scaleChord(EASY)
            explain(R.string.j08_avoid_title, R.string.j08_avoid_body, show(C, "Imaj7 IVmaj7", showNumerals = true))
            avoidNote(EASY)
            chordScale(ALL, listOf("iii7", "IVmaj7", "vi7"))
            avoidNote(ALL)
            scaleChord(ALL)
            earScale(listOf(Scale.DORIAN, Scale.MIXOLYDIAN))
            earScale(listOf(Scale.DORIAN, Scale.MIXOLYDIAN, Scale.LYDIAN))
            piano(C, "ii7 V7 Imaj7")
        },
        LessonId.J06 to Script(Concept.BLUES, R.string.j06_hint) {
            val lines = listOf("I7 IV7 I7 I7", "IV7 IV7 I7 I7", "V7 IV7 I7 V7", "I7 V7/ii ii7 V7")
            explain(R.string.j06_intro_title, R.string.j06_intro_body, show(C, BLUES, showNumerals = true))
            bluesBar(EASY, askNumeral = true)
            bluesBar(EASY, askNumeral = false)
            bluesBar(MEDIUM, askNumeral = false)
            explain(R.string.j06_change_title, R.string.j06_change_body, show(C, "I7 V7/ii ii7 V7 I7", showNumerals = true))
            chords(MEDIUM, lines)
            numeral(MEDIUM, lines, listOf("V7/ii", "ii7", "IV7"))
            bluesBar(ALL, askNumeral = true)
            ear(EASY, lines.drop(1).take(2))
            ear(ALL, lines.drop(1))
            piano(C, "I7 IV7 V7")
        },
        LessonId.J09 to Script(Concept.BLUES_VARIANTS, R.string.j09_hint) {
            val swaps = listOf("I7 subV7/ii ii7 subV7", "I7 V7/ii ii7 V7", "V7 IV7 I7 V7", "ii7 V7 I7 V7")
            explain(R.string.j09_intro_title, R.string.j09_intro_body, show(C, QUICK_BLUES, focus = 1, showNumerals = true))
            variantBar(EASY, jazz = false)
            explain(R.string.j09_jazz_title, R.string.j09_jazz_body, show(C, JAZZ_BLUES, showNumerals = true))
            variantBar(EASY, jazz = true)
            variantBar(MEDIUM, jazz = true)
            explain(R.string.j09_swap_title, R.string.j09_swap_body, show(C, swaps.first(), showNumerals = true))
            tritoneSwap(EASY)
            chords(BORROWING, swaps)
            tritoneSwap(BORROWING)
            ear(EASY, listOf("I7 IV7 I7 I7", "I7 I7 I7 I7"))
            ear(BORROWING, listOf("V7 IV7 I7 V7", "ii7 V7 I7 V7", "I7 subV7/ii ii7 subV7"))
            piano(C, swaps.first())
        },

        // K · Chromatic harmony and composition
        LessonId.K01 to Script(Concept.NEAPOLITAN, R.string.k01_hint) {
            val patterns = listOf("i bII6 V7 i", "i iv V7 i", "i iiø7 V7 i")
            explain(R.string.k01_intro_title, R.string.k01_intro_body, show(A_MINOR, "i bII6 V7 i", focus = 1, showNumerals = true))
            foreignNote(EASY_MINOR, listOf("bII6"))
            numeral(EASY_MINOR, patterns, listOf("bII6", "iv", "iiø7"))
            bassLine(EASY_MINOR, listOf("i bII6 V7"))
            play(EASY_MINOR, listOf("bII6"))
            chords(ALL_MINOR, patterns)
            transpose(ALL_MINOR, patterns)
            ear(EASY_MINOR, listOf("i bII6 V7 i", "i iiø7 V7 i"))
            ear(ALL_MINOR, patterns)
            piano(A_MINOR, "i bII6 V7 i")
        },
        LessonId.K02 to Script(Concept.AUGMENTED_SIXTH, R.string.k02_hint) {
            val patterns = listOf("i +6 V i", "i iv V i", "i VI V i", "i bII6 V i")
            explain(R.string.k02_intro_title, R.string.k02_intro_body, show(A_MINOR, "i +6 V i", focus = 1, showNumerals = true))
            sixthOpens(EASY_MINOR)
            foreignNote(EASY_MINOR, listOf("+6"))
            resolve(EASY_MINOR, listOf("+6" to "V", "V7" to "i"))
            numeral(ALL_MINOR, patterns, listOf("+6", "VI", "bII6"))
            sixthOpens(ALL_MINOR)
            romans(ALL_MINOR, patterns)
            ear(EASY_MINOR, listOf("i +6 V i", "i iv V i"))
            ear(ALL_MINOR, listOf("i +6 V i", "i iv V i", "i bII6 V i"))
            piano(A_MINOR, "i +6 V i")
        },
        LessonId.K06 to Script(Concept.SIXTH_TYPES, R.string.k06_hint) {
            val patterns = listOf("i +6it V i", "i +6fr V i", "i bII6 V i", "i iv V i")
            explain(R.string.k06_intro_title, R.string.k06_intro_body, show(A_MINOR, "i +6fr V i", focus = 1, showNumerals = true))
            sixthNotes(EASY_MINOR)
            sixthName(EASY_MINOR)
            play(EASY_MINOR, listOf("+6it", "+6fr"))
            numeral(EASY_MINOR, patterns, listOf("+6it", "+6fr", "bII6"))
            sixthName(ALL_MINOR)
            sixthNotes(ALL_MINOR)
            play(ALL_MINOR, listOf("+6it", "+6fr"))
            ear(EASY_MINOR, listOf("i +6fr V i", "i iv V i"))
            ear(ALL_MINOR, listOf("i +6fr V i", "i iv V i", "i bII6 V i"))
            piano(A_MINOR, "i +6fr V i")
        },
        LessonId.K03 to Script(Concept.CHROMATIC_MEDIANTS, R.string.k03_hint) {
            val about = listOf("III", "VI", "bIII", "bVI")
            val patterns = listOf("I III IV I", "I bVI I V", "I VI IV I", "I bIII I IV")
            val shared = listOf("I III", "I VI", "I bIII", "I bVI")
            explain(R.string.k03_intro_title, R.string.k03_intro_body, show(C, "I bVI I III", showNumerals = true))
            chordOf(EASY, about)
            commonNote(EASY, shared)
            numeral(BORROWING, patterns, about)
            commonNote(BORROWING, shared)
            play(BORROWING, about)
            chords(BORROWING, patterns)
            ear(EASY, listOf("I bVI I V", "I vi I V"))
            ear(BORROWING, listOf("I III IV I", "I iii IV I", "I bIII I IV"))
            piano(C, "I bVI I III")
        },
        LessonId.K04 to Script(Concept.PEDAL_AND_QUARTAL, R.string.k04_hint) {
            val pedals = listOf("I IV^1 V7^1 I", "I ii^1 V^1 I", "I IV^1 I V7^1")
            explain(R.string.k04_intro_title, R.string.k04_intro_body, show(C, "I IV^1 V7^1 I", showNumerals = true))
            bassLine(EASY, pedals)
            play(MEDIUM, listOf("ii^1", "V^1"))
            explain(R.string.k04_quartal_title, R.string.k04_quartal_body)
            quartal()
            quartal()
            explain(R.string.k04_rhythm_title, R.string.k04_rhythm_body, show(C, "I bVII bVI bVII I", showNumerals = true))
            harmonicRhythm(ALL)
            bassLine(ALL, pedals)
            val sounds = listOf("I IV^1 V7^1 I" to R.string.sound_pedal, "I IV V7 I" to R.string.sound_moving_bass)
            classify(EASY, R.string.ask_ear_pedal, sounds, listen = true)
            classify(ALL, R.string.ask_ear_pedal, sounds + ("I ii^1 V^1 I" to R.string.sound_pedal), listen = true)
            piano(C, "I IV^1 V7^1 I")
        },
        LessonId.K05 to Script(Concept.HARMONIZATION, R.string.k05_hint) {
            explain(R.string.k05_intro_title, R.string.k05_intro_body, show(C, "I IV V I", showNumerals = true))
            melody(EASY, HARMONIZATIONS)
            melody(MEDIUM, HARMONIZATIONS)
            explain(R.string.k05_change_title, R.string.k05_change_body, show(C, "I iv V I", focus = 1, showNumerals = true))
            reharmonize(EASY, borrowed = false)
            reharmonize(EASY, borrowed = true)
            melody(ALL, HARMONIZATIONS)
            reharmonize(BORROWING, borrowed = false)
            reharmonize(BORROWING, borrowed = true)
            ear(EASY, listOf("I IV V I", "I iv V I"))
            explain(R.string.k05_compose_title, R.string.k05_compose_body)
            piano(C, "I IV V I")
            piano(C, "I iv V I")
        },
        LessonId.K07 to Script(Concept.FREE_HARMONIZATION, R.string.k07_hint) {
            explain(R.string.k07_intro_title, R.string.k07_intro_body, show(C, "I vi IV I", showNumerals = true))
            harmonize(listOf(C))
            harmonize(EASY)
            harmonize(MEDIUM, long = true)
            explain(R.string.k07_borrowed_title, R.string.k07_borrowed_body, show(C, "I bVII IV I", focus = 1, showNumerals = true))
            harmonize(EASY, borrowed = true)
            harmonize(BORROWING, borrowed = true)
            harmonize(BORROWING, long = true, borrowed = true)
        },

        // L · Known songs
        LessonId.L01 to Script(Concept.MAJOR_SONGS, R.string.l01_hint) {
            explain(R.string.l01_intro_title, R.string.l01_intro_body, show(C, "I V vi IV", showNumerals = true))
            analyse(Songs.MAJOR, listOf("ii", "IV", "V", "V7"), functions = true)
        },
        LessonId.L02 to Script(Concept.MINOR_SONGS, R.string.l02_hint) {
            explain(R.string.l02_intro_title, R.string.l02_intro_body, show(A_MINOR, "i VII VI V", showNumerals = true))
            analyse(Songs.MINOR, listOf("III", "iv", "v", "VI", "VII", "V", "V7", "IV"))
        },
        LessonId.L03 to Script(Concept.APPLIED_SONGS, R.string.l03_hint) {
            explain(R.string.l03_intro_title, R.string.l03_intro_body, show(C, "I V7/vi vi IV", focus = 1, showNumerals = true))
            analyse(Songs.APPLIED, listOf("V7/vi", "V7/ii"))
        },
        LessonId.L04 to Script(Concept.BORROWED_SONGS, R.string.l04_hint) {
            explain(R.string.l04_intro_title, R.string.l04_intro_body, show(C, "I bVII IV iv", focus = 3, showNumerals = true))
            analyse(Songs.BORROWED, listOf("iv", "bVII"))
        },
    )

    /** Their altered dominants need no double sharps. */
    private val MEDIUM_FLAT get() = ALL.filter { "${it.tonic}" != "A" }
    private val LOOPS get() = listOf("I IV V I", "I V vi IV", "vi IV I V", "I vi IV V")
    private val TURNAROUNDS get() = listOf("I vi ii V", "I vi IV V", "iii vi ii V", "I iii IV V")
    private val SEQUENCES get() = listOf("vi ii V I", "iii vi ii V", "I IV vii° iii", "IV vii° iii vi")
    private val LONG get() = listOf("iii vi ii V I", "I vi ii V I", "IV vii° iii vi ii", "I IV vii° iii vi")
    private val ENDINGS get() = listOf(
        "I ii V I" to R.string.ending_authentic,
        "I IV ii V" to R.string.ending_half,
        "I IV V vi" to R.string.ending_deceptive,
        "I vi IV I" to R.string.ending_plagal,
        "I vi ii V" to R.string.ending_half,
        "I ii V vi" to R.string.ending_deceptive,
    )
    private val CHAIN get() = listOf("V7/vi" to "V7/ii", "V7/ii" to "V7/V", "V7/V" to "V7", "V7" to "I")
    private val ONE_COMMON get() = listOf("I IV", "I V", "ii V", "iii vi", "vi ii")
    private val ANY_COMMON get() = listOf("I vi", "I iii", "IV ii", "I IV", "I V", "IV V", "I ii", "vi IV")
    private val MOVING get() = ONE_COMMON + listOf("I vi", "I iii", "IV ii", "vi IV")
    private val BASS_LINES get() = listOf("I V6 vi V", "I I6 IV V", "I V64 I6 IV", "vi V6 I IV")
    private val HARMONIZATIONS get() = listOf("I IV V I", "I vi ii V", "vi IV I V", "I V vi IV", "I iii IV V", "ii V I vi")
}
