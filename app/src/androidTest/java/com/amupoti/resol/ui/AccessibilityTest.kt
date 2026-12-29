package com.amupoti.resol.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DarkMode
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.amupoti.resol.SettingsScreen
import com.amupoti.resol.learning.Activity
import com.amupoti.resol.learning.ChoiceExercise
import com.amupoti.resol.learning.Concept
import com.amupoti.resol.learning.Explanation
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.learning.KeysExercise
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonSession
import com.amupoti.resol.learning.Modality
import com.amupoti.resol.learning.Outcome
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import com.amupoti.resol.model.ThemePreference
import com.amupoti.resol.music.ChordBuilder
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** The main screens on a small phone, with double-size text and in every language. */
class AccessibilityTest {
    @get:Rule
    val rule = createComposeRule()

    private fun at(id: LessonId, wanted: (Activity) -> Boolean): LessonViewModel {
        val fresh = LessonSession.start(id, 3)
        val session = fresh.copy(index = fresh.lesson.activities.indexOfFirst(wanted))
        val repository = temporaryRepository(LearningProgress(session = session.save()))
        return LessonViewModel(SilentPlayer(), repository).apply { open(id) }
    }

    private fun check(
        language: String,
        dark: Boolean,
        fontScale: Float,
        naming: NoteNaming = NoteNaming.LETTERS,
    ) {
        val home = temporaryRepository(
            LearningProgress().recordAnswer(
                Concept.TRIADS, Modality.THEORY, Outcome.WRONG, LocalDate.now().minusDays(1),
            ),
        )
        val keys = at(LessonId.A01) { it is KeysExercise }.apply {
            toggleKey(60)
            toggleKey(61)
            check()
        }
        val buttons = at(LessonId.A09) { it is KeysExercise }.apply {
            switchKeyboard()
            toggleKey(61)
        }
        val wrong = at(LessonId.B03) { it is ChoiceExercise }.apply {
            selectOption(((state.value!!.session.current as ChoiceExercise).correct + 1) % 3)
            check()
        }
        val lessons = listOf(
            at(LessonId.B02) { it is Explanation }, wrong, keys, buttons,
            at(LessonId.A02) { it is ChoiceExercise && it.sound != null },
            at(LessonId.C02) { it is Explanation },
            at(LessonId.C02) { it is ChoiceExercise },
            at(LessonId.J06) { it is Explanation },
            at(LessonId.K07) { it is HarmonizeExercise }.apply { listOf(0, 3, 1, 1).forEach(::placeChord); check() },
            at(LessonId.K02) { it is ChoiceExercise && it.progression != null },
            at(LessonId.L02) { it is ChoiceExercise },
            at(LessonId.A03) { it is Explanation && it.chords.isNotEmpty() },
        )
        var scene by mutableIntStateOf(0)
        rule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 720.dp)) then
                    DeviceConfigurationOverride.FontScale(fontScale) then
                    DeviceConfigurationOverride.DarkMode(dark) then
                    DeviceConfigurationOverride.Locales(LocaleList(language)),
            ) {
                CompositionLocalProvider(LocalNoteNaming provides naming) {
                AppTheme(ThemePreference.SYSTEM) {
                    Surface(
                        Modifier.fillMaxSize().testTag("screen"),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        key(scene) {
                            if (scene == 0) {
                                LearningHomeScreen(home, PracticeMode.SOUND, {}, { _, _ -> }, {})
                            } else if (scene > lessons.size) {
                                SettingsScreen(
                                    ThemePreference.SYSTEM, {}, AppLanguage.CATALAN, {}, naming, {}, ChordDisplay.BOTH, {}, home, {},
                                )
                            } else {
                                val viewModel = lessons[scene - 1]
                                val ui by viewModel.state.collectAsStateWithLifecycle()
                                ui?.let { LessonScreen(it, viewModel) {} }
                            }
                        }
                    }
                }
                }
            }
        }
        val images = mutableListOf<Bitmap>()
        val small = mutableListOf<String>()
        for (index in 0..lessons.size + 1) {
            scene = index
            rule.waitForIdle()
            images += rule.onNodeWithTag("screen").captureToImage().asAndroidBitmap()
                .copy(Bitmap.Config.ARGB_8888, false)
            val density = rule.density.density
            rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach {
                // Compose enlarges the area that reacts to touch beyond what is drawn.
                val width = maxOf(it.size.width.toFloat(), it.touchBoundsInRoot.width) / density
                val height = maxOf(it.size.height.toFloat(), it.touchBoundsInRoot.height) / density
                val name = it.config.toString()
                // Black piano keys are narrow by nature; the buttons are the alternative.
                if ("key_" !in name && minOf(width, height) < 47.5f) small += "$index: $width x $height $name"
            }
            if (index in 1..lessons.size) rule.onNodeWithTag("primary").assertIsDisplayed().assertWidthIsAtLeast(180.dp)
        }
        save("$language-${if (dark) "dark" else "light"}-$fontScale", images)
        assertEquals("touch areas under 48 dp", emptyList<String>(), small)
    }

    /** Collected by the build next to the test results, to look at them. */
    private fun save(name: String, images: List<Bitmap>) {
        val folder = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        val sheet = Bitmap.createBitmap(
            images.sumOf { it.width + 20 }, images.maxOf { it.height }, Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(sheet)
        var x = 0f
        images.forEach {
            canvas.drawBitmap(it, x, 0f, null)
            x += it.width + 20
        }
        File(folder).mkdirs()
        File(folder, "$name.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 90, it) }
    }

    @Test
    fun catalanWithVeryLargeText() = check("ca", dark = false, fontScale = 2f)

    @Test
    fun spanishInDarkModeWithLargeText() = check("es", dark = true, fontScale = 1.5f)

    @Test
    fun englishInDarkMode() = check("en", dark = true, fontScale = 1f, NoteNaming.SOLFEGE)

    @Test
    fun tryingAgainKeepsTheRightKeys() {
        val viewModel = at(LessonId.A01) { it is KeysExercise }
        val exercise = viewModel.state.value!!.session.current as KeysExercise
        val tones = ChordBuilder.build(exercise.chord).map { 60 + it.note.pitchClass }
        val extra = (60..71).first { it !in tones }
        rule.setContent {
            val ui by viewModel.state.collectAsStateWithLifecycle()
            ui?.let { LessonScreen(it, viewModel) {} }
        }
        rule.runOnIdle {
            viewModel.toggleKey(tones[0])
            viewModel.toggleKey(extra)
        }
        rule.onNodeWithTag("primary").performClick()
        rule.runOnIdle { assertEquals(setOf(extra), viewModel.state.value!!.feedback!!.extraKeys) }
        rule.onNodeWithTag("primary").assertIsEnabled().performClick()
        rule.runOnIdle {
            assertEquals(setOf(tones[0]), viewModel.state.value!!.selectedKeys)
            assertEquals(null, viewModel.state.value!!.feedback)
        }
    }

    @Test
    fun aChordCanBeAnsweredWithButtonsOnly() {
        val viewModel = at(LessonId.A01) { it is KeysExercise }
        val exercise = viewModel.state.value!!.session.current as KeysExercise
        rule.setContent {
            val ui by viewModel.state.collectAsStateWithLifecycle()
            ui?.let { LessonScreen(it, viewModel) {} }
        }
        rule.onNodeWithTag("switch_keyboard").performScrollTo().performClick()
        rule.onNodeWithTag("piano").assertDoesNotExist()
        val pitches = ChordBuilder.build(exercise.chord)
            .map { 60 + it.note.pitchClass }
        for (midi in pitches) {
            rule.onNodeWithTag("note_$midi").performScrollTo().performClick().assertIsSelected()
        }
        rule.onNodeWithTag("primary").assertIsEnabled().performClick()
        rule.runOnIdle { check(viewModel.state.value!!.feedback!!.correct) }
    }
}
