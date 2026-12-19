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
 * Conservative Devanagari word completion and next-word prediction for the traditional (Bakaman)
 * layout. Suggestions are never auto-committed.
 *
 * Optional per-call [UserLexiconOverlay] support (Phase 2): the shortcut expansion of the exact
 * prefix is offered first, personal words are boosted and completed, and blocked words are never
 * offered. Possibly offensive lexicon entries are filtered unless `allowPossiblyOffensive` is `true`.
 * With the default arguments the behaviour is identical to Phase 1.
 */
class NepaliWordPredictor(private val lexicon: NepaliCoreLexicon = NepaliCoreLexicon.default()) {

    /**
     * Completions of the Devanagari word being typed. A blank prefix falls back to
     * [predictNextWords] when [previousNepaliWord] is known.
     */
    fun predictCompletions(
        devanagariPrefix: String,
        previousNepaliWord: String? = null,
        maxCandidates: Int = 5,
        overlay: UserLexiconOverlay? = null,
        allowPossiblyOffensive: Boolean = false,
        previousPreviousNepaliWord: String? = null,
    ): List<TransliterationCandidate> {
        if (maxCandidates <= 0) return emptyList()
        val prefix = DevanagariUnicodeComposer.normalizeDevanagari(devanagariPrefix.trim())
        val previous = previousNepaliWord?.trim()?.takeIf { it.isNotEmpty() }
            ?.let { DevanagariUnicodeComposer.normalizeDevanagari(it) }
        val prevPrev = previousPreviousNepaliWord?.trim()?.takeIf { it.isNotEmpty() }
            ?.let { DevanagariUnicodeComposer.normalizeDevanagari(it) }
        if (prefix.isEmpty()) {
            return if (previous != null) {
                predictNextWords(previous, maxCandidates, overlay, allowPossiblyOffensive, prevPrev)
            } else {
                emptyList()
            }
        }
        val expansion = if (maxCandidates >= 2) overlay?.expansionFor(prefix) else null
        if (!DevanagariUnicodeComposer.containsDevanagari(prefix)) {
            return if (expansion != null) listOf(TransliterationCandidate(expansion, 1.0, isAutoCommit = false)) else emptyList()
        }

        // Only the most frequent matches, context successors and personal words can rank in the top
        // [maxCandidates], so the candidate pool stays small even for a 50,000+ word lexicon.
        val pool = LinkedHashMap<String, Int>()
        val extendedWords = HashSet<String>()
        for (e in lexicon.wordsWithPrefix(prefix, maxCandidates + POOL_MARGIN)) {
            pool[e.word] = e.frequency
            if (e.isExtendedVocabulary) extendedWords.add(e.word)
        }
        val mweWeights: Map<String, Int>
        if (previous != null) {
            for ((w, _) in lexicon.nextWordsForContext(prevPrev, previous)) {
                if (w.startsWith(prefix)) pool[w] = maxOf(pool[w] ?: 0, lexicon.frequencyOf(w))
            }
            val mweNext = lexicon.mweNextWords(previous, POOL_MARGIN)
            mweWeights = if (mweNext.isEmpty()) emptyMap() else mweNext.toMap()
            for ((w, _) in mweNext) {
                if (w.startsWith(prefix) && DevanagariUnicodeComposer.containsDevanagari(w)) {
                    pool[w] = maxOf(pool[w] ?: 0, lexicon.frequencyOf(w))
                }
            }
            overlay?.userNextWords(previous, POOL_MARGIN)?.forEach { (w, _) ->
                if (w.startsWith(prefix) && DevanagariUnicodeComposer.containsDevanagari(w)) {
                    pool[w] = maxOf(pool[w] ?: 0, lexicon.frequencyOf(w))
                }
            }
        } else {
            mweWeights = emptyMap()
        }
        overlay?.personalWordsWithPrefix(prefix)?.forEach { p ->
            if (DevanagariUnicodeComposer.containsDevanagari(p.word)) {
                pool[p.word] = maxOf(pool[p.word] ?: 0, p.frequency)
                extendedWords.remove(p.word)
            }
        }

        val scored = pool.entries.filter { (w, _) ->
            (allowPossiblyOffensive || !lexicon.isPossiblyOffensive(w)) && overlay?.isBlocked(w) != true
        }.map { (w, freq) ->
            var s = 2.0 * frequencyNorm(freq)
            if (w in extendedWords) s -= EXTENDED_VOCAB_PENALTY
            if (w == prefix) s -= 0.5
            if (previous != null) {
                val bw = lexicon.bigramWeight(previous, w)
                if (bw > 0) s += 1.5 + bw / 100.0
                if (prevPrev != null) {
                    val tw = lexicon.trigramWeight(prevPrev, previous, w)
                    if (tw > 0) s += 2.0 + 1.2 * tw / 100.0
                }
                val mw = mweWeights[w] ?: 0
                if (mw > 0) {
                    val mweNorm = if (mw <= 100) mw / 100.0 else 1.0 + ((mw.coerceAtMost(255) - 100) / 155.0) * 0.25
                    s += 1.0 + 0.65 * mweNorm
                }
                if (overlay != null) {
                    val ubw = overlay.userBigramWeight(previous, w)
                    if (ubw > 0) s += 1.2 + ubw / 100.0
                }
            }
            if (overlay != null) {
                if (overlay.isPersonalWord(w)) s += PERSONAL_BOOST
                val usageBoost = overlay.wordUsageBoost(w)
                if (usageBoost > 0.0) s += usageBoost
            }
            w to s
        }.sortedWith(compareByDescending<Pair<String, Double>> { it.second }.thenBy { it.first })
            .take(if (expansion != null) maxCandidates - 1 else maxCandidates)

        val conf = softmax(scored.map { it.second })
        val body = scored.mapIndexed { i, (w, _) -> TransliterationCandidate(w, conf[i], isAutoCommit = false) }
        return if (expansion != null) listOf(TransliterationCandidate(expansion, 1.0, isAutoCommit = false)) + body else body
    }

    /** Words that typically follow [previousNepaliWord] (and optional [previousPreviousNepaliWord]), strongest first. */
    fun predictNextWords(
        previousNepaliWord: String,
        maxCandidates: Int = 5,
        overlay: UserLexiconOverlay? = null,
        allowPossiblyOffensive: Boolean = false,
        previousPreviousNepaliWord: String? = null,
    ): List<TransliterationCandidate> {
        if (maxCandidates <= 0) return emptyList()
        val previous = DevanagariUnicodeComposer.normalizeDevanagari(previousNepaliWord.trim())
        if (previous.isEmpty()) return emptyList()
        val prevPrev = previousPreviousNepaliWord?.trim()?.takeIf { it.isNotEmpty() }
            ?.let { DevanagariUnicodeComposer.normalizeDevanagari(it) }

        val combined = LinkedHashMap<String, Int>()
        for ((w, weight) in lexicon.nextWordsForContext(prevPrev, previous)) {
            combined[w] = weight
        }
        for ((w, mw) in lexicon.mweNextWords(previous, maxCandidates * 2)) {
            // Calibrate MWE weight (typically 1..100 from AKD1 compiler, up to uint8 255) into
            // 15..80 so strong explicit bigrams/trigrams lead while natural phrase continuations surface.
            val clamped = mw.coerceIn(1, 255)
            val scaled = if (clamped <= 100) {
                15 + (clamped * 50) / 100
            } else {
                65 + ((clamped - 100) * 15) / 155
            }
            combined[w] = (combined[w] ?: 0) + scaled
        }
        overlay?.userNextWords(previous, maxCandidates * 2)?.forEach { (w, ubw) ->
            combined[w] = (combined[w] ?: 0) + ubw
        }

        // Grammatical auxiliary backoff for verified Nepali verb participles (`-िरहेको`, `-एको`, `-दै`)
        // when no lexical bigram/trigram/MWE continuations exist yet.
        if (combined.isEmpty() && isParticipleExpectingAuxiliary(previous)) {
            for ((aux, weight) in PARTICIPLE_AUXILIARIES) {
                if (aux in lexicon) combined[aux] = weight
            }
        }

        val next = combined.entries
            .filter { (w, _) ->
                (allowPossiblyOffensive || !lexicon.isPossiblyOffensive(w)) && overlay?.isBlocked(w) != true
            }
            .sortedWith(
                compareByDescending<Map.Entry<String, Int>> { it.value }
                    .thenByDescending { lexicon.frequencyOf(it.key) }
                    .thenBy { it.key },
            )
            .take(maxCandidates)
            .map { it.key to it.value }
        val total = next.sumOf { it.second }.toDouble()
        return next.map { (w, weight) ->
            TransliterationCandidate(w, if (total > 0) weight / total else 0.0, isAutoCommit = false)
        }
    }

    private fun isParticipleExpectingAuxiliary(word: String): Boolean {
        val split = NepaliMorphologyEngine.decomposeDevanagari(word, lexicon) ?: return false
        return split.second in PARTICIPLE_SUFFIXES
    }

    private companion object {
        const val POOL_MARGIN = 32
        const val PERSONAL_BOOST = 1.0
        const val EXTENDED_VOCAB_PENALTY = 0.55

        val PARTICIPLE_SUFFIXES: Set<String> = setOf(
            "इरहेको", "इरहेका", "इरहेकी", "दै", "एको", "एका", "एकी",
        )

        val PARTICIPLE_AUXILIARIES: List<Pair<String, Int>> = listOf(
            "छ" to 55,
            "थियो" to 45,
            "छैन" to 40,
            "छन्" to 35,
            "छु" to 30,
        )
    }
}
