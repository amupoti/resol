package com.marcel.harmoningo.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.stringResource
import com.marcel.harmoningo.model.NoteNaming

/** The naming chosen in Settings. */
val LocalNoteNaming = staticCompositionLocalOf { NoteNaming.LETTERS }

/** Notes and chord symbols, written as the person prefers. */
@Composable
fun musicText(music: String): String = LocalNoteNaming.current.write(music)

/** Prose whose notes are marked with braces in the resource. */
@Composable
fun musicResource(@StringRes id: Int): String = LocalNoteNaming.current.fill(stringResource(id))
