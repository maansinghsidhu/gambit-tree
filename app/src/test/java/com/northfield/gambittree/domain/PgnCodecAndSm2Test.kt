package com.northfield.gambittree.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PgnCodecAndSm2Test {
    @Test
    fun parsesNestedVariationsNagsCommentsAndArrows() {
        val sample = """
            [Event "Test Tree"]
            [ECO "C50"]
            [Perspective "WHITE"]

            1. e4 e5 2. Nf3 Nc6 3. Bc4! { [%cal Gc4f7] Italian pressure }
            3... Bc5 (3... Nf6 { Two Knights } 4. Ng5 d5 (4... Bc5 5. Nxf7!)) 4. c3 *
        """.trimIndent()

        val books = PgnCodec.parsePgn(sample)
        assertEquals(1, books.size)
        val book = books.first()
        assertEquals("C50", book.ecoCode)
        assertEquals(PieceColor.WHITE, book.perspective)
        assertTrue(book.nodes.any { it.san == "Bc4" && it.nag == "$1" && it.arrows.isNotEmpty() })
        assertTrue(book.nodes.any { it.san == "Nf6" && !it.isMainline && it.comment.contains("Two Knights") })
        assertTrue(book.nodes.any { it.san == "Nxf7" && !it.isMainline })

        val exported = PgnCodec.exportPgn(book.title, book.perspective, book.ecoCode, book.rootFen, book.nodes)
        val reparsed = PgnCodec.parsePgn(exported)
        assertEquals(book.nodes.size, reparsed.first().nodes.size)
    }

    @Test
    fun sm2SchedulerAdvancesAndResetsProperly() {
        val day = 86_400_000L
        var state = Sm2State()
        state = Sm2Scheduler.gradeReview(state, quality = 4, nowMs = 10 * day)
        assertEquals(1, state.repetitions)
        assertEquals(1, state.intervalDays)
        assertFalse(Sm2Scheduler.isDue(state, 10 * day + 1000L))

        state = Sm2Scheduler.gradeReview(state, quality = 5, nowMs = 11 * day)
        assertEquals(2, state.repetitions)
        assertEquals(6, state.intervalDays)

        state = Sm2Scheduler.gradeReview(state, quality = 1, nowMs = 17 * day)
        assertEquals(0, state.repetitions)
        assertEquals(1, state.intervalDays)
        assertEquals(3, state.attemptCount)
        assertEquals(2, state.correctCount)
    }

    @Test
    fun csvSanitizerNeutralizesFormulaInjection() {
        assertEquals("\"'=CMD|'/C calc'!A0\"", ExportSanitizer.sanitizeCsvCell("=CMD|'/C calc'!A0"))
        assertEquals("\"'+1+1\"", ExportSanitizer.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", ExportSanitizer.sanitizeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1)\"", ExportSanitizer.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"Normal \"\"quoted\"\" note\"", ExportSanitizer.sanitizeCsvCell("Normal \"quoted\" note"))
    }
}
