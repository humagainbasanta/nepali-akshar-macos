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
import kotlin.test.assertTrue

/**
 * Expected tables are generated from `specs/layouts/bakaman_mpp_traditional.json`
 * (`physical_hardware_mapping` and `validation_test_words`).
 */
class BakamanKeyMapperTest {

    private val EXPECTED_NORMAL: List<Pair<Char, String>> = listOf(
        '`' to "\u091E",
        '1' to "\u0967",
        '2' to "\u0968",
        '3' to "\u0969",
        '4' to "\u096A",
        '5' to "\u096B",
        '6' to "\u096C",
        '7' to "\u096D",
        '8' to "\u096E",
        '9' to "\u096F",
        '0' to "\u0966",
        '-' to "\u0914",
        '=' to "\u200D",
        'q' to "\u0924\u094D\u0930",
        'w' to "\u0927",
        'e' to "\u092D",
        'r' to "\u091A",
        't' to "\u0924",
        'y' to "\u0925",
        'u' to "\u0917",
        'i' to "\u0937",
        'o' to "\u092F",
        'p' to "\u0909",
        '[' to "\u0930\u094D",
        ']' to "\u0947",
        '\\' to "\u094D",
        'a' to "\u092C",
        's' to "\u0915",
        'd' to "\u092E",
        'f' to "\u093E",
        'g' to "\u0928",
        'h' to "\u091C",
        'j' to "\u0935",
        'k' to "\u092A",
        'l' to "\u093F",
        ';' to "\u0938",
        '\'' to "\u0941",
        'z' to "\u0936",
        'x' to "\u0939",
        'c' to "\u0905",
        'v' to "\u0916",
        'b' to "\u0926",
        'n' to "\u0932",
        'm' to "\u0903",
        ',' to "\u093D",
        '.' to "\u0964",
        '/' to "\u0930",
    )

    private val EXPECTED_SHIFT: List<Pair<Char, String>> = listOf(
        '~' to "\u0965",
        '!' to "\u091C\u094D\u091E",
        '@' to "\u0908",
        '#' to "\u0918",
        '$' to "\u0926\u094D\u0927",
        '%' to "\u091B",
        '^' to "\u091F",
        '&' to "\u0920",
        '*' to "\u0921",
        '(' to "\u0922",
        ')' to "\u0923",
        '_' to "\u0913",
        '+' to "\u200C",
        'Q' to "\u0924\u094D\u0924",
        'W' to "\u0921\u094D\u0922",
        'E' to "\u0910",
        'R' to "\u0926\u094D\u0935",
        'T' to "\u091F\u094D\u091F",
        'Y' to "\u0920\u094D\u0920",
        'U' to "\u090A",
        'I' to "\u0915\u094D\u0937",
        'O' to "\u0907",
        'P' to "\u090F",
        '{' to "\u0943",
        '}' to "\u0948",
        '|' to "\u0902",
        'A' to "\u0906",
        'S' to "\u0919\u094D\u0915",
        'D' to "\u0919\u094D\u0917",
        'F' to "\u0901",
        'G' to "\u0926\u094D\u0926",
        'H' to "\u091D",
        'J' to "\u094B",
        'K' to "\u092B",
        'L' to "\u0940",
        ':' to "\u091F\u094D\u0920",
        '"' to "\u0942",
        'Z' to "\u0915\u094D\u0915",
        'X' to "\u0939\u094D\u092E",
        'C' to "\u090B",
        'V' to "\u0950",
        'B' to "\u094C",
        'N' to "\u0926\u094D\u092F",
        'M' to "\u0921\u094D\u0921",
        '<' to "\u0919",
        '>' to "\u0936\u094D\u0930",
        '?' to "\u0930\u0941",
    )

    private val EXPECTED_PREETI_SHIFT: List<Pair<Char, String>> = listOf(
        'W' to "\u0927\u094D",
        'R' to "\u091A\u094D",
        'T' to "\u0924\u094D",
        'Y' to "\u0925\u094D",
        'S' to "\u0915\u094D",
        'D' to "\u092E\u094D",
        'G' to "\u0928\u094D",
        ':' to "\u0938\u094D",
        'Z' to "\u0936\u094D",
        'X' to "\u0939\u094D",
        'N' to "\u0932\u094D",
    )

    private val VALIDATION_WORDS: List<Pair<String, String>> = listOf(
        ";|;\\s{tl" to "संस्कृति",
        "b{i\\^lsJ)" to "दृष्टिकोण",
        ">\$f`\\hnL" to "श्रद्धाञ्जली",
        "/fi\\^\\/" to "राष्ट्र",
        "/fi\\^\\/lotf" to "राष्ट्रियता",
        "k\\/!f" to "प्रज्ञा",
        ";\\jtg\\qtf" to "स्वतन्त्रता",
        "s[tj\\o" to "कर्तव्य",
        ";fxlt\\o" to "साहित्य",
        "jlNf[yL" to "विद्यार्थी",
        ";\\jf;\\y\\o" to "स्वास्थ्य",
        "pt\\s{i\\^" to "उत्कृष्ट",
        "z{<\\vnf" to "शृङ्खला",
        ";<\\u\\/x" to "सङ्ग्रह",
        ";<\\#[i" to "सङ्घर्ष",
        "cg\\t[/fi\\^\\/lo" to "अन्तर्राष्ट्रिय",
        "k\\/tlglwlt\\j" to "प्रतिनिधित्व",
        "hld\\d]jf/L" to "जिम्मेवारी",
        "tkf@|" to "तपाईं",
    )

    @Test
    fun tablesHaveExpectedSizes() {
        assertEquals(47, EXPECTED_NORMAL.size)
        assertEquals(47, EXPECTED_SHIFT.size)
        assertEquals(11, EXPECTED_PREETI_SHIFT.size)
        assertEquals(19, VALIDATION_WORDS.size)
        assertEquals(47, BakamanKeyMapper.normalKeys.size)
        assertEquals(47, BakamanKeyMapper.shiftKeys.size)
        assertEquals(EXPECTED_PREETI_SHIFT.map { it.first }.toSet(), BakamanKeyMapper.preetiOverrideKeys)
    }

    @Test
    fun allNormalKeysMatchSpecVerbatim() {
        for ((key, expected) in EXPECTED_NORMAL) {
            assertEquals(expected, BakamanKeyMapper.mapAsciiKey(key), "normal key '$key'")
            assertEquals(expected, BakamanKeyMapper.mapAsciiKey(key, BakamanKeyMapper.Variant.PREETI_HALF_CONSONANT), "normal key '$key' (Preeti)")
        }
    }

    @Test
    fun allMppShiftKeysMatchSpecVerbatim() {
        for ((key, expected) in EXPECTED_SHIFT) {
            assertEquals(expected, BakamanKeyMapper.mapAsciiKey(key, BakamanKeyMapper.Variant.MPP_TRADITIONAL), "shift key '$key'")
        }
    }

    @Test
    fun allPreetiShiftOverridesMatchSpecVerbatim() {
        val overrides = EXPECTED_PREETI_SHIFT.toMap()
        for ((key, expected) in EXPECTED_PREETI_SHIFT) {
            val actual = BakamanKeyMapper.mapAsciiKey(key, BakamanKeyMapper.Variant.PREETI_HALF_CONSONANT)
            assertEquals(expected, actual, "Preeti shift key '$key'")
            assertEquals(2, actual!!.length)
            assertEquals(DevanagariScript.VIRAMA, actual[1])
        }
        for ((key, expected) in EXPECTED_SHIFT) {
            if (key in overrides) continue
            assertEquals(expected, BakamanKeyMapper.mapAsciiKey(key, BakamanKeyMapper.Variant.PREETI_HALF_CONSONANT), "non-overridden shift key '$key'")
        }
    }

    @Test
    fun keysOutsideTheLayoutAreUnmapped() {
        assertNull(BakamanKeyMapper.mapAsciiKey(' '))
        assertNull(BakamanKeyMapper.mapAsciiKey('\n'))
        assertNull(BakamanKeyMapper.mapAsciiKey('\u0915'))
    }

    @Test
    fun validationWordsAreReproducedFromPhysicalKeySequences() {
        for ((keys, word) in VALIDATION_WORDS) {
            assertEquals(word, BakamanKeyMapper.typeSequence(keys), "typing $keys")
            assertEquals(word, DevanagariUnicodeComposer.normalizeDevanagari(word), "$word is canonical")
        }
    }

    @Test
    fun specialSequencesAndJoiners() {
        // ZWJ (=) and ZWNJ (+) after a virama.
        assertEquals("\u0915\u094D\u200D\u0937", BakamanKeyMapper.typeSequence("s\\=i"))
        assertEquals("\u0915\u094D\u200C\u0937", BakamanKeyMapper.typeSequence("s\\+i"))
        // Eyelash-ra: गर्‍यो = ग + र् + ZWJ + य + ो
        assertEquals("\u0917\u0930\u094D\u200D\u092F\u094B", BakamanKeyMapper.typeSequence("u[=oJ"))
        // Reph via '[' and rakar via '\\' + '/'.
        assertEquals("कर्म", BakamanKeyMapper.typeSequence("s[d"))
        assertEquals("प्र", BakamanKeyMapper.typeSequence("k\\/"))
        // Double virama is swallowed.
        assertEquals("क्ष", BakamanKeyMapper.typeSequence("s\\\\i"))
        // Unmapped keys pass through.
        assertEquals("नेपाल नेपाली", BakamanKeyMapper.typeSequence("g]kfn g]kfnL"))
        assertEquals("१२३", BakamanKeyMapper.typeSequence("123"))
    }

    @Test
    fun preetiHalfConsonantVariantTypesClusters() {
        val preeti = BakamanKeyMapper.Variant.PREETI_HALF_CONSONANT
        assertEquals("स्थ", BakamanKeyMapper.typeSequence(":y", preeti))
        assertEquals("क्त", BakamanKeyMapper.typeSequence("St", preeti))
        assertEquals("न्त्र", BakamanKeyMapper.typeSequence("Gq", preeti))
        assertEquals("ट्ठ", BakamanKeyMapper.typeSequence(":"))
        assertTrue(BakamanKeyMapper.typeSequence("Gq", preeti).all { DevanagariScript.isDevanagari(it) })
    }
}
