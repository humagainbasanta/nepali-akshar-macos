/*
 * Copyright (C) 2026 The Akshar Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.akshar.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DevanagariDeletionEngineTest {

    private val zwj = "\u200D"
    private val zwnj = "\u200C"
    private val engine = DevanagariDeletionEngine

    private fun backspace(text: String): String {
        val n = engine.charsToDeleteBeforeCursor(text) ?: error("expected Devanagari deletion for '$text'")
        return text.dropLast(n)
    }

    private fun deletionSteps(word: String): List<String> {
        val steps = ArrayList<String>()
        var t = word
        while (t.isNotEmpty()) {
            t = backspace(t)
            steps.add(t)
        }
        return steps
    }

    @Test
    fun emptyTextDeletesNothing() {
        assertEquals(0, engine.charsToDeleteBeforeCursor(""))
    }

    @Test
    fun peelsOneLogicalStepAtATime() {
        assertEquals(listOf("नमस्त", "नमस्", "नमस", "नम", "न", ""), deletionSteps("नमस्ते"))
        assertEquals(listOf("क्ष", "क्", "क", ""), deletionSteps("क्षि"))
        assertEquals(listOf("स्वतन्त्रत", "स्वतन्त्र", "स्वतन्त्", "स्वतन्त", "स्वतन्", "स्वतन", "स्वत", "स्व", "स्", "स", ""), deletionSteps("स्वतन्त्रता"))
    }

    @Test
    fun matrasModifiersNuktaAndViramaAreSingleSteps() {
        for (matra in listOf("ा", "ि", "ी", "ु", "ू", "ृ", "े", "ै", "ो", "ौ", "ँ", "ं", "ः", "़", "्")) {
            assertEquals(1, engine.charsToDeleteBeforeCursor("क$matra"), "क + $matra")
        }
        assertEquals("आउ", backspace("आउँ"))
        assertEquals("ड़", backspace("ड़ि"))
        assertEquals("ड", backspace("ड़"))
    }

    @Test
    fun viramaJoinerPairsAreDeletedTogether() {
        assertEquals(2, engine.charsToDeleteBeforeCursor("क्$zwj"))
        assertEquals(2, engine.charsToDeleteBeforeCursor("क्$zwnj"))
        assertEquals(listOf("गर्${zwj}य", "गर्$zwj", "गर", "ग", ""), deletionSteps("गर्${zwj}यो"))
        assertEquals("श्रीमान्$zwnj", backspace("श्रीमान्${zwnj}क"))
        assertEquals("श्रीमान", backspace("श्रीमान्$zwnj"))
    }

    @Test
    fun pendingPreetiMarkerIsRemovedWithItsIkar() {
        assertEquals(2, engine.charsToDeleteBeforeCursor("व्य${zwnj}ि"))
        assertEquals(1, engine.charsToDeleteBeforeCursor("कि"))
    }

    @Test
    fun nonDevanagariFallsBackToPlatformDeletion() {
        assertNull(engine.charsToDeleteBeforeCursor("hello"))
        assertNull(engine.charsToDeleteBeforeCursor("नमस्ते "))
        assertNull(engine.charsToDeleteBeforeCursor("नमस्ते!"))
        // Emoji ZWJ family, skin tone modifier, regional-indicator flag.
        assertNull(engine.charsToDeleteBeforeCursor("नमस्ते 👨\u200D👩\u200D👧\u200D👦"))
        assertNull(engine.charsToDeleteBeforeCursor("👍🏽"))
        assertNull(engine.charsToDeleteBeforeCursor("🇳🇵"))
        // A joiner that does not follow a virama is not ours.
        assertNull(engine.charsToDeleteBeforeCursor("a$zwj"))
        assertNull(engine.charsToDeleteBeforeCursor("👨$zwj"))
    }

    @Test
    fun aksharaBoundariesGroupConjunctsMatrasAndModifiers() {
        val word = "राष्ट्रियता"
        // रा | ष्ट्रि | य | ता
        assertEquals(0, engine.previousAksharaBoundary(word, 2))
        assertEquals(2, engine.previousAksharaBoundary(word, 8))
        assertEquals(8, engine.previousAksharaBoundary(word, 9))
        assertEquals(9, engine.previousAksharaBoundary(word, word.length))
        assertEquals(2, engine.nextAksharaBoundary(word, 0))
        assertEquals(8, engine.nextAksharaBoundary(word, 2))
        assertEquals(8, engine.nextAksharaBoundary(word, 4))
        assertEquals(2, engine.previousAksharaBoundary(word, 5))
        assertEquals(word.length, engine.nextAksharaBoundary(word, 9))
        assertEquals(word.length, engine.nextAksharaBoundary(word, word.length))
        assertEquals(0, engine.previousAksharaBoundary(word, 0))

        val namaste = "नमस्ते"
        assertEquals(2, engine.previousAksharaBoundary(namaste, namaste.length))
        assertEquals(1, engine.nextAksharaBoundary(namaste, 0))
        assertEquals(6, engine.nextAksharaBoundary(namaste, 2))
    }

    @Test
    fun aksharaBoundariesWithJoinersModifiersAndMixedText() {
        val eyelash = "गर्${zwj}यो"
        assertEquals(1, engine.previousAksharaBoundary(eyelash, eyelash.length))
        val halanta = "क्${zwnj}ष"
        assertEquals(0, engine.previousAksharaBoundary(halanta, halanta.length))
        assertEquals("आउँछु".length, engine.nextAksharaBoundary("आउँछु", 3))
        assertEquals(1, engine.previousAksharaBoundary("आउँछु", 3))
        assertEquals(3, engine.nextAksharaBoundary("आउँछु", 1))

        val mixed = "hi नमस्ते"
        assertEquals(5, engine.previousAksharaBoundary(mixed, mixed.length))
        assertEquals(2, engine.previousAksharaBoundary(mixed, 3))
        assertEquals(1, engine.previousAksharaBoundary(mixed, 2))
        assertEquals(3, engine.nextAksharaBoundary(mixed, 2))
        assertEquals(4, engine.nextAksharaBoundary(mixed, 3))

        val emoji = "a😀"
        assertEquals(1, engine.previousAksharaBoundary(emoji, 3))
        assertEquals(3, engine.nextAksharaBoundary(emoji, 1))
        // Out-of-range cursors are clamped.
        assertEquals(0, engine.previousAksharaBoundary("क", -5))
        assertEquals(1, engine.nextAksharaBoundary("क", 99))
    }
}
