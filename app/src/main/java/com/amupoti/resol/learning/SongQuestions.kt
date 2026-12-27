package com.amupoti.resol.learning

import androidx.annotation.StringRes
import com.amupoti.resol.R
import com.amupoti.resol.learning.LessonMaker.Companion.chord
import com.amupoti.resol.learning.LessonMaker.Companion.explainChord
import com.amupoti.resol.learning.LessonMaker.Companion.explainPattern
import com.amupoti.resol.learning.LessonMaker.Companion.foreign
import com.amupoti.resol.learning.LessonMaker.Companion.name
import com.amupoti.resol.learning.LessonMaker.Companion.roman
import com.amupoti.resol.learning.LessonMaker.Companion.split
import com.amupoti.resol.learning.LessonMaker.Companion.symbols
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.TonalContext

/**
 * A few chords of a known song, in the key of the linked recording. Only the title, the artist
 * and a short progression: never lyrics or whole transcriptions.
 */
data class Song(
    val title: String,
    val artist: String,
    val tonality: TonalContext,
    val pattern: String,
    @param:StringRes val part: Int,
    /** Identifier of the video on YouTube. */
    val video: String,
) {
    val url: String get() = "https://www.youtube.com/watch?v=$video"
}

/** Keys and chords were compared with published analyses; see docs/songs.md. */
object Songs {
    val MAJOR = listOf(
        Song("Let It Be", "The Beatles", major("C"), "I V vi IV", R.string.song_verse, "QDYfEBY9NM4"),
        Song("With or Without You", "U2", major("D"), "I V vi IV", R.string.song_whole, "ujNeHIo7oTE"),
        Song("Stand by Me", "Ben E. King", major("A"), "I vi IV V", R.string.song_whole, "eJ4i-QbXG54"),
        Song("Take Me Home, Country Roads", "John Denver", major("A"), "I vi V IV", R.string.song_verse, "1vrEljMfXYo"),
        Song("Bohemian Rhapsody", "Queen", major("Bb"), "I vi ii V7", R.string.song_verse, "fJ9rUzIMcZQ"),
        Song("Viva La Vida", "Coldplay", major("Ab"), "IV V I vi", R.string.song_whole, "dvgZkm1xWPE"),
    )
    val MINOR = listOf(
        Song("Zombie", "The Cranberries", minor("E"), "i VI III VII", R.string.song_whole, "6Ejga4kJUts"),
        Song("Sultans of Swing", "Dire Straits", minor("D"), "i VII VI V", R.string.song_verse, "h0ffIJ7ZO4U"),
        Song("Ain't No Sunshine", "Bill Withers", minor("A"), "i v VII i", R.string.song_verse, "YuKfiH0Scao"),
        Song("House of the Rising Sun", "The Animals", minor("A"), "i III IV VI", R.string.song_verse, "MJkr0DWbhTk"),
        Song("Hotel California", "Eagles", minor("B"), "i V7 VII IV VI III iv V7", R.string.song_verse, "BciS5krYL80"),
        Song("Wicked Game", "Chris Isaak", minor("B"), "i VII IV", R.string.song_whole, "jd-qI62gNJM"),
    )
    val APPLIED = listOf(
        Song("Yesterday", "The Beatles", major("F"), "I ii7/vi V7/vi vi", R.string.song_verse, "NrgmdOz227I"),
        Song("Hallelujah", "Leonard Cohen", major("C"), "IV V V7/vi vi", R.string.song_verse_end, "ttEMYvpoR-k"),
        Song("Georgia on My Mind", "Ray Charles", major("G"), "I V7/vi vi IV", R.string.song_verse, "ggGzE5KfCio"),
        Song("Can't Help Falling in Love", "Elvis Presley", major("D"), "iii V7/ii ii7 V7", R.string.song_bridge_end, "vGJTaP6anOU"),
        Song("Don't Look Back in Anger", "Oasis", major("C"), "I V vi V7/vi IV V I", R.string.song_verse, "r8OipmKFDeM"),
    )
    val BORROWED = listOf(
        Song("Creep", "Radiohead", major("G"), "I III IV iv", R.string.song_whole, "XFkzRNyygfk"),
        Song("Hey Jude", "The Beatles", major("F"), "I bVII IV I", R.string.song_ending, "A_MjCqQoLLA"),
        Song("In My Life", "The Beatles", major("A"), "I V vi V7/IV IV iv I", R.string.song_verse, "YBcdt6DsLQA"),
        Song("Wake Me Up When September Ends", "Green Day", major("G"), "IV iv I", R.string.song_verse_end, "NU9JoFKlaZ0"),
        Song("Sympathy for the Devil", "The Rolling Stones", major("E"), "I bVII IV I", R.string.song_verse, "GgnClrx8N2k"),
        Song("When I Was Your Man", "Bruno Mars", major("C"), "vi V7/V IV iv I", R.string.song_chorus_end, "ekzHIouo8Q4"),
    )
    val ALL = MAJOR + MINOR + APPLIED + BORROWED

    private fun major(tonic: String) = TonalContext(NoteName.parse(tonic))
    private fun minor(tonic: String) = TonalContext(NoteName.parse(tonic), minor = true)
}

/** The key, then one chord, then the whole progression of four of the [songs]. */
fun LessonMaker.analyse(songs: List<Song>, about: List<String>, functions: Boolean = false) {
    songs.shuffled(random).take(SONGS_PER_LESSON).forEach { song ->
        songKey(song)
        if (functions) songFunction(song, about) else songChord(song, about)
        songRomans(song)
    }
}

private const val SONGS_PER_LESSON = 4

private fun LessonMaker.songKey(song: Song) = ask {
    val key = song.tonality
    choice(
        "songkey:${song.title}",
        prompt = res(R.string.ask_song_key),
        right = name(key),
        wrong = otherKeys(song).shuffled(random).map(::name),
        explanation = explainPattern(key, song.pattern),
        progression = show(key, song.pattern).copy(hideKey = true),
    ).copy(song = song)
}

/**
 * Near keys, without those that could also be right: the relative one, which has the same
 * notes, and any other that contains every chord.
 */
internal fun otherKeys(song: Song): List<TonalContext> {
    val key = song.tonality
    val chords = RomanNumerals.chords(key, song.pattern)
    val near = listOf(4, 3, 1).map { TonalContext(key.scale[it], key.minor) } + key.parallel
    return near.filter { other -> chords.any { foreign(other, it).isNotEmpty() } }
}

private fun LessonMaker.songFunction(song: Song, about: List<String>) = ask {
    val key = song.tonality
    val numerals = split(song.pattern)
    val focus = numerals.indices.filter { numerals[it] in about }.random(random)
    val dominant = numerals[focus].startsWith("V")
    val chord = chord(key, numerals[focus])
    val right = res(if (dominant) R.string.function_dominant else R.string.function_predominant)
    choice(
        "songfunction:$focus:${song.title}",
        prompt = res(R.string.ask_function, name(key), raw(chord.symbol)),
        right = right,
        wrong = listOf(R.string.function_tonic, R.string.function_predominant, R.string.function_dominant).map { res(it) },
        explanation = res(R.string.explain_function, name(key), raw(chord.symbol), roman(numerals[focus]), right),
        progression = show(key, song.pattern, focus),
    ).copy(song = song)
}

private fun LessonMaker.songChord(song: Song, about: List<String>) = ask {
    val key = song.tonality
    val numerals = split(song.pattern)
    val focus = numerals.indices.filter { numerals[it] in about }.random(random)
    val chord = chord(key, numerals[focus])
    val others = (about.shuffled(random) + confused(key, numerals[focus]) + numerals)
        .filter { chord(key, it).root != chord.root || chord(key, it).quality != chord.quality }
    choice(
        "songchord:$focus:${song.title}",
        prompt = res(R.string.ask_secondary_role, name(key), raw(chord.symbol)),
        right = roman(numerals[focus]),
        wrong = others.map(::roman),
        explanation = explainChord(key, numerals[focus]),
        progression = show(key, song.pattern, focus),
    ).copy(song = song)
}

/** Two of the chords are changed, one, the other or both, so that no option stands out. */
private fun LessonMaker.songRomans(song: Song) = ask {
    val key = song.tonality
    val right = split(song.pattern)
    val (first, second) = right.indices.filter { right[it] in CONFUSED }.shuffled(random)
    fun change(vararg places: Int) =
        right.mapIndexed { index, it -> if (index in places) confused(key, it) else it }.joinToString(" ")
    choice(
        "songromans:${song.title}",
        prompt = res(R.string.ask_cadence_romans, name(key), raw(symbols(key, song.pattern))),
        right = roman(song.pattern),
        wrong = listOf(change(first), change(second), change(first, second)).map(::roman),
        explanation = explainPattern(key, song.pattern),
        progression = show(key, song.pattern),
    ).copy(song = song)
}

/** In a minor key III is already the lowered third. */
private fun confused(key: TonalContext, numeral: String): String =
    if (key.minor && numeral == "III") "VI" else CONFUSED.getValue(numeral)

/** Every degree of the songs, except the tonic, and one that is easily taken for it. */
private val CONFUSED = mapOf(
    "ii" to "iii", "iii" to "ii", "IV" to "V", "V" to "IV", "vi" to "iii", "V7" to "V7/V", "ii7" to "vi7",
    "iv" to "ii", "bVII" to "bVI", "III" to "bIII", "v" to "iv", "VI" to "VII", "VII" to "VI",
    "V7/vi" to "V7/V", "V7/ii" to "V7/V", "V7/IV" to "V7/ii", "V7/V" to "V7/ii", "ii7/vi" to "ii7",
)
