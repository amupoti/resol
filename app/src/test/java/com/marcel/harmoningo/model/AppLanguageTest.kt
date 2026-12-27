package com.marcel.harmoningo.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun startsInCatalanWithoutAStoredChoice() {
        assertEquals(AppLanguage.CATALAN, AppLanguage.fromStoredValue(null))
        assertEquals(AppLanguage.CATALAN, AppLanguage.fromStoredValue("fr"))
    }

    @Test
    fun restoresEveryStoredChoice() {
        AppLanguage.entries.forEach { assertEquals(it, AppLanguage.fromStoredValue(it.tag)) }
    }
}
