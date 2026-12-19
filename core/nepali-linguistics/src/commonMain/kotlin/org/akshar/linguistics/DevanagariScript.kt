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
 * Unicode constants and character classifiers for the Devanagari script as used for Nepali.
 *
 * All classifiers operate on single UTF-16 code units, which is sufficient because the whole
 * Devanagari block (U+0900..U+097F) and Devanagari Extended (U+A8E0..U+A8FF) lie in the BMP.
 */
object DevanagariScript {
    const val BLOCK_START: Char = '\u0900'
    const val BLOCK_END: Char = '\u097F'
    const val EXTENDED_BLOCK_START: Char = '\uA8E0'
    const val EXTENDED_BLOCK_END: Char = '\uA8FF'

    const val CANDRABINDU: Char = '\u0901'
    const val CHANDRABINDU: Char = CANDRABINDU
    const val ANUSVARA: Char = '\u0902'
    const val VISARGA: Char = '\u0903'
    const val NUKTA: Char = '\u093C'
    const val AVAGRAHA: Char = '\u093D'
    const val VOWEL_SIGN_AA: Char = '\u093E'
    const val VOWEL_SIGN_I: Char = '\u093F'
    const val VOWEL_SIGN_II: Char = '\u0940'
    const val VOWEL_SIGN_U: Char = '\u0941'
    const val VOWEL_SIGN_UU: Char = '\u0942'
    const val VOWEL_SIGN_VOCALIC_R: Char = '\u0943'
    const val VOWEL_SIGN_E: Char = '\u0947'
    const val VOWEL_SIGN_AI: Char = '\u0948'
    const val VOWEL_SIGN_O: Char = '\u094B'
    const val VOWEL_SIGN_AU: Char = '\u094C'
    const val VIRAMA: Char = '\u094D'
    const val HALANTA: Char = VIRAMA
    const val OM: Char = '\u0950'
    const val DANDA: Char = '\u0964'
    const val DOUBLE_DANDA: Char = '\u0965'
    const val DIGIT_ZERO: Char = '\u0966'
    const val DIGIT_NINE: Char = '\u096F'

    const val LETTER_KA: Char = '\u0915'
    const val LETTER_HA: Char = '\u0939'
    const val LETTER_RA: Char = '\u0930'
    const val LETTER_RRA: Char = '\u0931'

    /** ZERO WIDTH JOINER: requests a half form / eyelash-ra after a virama. */
    const val ZWJ: Char = '\u200D'

    /** ZERO WIDTH NON-JOINER: forces a visible halanta after a virama. */
    const val ZWNJ: Char = '\u200C'

    /** Reph (र्) as typed in logical order before the consonant it sits on. */
    const val REPH: String = "\u0930\u094D"

    /** Rakar (्र) as typed after the consonant it attaches to. */
    const val RAKAR: String = "\u094D\u0930"

    /** Preferred Nepali eyelash-ra: RA + VIRAMA + ZWJ. */
    const val EYELASH_RA: String = "\u0930\u094D\u200D"

    /** Alternate eyelash-ra encoding: RRA + VIRAMA. */
    const val EYELASH_RA_ALTERNATE: String = "\u0931\u094D"

    fun isDevanagari(c: Char): Boolean =
        c in BLOCK_START..BLOCK_END || c in EXTENDED_BLOCK_START..EXTENDED_BLOCK_END

    /** Consonant letters including the precomposed nukta forms and the Sindhi/Kashmiri additions. */
    fun isConsonant(c: Char): Boolean =
        c in '\u0915'..'\u0939' || c in '\u0958'..'\u095F' || c in '\u0979'..'\u097F'

    fun isIndependentVowel(c: Char): Boolean =
        c in '\u0904'..'\u0914' || c == '\u0960' || c == '\u0961' || c in '\u0972'..'\u0977'

    /** Dependent vowel signs (matras), excluding the virama. */
    fun isDependentVowel(c: Char): Boolean =
        c == '\u093A' || c == '\u093B' || c in '\u093E'..'\u094C' ||
            c == '\u094E' || c == '\u094F' || c in '\u0955'..'\u0957' || c == '\u0962' || c == '\u0963'

    /** Candrabindu, anusvara, visarga (and the inverted candrabindu U+0900). */
    fun isVowelModifier(c: Char): Boolean = c in '\u0900'..'\u0903'

    /** Vedic tone marks and stress signs that may trail a syllable. */
    fun isVedicMark(c: Char): Boolean = c in '\u0951'..'\u0954' || c in '\uA8E0'..'\uA8F1'

    /**
     * Any combining (non-spacing or spacing) mark that attaches to a preceding base character:
     * vowel modifiers, nukta, matras, virama and Vedic marks.
     */
    fun isCombiningMark(c: Char): Boolean =
        isVowelModifier(c) || c == NUKTA || isDependentVowel(c) || c == VIRAMA || isVedicMark(c)

    fun isVirama(c: Char): Boolean = c == VIRAMA

    fun isNukta(c: Char): Boolean = c == NUKTA

    fun isNepaliDigit(c: Char): Boolean = c in DIGIT_ZERO..DIGIT_NINE

    fun isJoiner(c: Char): Boolean = c == ZWJ || c == ZWNJ

    /** Replaces ASCII digits `0`-`9` with Nepali digits `०`-`९`; every other character is kept. */
    fun toNepaliDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            sb.append(if (c in '0'..'9') DIGIT_ZERO + (c - '0') else c)
        }
        return sb.toString()
    }

    /** Replaces Nepali digits `०`-`९` with ASCII digits `0`-`9`; every other character is kept. */
    fun toAsciiDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            sb.append(if (isNepaliDigit(c)) '0' + (c - DIGIT_ZERO) else c)
        }
        return sb.toString()
    }
}
