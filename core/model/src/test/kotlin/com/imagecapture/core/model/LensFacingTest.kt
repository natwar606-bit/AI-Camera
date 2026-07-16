package com.imagecapture.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LensFacingTest {

    @Test
    fun `toggled returns front when back`() {
        assertEquals(LensFacing.FRONT, LensFacing.BACK.toggled())
    }

    @Test
    fun `toggled returns back when front`() {
        assertEquals(LensFacing.BACK, LensFacing.FRONT.toggled())
    }

    @Test
    fun `toggling twice returns original`() {
        assertEquals(LensFacing.BACK, LensFacing.BACK.toggled().toggled())
    }
}
