package com.amupoti.resol.ui.components

import com.amupoti.resol.music.Note

/**
 * Pure geometry of a treble staff. A step is the distance between a line and the space
 * next to it: 0 is the bottom line (E4) and 8 the top one (F5).
 */
object StaffLayout {
    /**
     * [column] is 1 when the note head has to move right, next to the one a second below.
     * [accidentalColumn] counts from the heads to the left; null without accidental.
     */
    data class Head(val note: Note, val step: Int, val column: Int, val accidentalColumn: Int?)

    val LINES = 0..8 step 2

    fun step(note: Note): Int = note.octave * 7 + note.name.letter.ordinal - BOTTOM_LINE

    /** From the lowest to the highest. */
    fun heads(notes: List<Note>): List<Head> {
        val sorted = notes.sortedBy(::step)
        val accidentals = accidentalColumns(sorted)
        val heads = mutableListOf<Head>()
        sorted.forEach { note ->
            val below = heads.lastOrNull()
            val step = step(note)
            val crowded = below != null && below.column == 0 && step - below.step <= 1
            heads += Head(note, step, if (crowded) 1 else 0, accidentals[note])
        }
        return heads
    }

    /** The short lines that a note outside the staff needs. */
    fun ledgerLines(step: Int): List<Int> = when {
        step < LINES.first -> (LINES.first - 2 downTo step step 2).toList()
        step > LINES.last -> (LINES.last + 2..step step 2).toList()
        else -> emptyList()
    }

    /** From the top down, each accidental goes in the nearest column where it touches no other. */
    private fun accidentalColumns(sorted: List<Note>): Map<Note, Int> {
        val lastInColumn = mutableListOf<Int>()
        return sorted.asReversed().filter { it.name.accidental != 0 }.associateWith { note ->
            val step = step(note)
            val free = lastInColumn.indexOfFirst { it - step >= ACCIDENTAL_HEIGHT }
            if (free >= 0) {
                lastInColumn[free] = step
                free
            } else {
                lastInColumn += step
                lastInColumn.lastIndex
            }
        }
    }

    private const val BOTTOM_LINE = 4 * 7 + 2
    private const val ACCIDENTAL_HEIGHT = 6
}
