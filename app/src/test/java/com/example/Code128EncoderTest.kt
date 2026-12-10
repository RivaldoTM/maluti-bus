package com.example

import com.example.ui.components.Code128Encoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Code128EncoderTest {

    @Test
    fun patternTableIntegrityIsValidIso15417() {
        assertEquals(107, Code128Encoder.PATTERNS.size)
        assertEquals(107, Code128Encoder.PATTERNS.toSet().size)

        for (i in 0..105) {
            val pat = Code128Encoder.PATTERNS[i]
            assertEquals("Symbol $i must have 6 runs", 6, pat.length)
            assertEquals("Symbol $i module sum must be 11", 11, pat.sumOf { it - '0' })
        }
        val stop = Code128Encoder.PATTERNS[106]
        assertEquals(7, stop.length)
        assertEquals(13, stop.sumOf { it - '0' })
        assertEquals("2331112", stop)
    }

    @Test
    fun encodeCode128BRoundTripsCardNumberWithValidChecksum() {
        val cardNumber = "MLT 4829 7104 7A9F"
        val modules = Code128Encoder.encodeCode128B(cardNumber)

        val expectedModuleCount = (cardNumber.length + 3) * 11 + 2
        assertEquals(expectedModuleCount, modules.size)

        // Parse back runs into symbol indices
        val runs = mutableListOf<Int>()
        var idx = 0
        while (idx < modules.size) {
            val valAtIdx = modules[idx]
            var count = 0
            while (idx < modules.size && modules[idx] == valAtIdx) {
                count++
                idx++
            }
            runs.add(count)
        }

        // Start + N data + checksum = (N + 2) * 6 runs, Stop = 7 runs
        assertEquals((cardNumber.length + 2) * 6 + 7, runs.size)
        assertTrue(modules.first())
        assertTrue(modules.last())

        val symbols = mutableListOf<Int>()
        for (s in 0 until (cardNumber.length + 2)) {
            val chunk = runs.subList(s * 6, (s + 1) * 6).joinToString("")
            val symIndex = Code128Encoder.PATTERNS.indexOf(chunk)
            assertTrue("Unknown chunk $chunk at index $s", symIndex in 0..105)
            symbols.add(symIndex)
        }
        val stopChunk = runs.takeLast(7).joinToString("")
        assertEquals(106, Code128Encoder.PATTERNS.indexOf(stopChunk))

        // Verify Start B
        assertEquals(104, symbols.first())

        // Verify Mod-103 Checksum
        val dataSymbols = symbols.subList(1, symbols.size - 1)
        val expectedChecksum = (104 + dataSymbols.mapIndexed { i, v -> (i + 1) * v }.sum()) % 103
        assertEquals(expectedChecksum, symbols.last())

        // Decode data back to exact input string
        val decoded = dataSymbols.map { (it + 32).toChar() }.joinToString("")
        assertEquals(cardNumber, decoded)
    }
}
