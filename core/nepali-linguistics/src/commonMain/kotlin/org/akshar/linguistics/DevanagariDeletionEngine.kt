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

import org.akshar.linguistics.DevanagariScript.NUKTA
import org.akshar.linguistics.DevanagariScript.VIRAMA
import org.akshar.linguistics.DevanagariScript.VOWEL_SIGN_I
import org.akshar.linguistics.DevanagariScript.ZWNJ
import org.akshar.linguistics.DevanagariScript.isCombiningMark
import org.akshar.linguistics.DevanagariScript.isConsonant
import org.akshar.linguistics.DevanagariScript.isDevanagari
import org.akshar.linguistics.DevanagariScript.isJoiner

/**
 * Backspace and cursor-movement rules for Devanagari.
 *
 * Backspace peels off one logical editing step at a time (matra, modifier, nukta, virama or base
 * consonant), which is what Nepali typists expect, while everything that is not Devanagari is handed
 * back to the platform (`null`) so that ICU grapheme-cluster deletion keeps emoji ZWJ sequences,
 * skin-tone modifiers and regional-indicator flags atomic.
 *
 * Akshara navigation groups `C (् (ZWJ|ZWNJ)? C)* (matra)* (ँ|ं|ः)*` (with optional nukta after
 * each consonant) into a single unit.
 */
object DevanagariDeletionEngine {

    /**
     * Number of UTF-16 code units to delete before the cursor for one backspace press, `0` for empty
     * text, or `null` if the platform's default (grapheme-cluster) deletion should be used.
     */
    fun charsToDeleteBeforeCursor(textBeforeCursor: String): Int? {
        val len = textBeforeCursor.length
        if (len == 0) return 0
        val last = textBeforeCursor[len - 1]
        if (isJoiner(last)) {
            // virama + ZWJ/ZWNJ is deleted as a pair so that no orphan joiner is left behind.
            return if (len >= 2 && textBeforeCursor[len - 2] == VIRAMA) 2 else null
        }
        if (!isDevanagari(last)) return null
        // A pending Preeti ikar (ZWNJ + ि right after a consonant) is removed together with its marker.
        if (last == VOWEL_SIGN_I && len >= 3 && textBeforeCursor[len - 2] == ZWNJ &&
            textBeforeCursor[len - 3] != VIRAMA
        ) {
            return 2
        }
        return 1
    }

    /** Start index of the akshara (or other text unit) that ends at or contains `cursorIndex - 1`. */
    fun previousAksharaBoundary(text: CharSequence, cursorIndex: Int): Int {
        val cursor = cursorIndex.coerceIn(0, text.length)
        if (cursor == 0) return 0
        var unitStart = runStart(text, cursor)
        while (true) {
            val end = unitEnd(text, unitStart)
            if (end >= cursor) return unitStart
            unitStart = end
        }
    }

    /** End index of the akshara (or other text unit) that starts at or contains `cursorIndex`. */
    fun nextAksharaBoundary(text: CharSequence, cursorIndex: Int): Int {
        val cursor = cursorIndex.coerceIn(0, text.length)
        if (cursor >= text.length) return text.length
        var unitStart = runStart(text, cursor)
        while (true) {
            val end = unitEnd(text, unitStart)
            if (end > cursor) return end
            unitStart = end
        }
    }

    /**
     * A safe position at or before [cursor] from which units can be segmented forward: the start of
     * the contiguous Devanagari/joiner run that touches the cursor from the left.
     */
    private fun runStart(text: CharSequence, cursor: Int): Int {
        var i = cursor
        while (i > 0 && (isDevanagari(text[i - 1]) || isJoiner(text[i - 1]))) i--
        if (i == cursor && i > 0 && text[i - 1].isLowSurrogate() && i >= 2 && text[i - 2].isHighSurrogate()) {
            // Never start segmentation between the two halves of a surrogate pair.
            return i - 2
        }
        if (i == cursor && i > 0) return i - 1
        return i
    }

    /** End (exclusive) of the text unit starting at [start]. */
    private fun unitEnd(text: CharSequence, start: Int): Int {
        val n = text.length
        if (start >= n) return n
        val c = text[start]
        if (c.isHighSurrogate() && start + 1 < n && text[start + 1].isLowSurrogate()) return start + 2
        if (!isDevanagari(c)) return start + 1

        var i = start + 1
        if (isConsonant(c)) {
            if (i < n && text[i] == NUKTA) i++
            // (् (ZWJ|ZWNJ)? C ़?)*  - a trailing virama (+ joiner) without consonant also belongs here.
            while (i < n && text[i] == VIRAMA) {
                i++
                if (i < n && isJoiner(text[i])) i++
                if (i < n && isConsonant(text[i])) {
                    i++
                    if (i < n && text[i] == NUKTA) i++
                } else {
                    return i
                }
            }
        }
        // Trailing matras, modifiers and any remaining combining marks.
        while (i < n && isCombiningMark(text[i])) i++
        return i
    }
}
