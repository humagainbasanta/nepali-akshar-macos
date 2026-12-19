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
 * Clean-room converter between legacy **Preeti** font text (ASCII codes rendered as Nepali glyphs)
 * and standard Nepali Unicode. It is a document utility (e.g. "paste Preeti text, get Unicode") and
 * is completely separate from normal Unicode typing ([BakamanKeyMapper], [DevanagariUnicodeComposer]).
 *
 * Preeti stores text in *visual* order, so conversion is a character map followed by reordering:
 * - `l` (ि) is typed before its consonant cluster and is moved after it: `ljBfyL{` → `विद्यार्थी`;
 * - `{` (reph, र्) is typed after its syllable and is moved before the cluster: `sfo{qmd` → `कार्यक्रम`;
 * - `m` is the right-side hook glyph: `km` → `फ`, `em` → `झ`, `pm` → `ऊ`, `qm` → `क्र`, `Qm` → `क्त`;
 * - half forms (`S` क्, `D` म्, `G` न्, `:` स्, …) join the next consonant, and a half form followed
 *   by `f` (the ा stem) is the full letter: `0f` → `ण`, `If` → `क्ष`;
 * - vowels are composed from glyph pieces: `c` अ, `cf` आ, `cf]` ओ, `cf}` औ, `O` इ, `O{` ई, `P` ए,
 *   `P]` ऐ, `f]` ो, `f}` ौ.
 *
 * Note that in Preeti the digit keys type letters (`7` ठ, `8` ड, `3` घ, …) while the shifted digit
 * keys type Devanagari numerals (`!` १, `@` २, … `)` ०), and `.` is the danda `।`.
 *
 * [unicodeToPreeti] produces canonical Preeti for Nepali text such that
 * `preetiToUnicode(unicodeToPreeti(text)) == text` for ordinary Nepali words. Latin letters, ASCII
 * digits and some ASCII punctuation have no Preeti encoding and are converted lossily.
 */
object PreetiUnicodeConverter {

    /** Private-use placeholders for the hook glyph `m` and the reph `{` during reordering. */
    private const val HOOK = '\uE000'
    private const val REPH = '\uE001'

    private val PREETI_TO_UNICODE: Map<Char, String> = mapOf(
        'a' to "ब", 'b' to "द", 'c' to "अ", 'd' to "म", 'e' to "भ", 'f' to "ा", 'g' to "न", 'h' to "ज",
        'i' to "ष्", 'j' to "व", 'k' to "प", 'l' to "ि", 'm' to HOOK.toString(), 'n' to "ल", 'o' to "य",
        'p' to "उ", 'q' to "त्र", 'r' to "च", 's' to "क", 't' to "त", 'u' to "ग", 'v' to "ख", 'w' to "ध",
        'x' to "ह", 'y' to "थ", 'z' to "श",
        'A' to "ब्", 'B' to "द्य", 'C' to "ऋ", 'D' to "म्", 'E' to "भ्", 'F' to "ँ", 'G' to "न्", 'H' to "ज्",
        'I' to "क्ष्", 'J' to "व्", 'K' to "प्", 'L' to "ी", 'M' to "ः", 'N' to "ल्", 'O' to "इ", 'P' to "ए",
        'Q' to "त्त", 'R' to "च्", 'S' to "क्", 'T' to "त्", 'U' to "ग्", 'V' to "ख्", 'W' to "ध्", 'X' to "ह्",
        'Y' to "थ्", 'Z' to "श्",
        '0' to "ण्", '1' to "ज्ञ", '2' to "द्द", '3' to "घ", '4' to "द्ध", '5' to "छ", '6' to "ट", '7' to "ठ",
        '8' to "ड", '9' to "ढ",
        ')' to "०", '!' to "१", '@' to "२", '#' to "३", '$' to "४", '%' to "५", '^' to "६", '&' to "७",
        '*' to "८", '(' to "९",
        '`' to "ञ", '~' to "ञ्", '-' to "(", '_' to ")", '=' to ".", '+' to "ं", '[' to "ृ", '{' to REPH.toString(),
        ']' to "े", '}' to "ै", '\\' to "्", '|' to "्र", ';' to "स", ':' to "स्", '\'' to "ु", '"' to "ू",
        ',' to ",", '<' to "?", '.' to "।", '>' to "श्र", '/' to "र", '?' to "रु",
        // Common extended (Latin-1) Preeti glyphs.
        'ª' to "ङ", 'Í' to "ङ्क", 'Ë' to "ङ्ग", 'å' to "द्व", 'ç' to "ॐ", 'Ø' to "्य", '«' to "्र", '»' to "्र",
    )

    private const val MATRAS = "ािीुूृेैोौंःँ"
    private const val MATRAS_NO_I = "ाीुूृेैोौंःँ"

    /** Ordered post-processing rules applied after the character map. */
    private val RULES: List<Pair<Regex, String>> = listOf(
        Regex("्ा") to "",
        Regex("(त्र|त्त)([^उभप\\s]+?)$HOOK") to "$1$HOOK$2",
        Regex("त्र$HOOK") to "क्र",
        Regex("त्त$HOOK") to "क्त",
        Regex("([^उभप\\s$HOOK]+?)$HOOK") to "$HOOK$1",
        Regex("उ$HOOK") to "ऊ",
        Regex("भ$HOOK") to "झ",
        Regex("प$HOOK") to "फ",
        Regex("$HOOK") to "",
        Regex("इ$REPH") to "ई",
        Regex("ि((.्)*[^्])") to "$1ि",
        Regex("(.[$MATRAS]*?)$REPH") to "$REPH$1",
        Regex("((.्)*)$REPH") to "$REPH$1",
        Regex("$REPH") to "र्",
        Regex("([$MATRAS_NO_I]+?)(्(.्)*[^्])") to "$2$1",
        Regex("्([$MATRAS_NO_I]+?)((.्)*[^्])") to "्$2$1",
        Regex("([ंँ])([ािीुूृेैोौः]*)") to "$2$1",
        Regex("ँँ") to "ँ",
        Regex("ंं") to "ं",
        Regex("ेे") to "े",
        Regex("ैै") to "ै",
        Regex("ुु") to "ु",
        Regex("ूू") to "ू",
        Regex("ेा") to "ाे",
        Regex("ैा") to "ाै",
        Regex("अाे") to "ओ",
        Regex("अाै") to "औ",
        Regex("अा") to "आ",
        Regex("एे") to "ऐ",
        Regex("ाे") to "ो",
        Regex("ाै") to "ौ",
        Regex("।।") to "॥",
    )

    /** Converts Preeti-encoded [input] to standard Nepali Unicode (canonical form). */
    fun preetiToUnicode(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length * 2)
        for (c in input) sb.append(PREETI_TO_UNICODE[c] ?: c.toString())
        var text = sb.toString()
        for ((regex, replacement) in RULES) text = regex.replace(text, replacement)
        return DevanagariUnicodeComposer.normalizeDevanagari(text)
    }

    // ------------------------------------------------------------------ Unicode -> Preeti

    private val FULL: Map<Char, String> = mapOf(
        'क' to "s", 'ख' to "v", 'ग' to "u", 'घ' to "3", 'ङ' to "ª", 'च' to "r", 'छ' to "5", 'ज' to "h",
        'झ' to "em", 'ञ' to "`", 'ट' to "6", 'ठ' to "7", 'ड' to "8", 'ढ' to "9", 'ण' to "0f", 'त' to "t",
        'थ' to "y", 'द' to "b", 'ध' to "w", 'न' to "g", 'प' to "k", 'फ' to "km", 'ब' to "a", 'भ' to "e",
        'म' to "d", 'य' to "o", 'र' to "/", 'ल' to "n", 'व' to "j", 'श' to "z", 'ष' to "if", 'स' to ";",
        'ह' to "x",
    )

    private val HALF: Map<Char, String> = mapOf(
        'क' to "S", 'ख' to "V", 'ग' to "U", 'च' to "R", 'ज' to "H", 'ञ' to "~", 'ण' to "0", 'त' to "T",
        'थ' to "Y", 'ध' to "W", 'न' to "G", 'प' to "K", 'ब' to "A", 'भ' to "E", 'म' to "D", 'ल' to "N",
        'व' to "J", 'श' to "Z", 'ष' to "i", 'स' to ":", 'ह' to "X",
    )

    /** Conjuncts with a dedicated Preeti glyph, longest first. */
    private val CONJUNCTS: List<Pair<String, String>> = listOf(
        "क्ष्" to "I", "क्ष" to "If", "त्र" to "q", "श्र" to ">", "ज्ञ" to "1", "द्द" to "2", "द्ध" to "4",
        "द्य" to "B", "त्त" to "Q", "क्र" to "qm", "क्त" to "Qm",
    ).sortedByDescending { it.first.length }

    private val INDEPENDENT_VOWELS: Map<Char, String> = mapOf(
        'अ' to "c", 'आ' to "cf", 'इ' to "O", 'ई' to "O{", 'उ' to "p", 'ऊ' to "pm", 'ए' to "P", 'ऐ' to "P]",
        'ओ' to "cf]", 'औ' to "cf}", 'ऋ' to "C",
    )

    private val VOWEL_SIGNS: Map<Char, String> = mapOf(
        'ा' to "f", 'ी' to "L", 'ु' to "'", 'ू' to "\"", 'ृ' to "[", 'े' to "]", 'ै' to "}", 'ो' to "f]",
        'ौ' to "f}",
    )

    private val MODIFIERS: Map<Char, String> = mapOf('ं' to "+", 'ँ' to "F", 'ः' to "M")

    private val OTHERS: Map<Char, String> = mapOf(
        '०' to ")", '१' to "!", '२' to "@", '३' to "#", '४' to "$", '५' to "%", '६' to "^", '७' to "&",
        '८' to "*", '९' to "(",
        '0' to ")", '1' to "!", '2' to "@", '3' to "#", '4' to "$", '5' to "%", '6' to "^", '7' to "&",
        '8' to "*", '9' to "(",
        '।' to ".", '॥' to "..", '(' to "-", ')' to "_", '.' to "=", '?' to "<",
    )

    /** Converts Nepali Unicode [input] to Preeti codes (canonical visual-order encoding). */
    fun unicodeToPreeti(input: String): String {
        val text = DevanagariUnicodeComposer.normalizeDevanagari(input)
        val out = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                DevanagariScript.isConsonant(c) -> i = encodeSyllable(text, i, out)
                INDEPENDENT_VOWELS.containsKey(c) -> {
                    out.append(INDEPENDENT_VOWELS.getValue(c))
                    i++
                    while (i < text.length && MODIFIERS.containsKey(text[i])) out.append(MODIFIERS.getValue(text[i++]))
                }
                VOWEL_SIGNS.containsKey(c) -> {
                    out.append(VOWEL_SIGNS.getValue(c))
                    i++
                }
                c == 'ि' -> {
                    out.append('l')
                    i++
                }
                MODIFIERS.containsKey(c) -> {
                    out.append(MODIFIERS.getValue(c))
                    i++
                }
                c == DevanagariScript.VIRAMA -> {
                    out.append('\\')
                    i++
                }
                else -> {
                    out.append(OTHERS[c] ?: c.toString())
                    i++
                }
            }
        }
        return out.toString()
    }

    /** Encodes the syllable starting at consonant [start]; returns the index after it. */
    private fun encodeSyllable(text: String, start: Int, out: StringBuilder): Int {
        var i = start
        var reph = false
        // Reph: र् followed by a consonant (not an eyelash र् + ZWJ).
        if (text[i] == 'र' && i + 2 < text.length && text[i + 1] == DevanagariScript.VIRAMA &&
            DevanagariScript.isConsonant(text[i + 2])
        ) {
            reph = true
            i += 2
        }
        // Consonant cluster: C (् C)* [्]
        val clusterStart = i
        i++
        while (i < text.length) {
            if (text[i] == DevanagariScript.NUKTA) {
                i++
            } else if (text[i] == DevanagariScript.VIRAMA && i + 1 < text.length && DevanagariScript.isConsonant(text[i + 1])) {
                i += 2
            } else {
                break
            }
        }
        if (i < text.length && text[i] == DevanagariScript.VIRAMA) i++ // trailing halant
        val cluster = text.substring(clusterStart, i)

        val signs = StringBuilder()
        var hasI = false
        val mods = StringBuilder()
        while (i < text.length) {
            val c = text[i]
            when {
                c == 'ि' -> hasI = true
                VOWEL_SIGNS.containsKey(c) -> signs.append(c)
                MODIFIERS.containsKey(c) -> mods.append(c)
                else -> break
            }
            i++
        }

        if (hasI) out.append('l')
        if (cluster == "र" && signs.isNotEmpty() && signs[0] == 'ु') {
            out.append('?')
            signs.deleteAt(0)
        } else {
            out.append(encodeCluster(cluster))
        }
        for (s in signs) out.append(VOWEL_SIGNS.getValue(s))
        if (reph) out.append('{')
        for (m in mods) out.append(MODIFIERS.getValue(m))
        return i
    }

    private fun encodeCluster(cluster: String): String {
        val out = StringBuilder()
        var i = 0
        loop@ while (i < cluster.length) {
            for ((u, p) in CONJUNCTS) {
                if (cluster.startsWith(u, i)) {
                    out.append(p)
                    i += u.length
                    if (i < cluster.length && cluster[i] == DevanagariScript.VIRAMA) {
                        out.append('\\')
                        i++
                    }
                    continue@loop
                }
            }
            val c = cluster[i]
            if (!DevanagariScript.isConsonant(c)) {
                out.append(if (c == DevanagariScript.VIRAMA) "\\" else c.toString())
                i++
                continue
            }
            val full = FULL[c] ?: c.toString()
            val hasHalant = i + 1 < cluster.length && cluster[i + 1] == DevanagariScript.VIRAMA
            if (hasHalant && i + 2 < cluster.length && cluster[i + 2] == 'र' &&
                (i + 3 >= cluster.length || cluster[i + 3] != DevanagariScript.VIRAMA) && c != 'र'
            ) {
                out.append(full).append('|') // rakar
                i += 3
            } else if (hasHalant) {
                out.append(HALF[c] ?: "$full\\")
                i += 2
            } else {
                out.append(full)
                i++
            }
        }
        return out.toString()
    }
}
