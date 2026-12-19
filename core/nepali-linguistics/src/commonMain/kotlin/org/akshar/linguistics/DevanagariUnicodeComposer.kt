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
import org.akshar.linguistics.DevanagariScript.ZWJ
import org.akshar.linguistics.DevanagariScript.ZWNJ
import org.akshar.linguistics.DevanagariScript.isCombiningMark
import org.akshar.linguistics.DevanagariScript.isConsonant
import org.akshar.linguistics.DevanagariScript.isDependentVowel
import org.akshar.linguistics.DevanagariScript.isVedicMark
import org.akshar.linguistics.DevanagariScript.isVowelModifier

/**
 * Stateless composer that turns key output into well-formed logical-order Unicode Devanagari.
 *
 * The composer never needs editor state beyond the text before the cursor: every call returns a
 * [ComposeAction] (delete N code units, then insert text) which the host applies atomically.
 *
 * Behaviour:
 * - **Logical Unicode entry** (default): text is appended in logical order (`क` + `ि` = `कि`,
 *   reph `र्` before its consonant, rakar `्र` after it, ZWJ/ZWNJ after a virama, `ँ`/`ं`/`ः` after the
 *   syllable). The trailing syllable is canonicalised with [normalizeDevanagari], so for example a
 *   nukta typed after a matra or an anusvara typed before a matra is put into canonical order.
 * - **Double-virama guard**: a virama typed directly after a virama is swallowed (a ZWJ/ZWNJ in
 *   between is respected); a rakar `्र` typed after a virama becomes a plain `र`, yielding `क्र`.
 * - **Preeti ikar reorder** (opt-in): users of legacy Preeti/visual-order typing press `ि` *before*
 *   the consonant (cluster) it belongs to. The composer then keeps a pending `ि` and moves it behind
 *   the consonant cluster as the cluster is typed:
 *   `"" + "ि" = "ि"`, `"ि" + "स" = "सि"`, `"सि" + "्" = "स्ि"`, `"स्ि" + "त" = "स्ति"`,
 *   `"ि" + "क्ष" = "क्षि"`. When `ि` is pressed directly after a consonant it is held as a pending
 *   sign written as `ZWNJ + ि` (visibly detached) until the next consonant arrives:
 *   `"व्य" + "ि" = "व्य\u200Cि"`, `"व्य\u200Cि" + "क" = "व्यकि"`.
 */
object DevanagariUnicodeComposer {

    fun compose(precedingText: String, toInsert: String, preetiIkarReorder: Boolean = false): ComposeAction {
        if (toInsert.isEmpty()) return ComposeAction(0, "")
        var insert = toInsert

        // Double-virama guard: never stack two viramas unless a ZWJ/ZWNJ separates them.
        if (insert[0] == VIRAMA && endsWithVirama(precedingText, preetiIkarReorder)) {
            insert = insert.substring(1)
            if (insert.isEmpty()) return ComposeAction(0, "")
        }

        if (preetiIkarReorder) {
            val reordered = composePreeti(precedingText, insert)
            if (reordered != null) return reordered
        }
        return composeCanonical(precedingText, insert)
    }

    /**
     * Canonicalises Devanagari text without any dependency on platform normalizers:
     * - precomposed nukta letters U+0958..U+095F are decomposed (they are NFC composition
     *   exclusions), while NNNA/RRA/LLLA (U+0929/U+0931/U+0934) are composed as in NFC;
     * - inside every run of combining marks the nukta comes first, followed by virama and dependent
     *   vowel signs (relative order kept), then candrabindu/anusvara/visarga, then Vedic marks.
     *
     * Text without Devanagari is returned unchanged.
     */
    fun normalizeDevanagari(text: String): String {
        if (!containsDevanagari(text)) return text

        val decomposed = StringBuilder(text.length + 4)
        for (c in text) {
            val base = nuktaDecomposition(c)
            if (base != null) {
                decomposed.append(base)
                decomposed.append(NUKTA)
            } else {
                decomposed.append(c)
            }
        }

        val chars = decomposed.toString().toCharArray()
        var i = 0
        while (i < chars.size) {
            if (isCombiningMark(chars[i])) {
                var j = i
                while (j < chars.size && isCombiningMark(chars[j])) j++
                if (j - i > 1) sortMarkRun(chars, i, j)
                i = j
            } else {
                i++
            }
        }

        val out = StringBuilder(chars.size)
        var k = 0
        while (k < chars.size) {
            val c = chars[k]
            if (k + 1 < chars.size && chars[k + 1] == NUKTA) {
                val composed = nuktaComposition(c)
                if (composed != null) {
                    out.append(composed)
                    k += 2
                    continue
                }
            }
            out.append(c)
            k++
        }
        return out.toString()
    }

    fun containsDevanagari(text: CharSequence): Boolean {
        for (i in 0 until text.length) {
            if (DevanagariScript.isDevanagari(text[i])) return true
        }
        return false
    }

    /**
     * Rewrites the alternate eyelash-ra encoding `ऱ्` (RRA + VIRAMA) into the preferred Nepali
     * encoding `र्‍` (RA + VIRAMA + ZWJ). Useful for search and de-duplication.
     */
    fun toPreferredEyelashRa(text: String): String =
        text.replace(DevanagariScript.EYELASH_RA_ALTERNATE, DevanagariScript.EYELASH_RA)

    // ---------------------------------------------------------------------------------------------

    private fun endsWithVirama(text: String, preeti: Boolean): Boolean {
        if (text.isEmpty()) return false
        val last = text[text.length - 1]
        if (last == VIRAMA) return true
        // Preeti pending state "C्ि": the virama is logically the last sign typed.
        return preeti && last == VOWEL_SIGN_I && text.length >= 2 && text[text.length - 2] == VIRAMA
    }

    private fun composeCanonical(precedingText: String, insert: String): ComposeAction {
        val tailStart = if (isCombiningMark(insert[0])) trailingSyllableStart(precedingText) else precedingText.length
        val tail = precedingText.substring(tailStart)
        val combined = tail + insert
        val normalized = normalizeDevanagari(combined)
        if (normalized == combined) return ComposeAction(0, insert)
        var p = 0
        val max = minOf(tail.length, normalized.length)
        while (p < max && tail[p] == normalized[p]) p++
        return ComposeAction(tail.length - p, normalized.substring(p))
    }

    /** Start index of the last base character plus its trailing combining marks. */
    private fun trailingSyllableStart(text: String): Int {
        var i = text.length
        while (i > 0 && isCombiningMark(text[i - 1])) i--
        if (i > 0) i--
        return i
    }

    private fun composePreeti(precedingText: String, insert: String): ComposeAction? {
        val len = precedingText.length
        val last = if (len > 0) precedingText[len - 1] else null

        // (1) A pending ikar is waiting and a consonant (cluster) arrives: move ि behind it.
        if (last == VOWEL_SIGN_I && isConsonantCluster(insert)) {
            val beforeIkar = if (len >= 2) precedingText[len - 2] else null
            if (beforeIkar == null || !isAttachableBase(precedingText, len - 2)) {
                // ZWNJ + ि is our explicit pending marker unless the ZWNJ belongs to an explicit halanta.
                val removeMarker = beforeIkar == ZWNJ && !(len >= 3 && precedingText[len - 3] == VIRAMA)
                return ComposeAction(if (removeMarker) 2 else 1, insert + VOWEL_SIGN_I)
            }
            return null
        }

        // (2) ि bound to a consonant and a virama arrives: keep ि behind the growing cluster.
        if (last == VOWEL_SIGN_I && insert[0] == VIRAMA && len >= 2 && isAttachableBase(precedingText, len - 2)) {
            return ComposeAction(1, insert + VOWEL_SIGN_I)
        }

        // (3) ि pressed right after a consonant: hold it as a visibly pending sign for the next consonant.
        if (insert.length == 1 && insert[0] == VOWEL_SIGN_I && len >= 1 && isAttachableBase(precedingText, len - 1)) {
            return ComposeAction(0, "$ZWNJ$VOWEL_SIGN_I")
        }
        return null
    }

    /** True if [index] holds a consonant, optionally followed by a nukta at [index]. */
    private fun isAttachableBase(text: String, index: Int): Boolean {
        if (index < 0 || index >= text.length) return false
        val c = text[index]
        if (isConsonant(c)) return true
        return c == NUKTA && index >= 1 && isConsonant(text[index - 1])
    }

    /** Matches `C ़? (् (ZWJ|ZWNJ)? C ़?)* ्?` exactly, i.e. a bare consonant or conjunct key output. */
    private fun isConsonantCluster(s: String): Boolean {
        var i = 0
        if (i >= s.length || !isConsonant(s[i])) return false
        i++
        while (i < s.length) {
            val c = s[i]
            when {
                c == NUKTA && isConsonant(s[i - 1]) -> i++
                c == VIRAMA -> {
                    i++
                    if (i < s.length && (s[i] == ZWJ || s[i] == ZWNJ)) i++
                    if (i < s.length) {
                        if (!isConsonant(s[i])) return false
                        i++
                    }
                }
                else -> return false
            }
        }
        return true
    }

    private fun markRank(c: Char): Int = when {
        c == NUKTA -> 0
        c == VIRAMA || isDependentVowel(c) -> 1
        isVowelModifier(c) -> 2
        isVedicMark(c) -> 3
        else -> 1
    }

    /** Stable insertion sort of `chars[from until to]` by [markRank]. */
    private fun sortMarkRun(chars: CharArray, from: Int, to: Int) {
        for (i in from + 1 until to) {
            val c = chars[i]
            val rank = markRank(c)
            var j = i - 1
            while (j >= from && markRank(chars[j]) > rank) {
                chars[j + 1] = chars[j]
                j--
            }
            chars[j + 1] = c
        }
    }

    private fun nuktaDecomposition(c: Char): Char? = when (c) {
        '\u0929' -> '\u0928'
        '\u0931' -> '\u0930'
        '\u0934' -> '\u0933'
        '\u0958' -> '\u0915'
        '\u0959' -> '\u0916'
        '\u095A' -> '\u0917'
        '\u095B' -> '\u091C'
        '\u095C' -> '\u0921'
        '\u095D' -> '\u0922'
        '\u095E' -> '\u092B'
        '\u095F' -> '\u092F'
        else -> null
    }

    private fun nuktaComposition(c: Char): Char? = when (c) {
        '\u0928' -> '\u0929'
        '\u0930' -> '\u0931'
        '\u0933' -> '\u0934'
        else -> null
    }
}
