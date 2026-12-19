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

/**
 * Hardware/ASCII key mapping for the traditional Nepali (Bakaman / MPP-LTK Unicode) layout.
 *
 * The tables are generated verbatim from `specs/layouts/bakaman_mpp_traditional.json`
 * (`physical_hardware_mapping`): 47 unshifted keys, 47 shifted keys and the 11 Preeti-style
 * half-consonant overrides (`preeti_variant_shift`) that replace MPP shift conjuncts.
 */
object BakamanKeyMapper {

    enum class Variant {
        /** MPP/LTK traditional Unicode layout with conjunct shift keys (e.g. Shift+S = ङ्क). */
        MPP_TRADITIONAL,

        /** Same layout, but 11 shift keys produce Preeti-style half consonants (e.g. Shift+S = क्). */
        PREETI_HALF_CONSONANT,
    }

    /** Number of physical keys covered by the layout. */
    const val KEY_COUNT: Int = 47

    private val NORMAL: Map<Char, String> = mapOf(
        '`' to "\u091E", // ञ
        '1' to "\u0967", // १
        '2' to "\u0968", // २
        '3' to "\u0969", // ३
        '4' to "\u096A", // ४
        '5' to "\u096B", // ५
        '6' to "\u096C", // ६
        '7' to "\u096D", // ७
        '8' to "\u096E", // ८
        '9' to "\u096F", // ९
        '0' to "\u0966", // ०
        '-' to "\u0914", // औ
        '=' to "\u200D", // ZWJ
        'q' to "\u0924\u094D\u0930", // त्र
        'w' to "\u0927", // ध
        'e' to "\u092D", // भ
        'r' to "\u091A", // च
        't' to "\u0924", // त
        'y' to "\u0925", // थ
        'u' to "\u0917", // ग
        'i' to "\u0937", // ष
        'o' to "\u092F", // य
        'p' to "\u0909", // उ
        '[' to "\u0930\u094D", // र्
        ']' to "\u0947", // े
        '\\' to "\u094D", // ्
        'a' to "\u092C", // ब
        's' to "\u0915", // क
        'd' to "\u092E", // म
        'f' to "\u093E", // ा
        'g' to "\u0928", // न
        'h' to "\u091C", // ज
        'j' to "\u0935", // व
        'k' to "\u092A", // प
        'l' to "\u093F", // ि
        ';' to "\u0938", // स
        '\'' to "\u0941", // ु
        'z' to "\u0936", // श
        'x' to "\u0939", // ह
        'c' to "\u0905", // अ
        'v' to "\u0916", // ख
        'b' to "\u0926", // द
        'n' to "\u0932", // ल
        'm' to "\u0903", // ः
        ',' to "\u093D", // ऽ
        '.' to "\u0964", // ।
        '/' to "\u0930", // र
    )

    private val SHIFT: Map<Char, String> = mapOf(
        '~' to "\u0965", // ॥
        '!' to "\u091C\u094D\u091E", // ज्ञ
        '@' to "\u0908", // ई
        '#' to "\u0918", // घ
        '$' to "\u0926\u094D\u0927", // द्ध
        '%' to "\u091B", // छ
        '^' to "\u091F", // ट
        '&' to "\u0920", // ठ
        '*' to "\u0921", // ड
        '(' to "\u0922", // ढ
        ')' to "\u0923", // ण
        '_' to "\u0913", // ओ
        '+' to "\u200C", // ZWNJ
        'Q' to "\u0924\u094D\u0924", // त्त
        'W' to "\u0921\u094D\u0922", // ड्ढ
        'E' to "\u0910", // ऐ
        'R' to "\u0926\u094D\u0935", // द्व
        'T' to "\u091F\u094D\u091F", // ट्ट
        'Y' to "\u0920\u094D\u0920", // ठ्ठ
        'U' to "\u090A", // ऊ
        'I' to "\u0915\u094D\u0937", // क्ष
        'O' to "\u0907", // इ
        'P' to "\u090F", // ए
        '{' to "\u0943", // ृ
        '}' to "\u0948", // ै
        '|' to "\u0902", // ं
        'A' to "\u0906", // आ
        'S' to "\u0919\u094D\u0915", // ङ्क
        'D' to "\u0919\u094D\u0917", // ङ्ग
        'F' to "\u0901", // ँ
        'G' to "\u0926\u094D\u0926", // द्द
        'H' to "\u091D", // झ
        'J' to "\u094B", // ो
        'K' to "\u092B", // फ
        'L' to "\u0940", // ी
        ':' to "\u091F\u094D\u0920", // ट्ठ
        '"' to "\u0942", // ू
        'Z' to "\u0915\u094D\u0915", // क्क
        'X' to "\u0939\u094D\u092E", // ह्म
        'C' to "\u090B", // ऋ
        'V' to "\u0950", // ॐ
        'B' to "\u094C", // ौ
        'N' to "\u0926\u094D\u092F", // द्य
        'M' to "\u0921\u094D\u0921", // ड्ड
        '<' to "\u0919", // ङ
        '>' to "\u0936\u094D\u0930", // श्र
        '?' to "\u0930\u0941", // रु
    )

    private val PREETI_SHIFT_OVERRIDES: Map<Char, String> = mapOf(
        'W' to "\u0927\u094D", // ध्
        'R' to "\u091A\u094D", // च्
        'T' to "\u0924\u094D", // त्
        'Y' to "\u0925\u094D", // थ्
        'S' to "\u0915\u094D", // क्
        'D' to "\u092E\u094D", // म्
        'G' to "\u0928\u094D", // न्
        ':' to "\u0938\u094D", // स्
        'Z' to "\u0936\u094D", // श्
        'X' to "\u0939\u094D", // ह्
        'N' to "\u0932\u094D", // ल्
    )

    /** All unshifted ASCII keys in physical order (number row, top, home, bottom). */
    val normalKeys: List<Char> get() = NORMAL.keys.toList()

    /** All shifted ASCII keys in physical order (number row, top, home, bottom). */
    val shiftKeys: List<Char> get() = SHIFT.keys.toList()

    /** Shifted ASCII keys whose output differs in [Variant.PREETI_HALF_CONSONANT]. */
    val preetiOverrideKeys: Set<Char> get() = PREETI_SHIFT_OVERRIDES.keys

    /** Returns the Devanagari text produced by [key], or `null` if the key is not part of the layout. */
    fun mapAsciiKey(key: Char, variant: Variant = Variant.MPP_TRADITIONAL): String? {
        if (variant == Variant.PREETI_HALF_CONSONANT) {
            val override = PREETI_SHIFT_OVERRIDES[key]
            if (override != null) return override
        }
        return NORMAL[key] ?: SHIFT[key]
    }

    /**
     * Simulates typing [keys] on the layout and returns the resulting text. Keys outside the layout
     * (space, newline, ...) are inserted verbatim. Every key output goes through
     * [DevanagariUnicodeComposer.compose] in logical-order mode.
     */
    fun typeSequence(keys: String, variant: Variant = Variant.MPP_TRADITIONAL): String {
        val sb = StringBuilder()
        for (key in keys) {
            val output = mapAsciiKey(key, variant) ?: key.toString()
            val action = DevanagariUnicodeComposer.compose(sb.toString(), output)
            if (action.deleteCharsBeforeCursor > 0) {
                sb.setLength(sb.length - action.deleteCharsBeforeCursor)
            }
            sb.append(action.insertText)
        }
        return sb.toString()
    }
}
