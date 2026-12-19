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

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.math.ln

/**
 * The user's personal language data, layered on top of the shared lexicons:
 * - **personal words** ([addWord]) – boosted in suggestions and never auto-corrected away;
 * - **text-expansion shortcuts** ([addShortcut]) – e.g. `नम` → `नमस्ते, आरामै हुनुहुन्छ?`;
 * - **blocked words** ([blockWord]) – never suggested;
 * - **correction rejections** ([recordRejection]) – once the user undoes an auto-correction it is
 *   no longer auto-applied for that input. Nothing is learned in private (incognito) sessions.
 *
 * Thread safety without platform locks: all state lives in an immutable [Snapshot] published
 * through an atomic reference. Readers always see a consistent snapshot; writers use a
 * copy-on-write compare-and-set loop, so concurrent updates are never lost. The class is pure
 * Kotlin and works identically on Android and iOS.
 *
 * Lookups are keyed by a normalized form of the word: Devanagari is canonicalized and Latin text is
 * lower-cased (so `Addr` and `addr` are the same shortcut), while the original spelling is kept for
 * display.
 */
@OptIn(ExperimentalAtomicApi::class)
class UserLexiconOverlay(initial: Snapshot = Snapshot.EMPTY) {

    /** A word the user added. [localeTag] is a BCP-47 tag such as `ne` or `en`. */
    data class PersonalWord(val word: String, val frequency: Int = DEFAULT_PERSONAL_FREQUENCY, val localeTag: String = "ne")

    /** A text-expansion shortcut. */
    data class Shortcut(val shortcut: String, val expansion: String)

    /** A rejected auto-correction: the user typed [rawTyped] and undid [rejectedText] [count] times. */
    data class Rejection(val rawTyped: String, val rejectedText: String, val count: Int)

    /** A locally learned word transition: [nextWord] followed [previousWord] [count] times. */
    data class UserBigram(val previousWord: String, val nextWord: String, val count: Int)

    /** A locally learned word usage entry for bounded recency and frequency preference. */
    data class UserWordUsage(val word: String, val count: Int, val lastUsedSeq: Long)

    /** Immutable state of an overlay. All maps are keyed by [lookupKey]. */
    class Snapshot internal constructor(
        internal val words: Map<String, PersonalWord>,
        internal val shortcuts: Map<String, Shortcut>,
        internal val blocked: Map<String, String>,
        internal val rejections: Map<String, Rejection>,
        internal val bigrams: Map<String, UserBigram> = emptyMap(),
        internal val wordUsages: Map<String, UserWordUsage> = emptyMap(),
        internal val usageSeq: Long = 0L,
    ) {
        val personalWords: List<PersonalWord> get() = words.values.toList()
        val shortcutList: List<Shortcut> get() = shortcuts.values.toList()
        val blockedWords: Set<String> get() = blocked.values.toSet()
        val rejectionList: List<Rejection> get() = rejections.values.toList()
        val userBigramList: List<UserBigram> get() = bigrams.values.toList()
        val userWordUsageList: List<UserWordUsage> get() = wordUsages.values.toList()
        val isEmpty: Boolean
            get() = words.isEmpty() && shortcuts.isEmpty() && blocked.isEmpty() &&
                rejections.isEmpty() && bigrams.isEmpty() && wordUsages.isEmpty()

        /** Personal words sorted by lookup key, for prefix queries (built once per snapshot). */
        internal val sortedWordKeys: Array<String> by lazy { words.keys.toTypedArray().also { it.sort() } }

        /** Loose phonetic keys of personal Devanagari words, for Romanized matching. */
        internal val romanKeys: List<Pair<PersonalWord, String>> by lazy {
            words.values.filter { DevanagariUnicodeComposer.containsDevanagari(it.word) }.map {
                it to NepaliPhonetics.looseKey(NepaliPhonetics.romanize(it.word))
            }.filter { it.second.isNotEmpty() }
        }

        /** Learned user bigrams grouped by normalized previous-word key, built lazily per snapshot. */
        internal val bigramsByPrevious: Map<String, List<UserBigram>> by lazy {
            if (bigrams.isEmpty()) {
                emptyMap()
            } else {
                val grouped = HashMap<String, MutableList<UserBigram>>()
                for (b in bigrams.values) {
                    grouped.getOrPut(lookupKey(b.previousWord)) { ArrayList() }.add(b)
                }
                grouped
            }
        }

        internal fun copy(
            words: Map<String, PersonalWord> = this.words,
            shortcuts: Map<String, Shortcut> = this.shortcuts,
            blocked: Map<String, String> = this.blocked,
            rejections: Map<String, Rejection> = this.rejections,
            bigrams: Map<String, UserBigram> = this.bigrams,
            wordUsages: Map<String, UserWordUsage> = this.wordUsages,
            usageSeq: Long = this.usageSeq,
        ) = Snapshot(words, shortcuts, blocked, rejections, bigrams, wordUsages, usageSeq)

        companion object {
            val EMPTY: Snapshot = Snapshot(emptyMap(), emptyMap(), emptyMap(), emptyMap(), emptyMap(), emptyMap(), 0L)
        }
    }

    private val state = AtomicReference(initial)

    /** The current immutable state. */
    val snapshot: Snapshot get() = state.load()

    private inline fun update(transform: (Snapshot) -> Snapshot) {
        while (true) {
            val current = state.load()
            val next = transform(current)
            if (next === current || state.compareAndSet(current, next)) return
        }
    }

    // ---------------------------------------------------------------- personal words

    /** Adds (or updates) a personal word. Blank words are ignored. Adding a word unblocks it. */
    fun addWord(word: String, frequency: Int = DEFAULT_PERSONAL_FREQUENCY, localeTag: String = defaultLocaleFor(word)) {
        val display = canonical(word)
        if (display.isEmpty()) return
        val key = lookupKey(display)
        update { s ->
            s.copy(
                words = s.words + (key to PersonalWord(display, frequency.coerceIn(1, 1000), localeTag)),
                blocked = s.blocked - key,
            )
        }
    }

    fun removeWord(word: String) {
        val key = lookupKey(word)
        update { s -> if (key in s.words) s.copy(words = s.words - key) else s }
    }

    fun personalWord(word: String): PersonalWord? = snapshot.words[lookupKey(word)]

    fun isPersonalWord(word: String): Boolean = snapshot.words.containsKey(lookupKey(word))

    /** Personal words whose lookup key starts with [prefix], most frequent first. */
    fun personalWordsWithPrefix(prefix: String, localeTag: String? = null, limit: Int = Int.MAX_VALUE): List<PersonalWord> {
        val key = lookupKey(prefix)
        if (key.isEmpty() || limit <= 0) return emptyList()
        val s = snapshot
        val keys = s.sortedWordKeys
        val result = ArrayList<PersonalWord>()
        var i = lowerBound(keys, key)
        while (i < keys.size && keys[i].startsWith(key)) {
            val w = s.words.getValue(keys[i])
            if (localeTag == null || w.localeTag == localeTag) result.add(w)
            i++
        }
        result.sortWith(compareByDescending<PersonalWord> { it.frequency }.thenBy { it.word })
        return if (result.size > limit) result.subList(0, limit).toList() else result
    }

    /** Personal Devanagari words whose romanization phonetically matches the Latin [token]. */
    internal fun personalWordsMatchingRoman(token: String): List<Pair<PersonalWord, Double>> {
        val queryKeys = NepaliPhonetics.looseKeys(token.lowercase())
        if (queryKeys.isEmpty()) return emptyList()
        val result = ArrayList<Pair<PersonalWord, Double>>()
        for ((w, k) in snapshot.romanKeys) {
            var q = 0.0
            for (qk in queryKeys) {
                val sim = NepaliPhonetics.similarity(qk, k)
                if (sim > q) q = sim
            }
            if (q >= NepaliCoreLexicon.MIN_MATCH_QUALITY) result.add(w to q)
        }
        return result
    }

    // ---------------------------------------------------------------- shortcuts

    /** Adds a text-expansion shortcut; typing [shortcut] offers [expansion] as a suggestion. */
    fun addShortcut(shortcut: String, expansion: String) {
        val trigger = canonical(shortcut)
        if (trigger.isEmpty() || expansion.isEmpty()) return
        val key = lookupKey(trigger)
        update { s -> s.copy(shortcuts = s.shortcuts + (key to Shortcut(trigger, expansion))) }
    }

    fun removeShortcut(shortcut: String) {
        val key = lookupKey(shortcut)
        update { s -> if (key in s.shortcuts) s.copy(shortcuts = s.shortcuts - key) else s }
    }

    /** Expansion for the exact (case-insensitive, canonicalized) [shortcut], or `null`. */
    fun expansionFor(shortcut: String): String? = snapshot.shortcuts[lookupKey(shortcut)]?.expansion

    // ---------------------------------------------------------------- blocked words

    /** Blocks [word]: it will never be suggested. Blocking a personal word removes it. */
    fun blockWord(word: String) {
        val display = canonical(word)
        if (display.isEmpty()) return
        val key = lookupKey(display)
        update { s ->
            s.copy(
                blocked = s.blocked + (key to display),
                words = s.words - key,
                wordUsages = s.wordUsages - key,
            )
        }
    }

    fun unblockWord(word: String) {
        val key = lookupKey(word)
        update { s -> if (key in s.blocked) s.copy(blocked = s.blocked - key) else s }
    }

    fun isBlocked(word: String): Boolean = snapshot.blocked.containsKey(lookupKey(word))

    // ---------------------------------------------------------------- rejection learning

    /**
     * Records that the user undid the auto-correction of [rawTyped] into [rejectedText].
     *
     * When [isPrivateSession] is `true` this is strictly a no-op: nothing is stored and the overlay
     * is left untouched. Otherwise the rejection count is incremented and the correction is
     * suppressed from then on ([isCorrectionSuppressed]).
     *
     * @return `true` when the rejection was recorded.
     */
    fun recordRejection(rawTyped: String, rejectedText: String, isPrivateSession: Boolean): Boolean {
        if (isPrivateSession) return false
        val raw = canonical(rawTyped)
        val rejected = canonical(rejectedText)
        if (raw.isEmpty() || rejected.isEmpty() || lookupKey(raw) == lookupKey(rejected)) return false
        val key = rejectionKey(raw, rejected)
        update { s ->
            val old = s.rejections[key]
            s.copy(rejections = s.rejections + (key to Rejection(raw, rejected, (old?.count ?: 0) + 1)))
        }
        return true
    }

    fun rejectionCount(rawTyped: String, rejectedText: String): Int =
        snapshot.rejections[rejectionKey(rawTyped, rejectedText)]?.count ?: 0

    /** `true` when correcting [rawTyped] into [candidate] was rejected at least [REJECTION_SUPPRESS_THRESHOLD] times. */
    fun isCorrectionSuppressed(rawTyped: String, candidate: String): Boolean =
        rejectionCount(rawTyped, candidate) >= REJECTION_SUPPRESS_THRESHOLD

    fun clearRejections() {
        update { s -> if (s.rejections.isEmpty()) s else s.copy(rejections = emptyMap()) }
    }

    // ---------------------------------------------------------------- local user bigram learning

    /**
     * Records a locally committed `(previousWord, nextWord)` transition for contextual ranking and
     * next-word prediction.
     *
     * Strictly a no-op when [isPrivateSession] is `true`. Entries are bounded by LRU eviction to at
     * most [MAX_USER_BIGRAMS] (512) entries to keep memory usage tiny across Android and iOS.
     */
    fun recordCommittedBigram(
        previousWord: String,
        nextWord: String,
        isPrivateSession: Boolean = false,
    ) {
        if (isPrivateSession) return
        val prev = canonical(previousWord)
        val next = canonical(nextWord)
        if (prev.isEmpty() || next.isEmpty()) return
        val key = bigramKey(prev, next)
        update { s ->
            val old = s.bigrams[key]
            val nextCount = ((old?.count ?: 0) + 1).coerceAtMost(MAX_USER_BIGRAM_COUNT)
            val updated = LinkedHashMap<String, UserBigram>(minOf(s.bigrams.size + 1, MAX_USER_BIGRAMS + 1))
            for ((k, v) in s.bigrams) {
                if (k != key) updated[k] = v
            }
            updated[key] = UserBigram(prev, next, nextCount)
            while (updated.size > MAX_USER_BIGRAMS) {
                val oldestKey = updated.keys.first()
                updated.remove(oldestKey)
            }
            s.copy(bigrams = updated)
        }
    }

    /** Weight on the 1..100 scale for a user-learned transition, or `0` if unseen or blocked. */
    fun userBigramWeight(previousWord: String, nextWord: String): Int {
        val prev = canonical(previousWord)
        val next = canonical(nextWord)
        if (prev.isEmpty() || next.isEmpty()) return 0
        val s = snapshot
        if (s.blocked.containsKey(lookupKey(next))) return 0
        val entry = s.bigrams[bigramKey(prev, next)] ?: return 0
        return countToBigramWeight(entry.count)
    }

    /** User-learned words following [previousWord], strongest first (up to [limit]). */
    fun userNextWords(previousWord: String, limit: Int = 5): List<Pair<String, Int>> {
        if (limit <= 0) return emptyList()
        val prevKey = lookupKey(previousWord)
        if (prevKey.isEmpty()) return emptyList()
        val s = snapshot
        val entries = s.bigramsByPrevious[prevKey] ?: return emptyList()
        return entries
            .filter { !s.blocked.containsKey(lookupKey(it.nextWord)) }
            .map { it.nextWord to countToBigramWeight(it.count) }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
            .take(limit)
    }

    // ---------------------------------------------------------------- local user word usage history

    /**
     * Records a locally committed [word] for bounded frequency and recency preference.
     *
     * Strictly a no-op when [isPrivateSession] is `true`, or when [word] is blank or blocked.
     * Entries are bounded by LRU eviction to at most [MAX_USER_WORD_USAGE] (1024) entries.
     */
    fun recordCommittedWord(word: String, isPrivateSession: Boolean = false) {
        if (isPrivateSession) return
        val display = canonical(word)
        if (display.isEmpty()) return
        val key = lookupKey(display)
        update { s ->
            if (key in s.blocked) return@update s
            val old = s.wordUsages[key]
            val nextCount = ((old?.count ?: 0) + 1).coerceAtMost(MAX_USER_WORD_USAGE_COUNT)
            val nextSeq = s.usageSeq + 1L
            val updated = LinkedHashMap<String, UserWordUsage>(minOf(s.wordUsages.size + 1, MAX_USER_WORD_USAGE + 1))
            for ((k, v) in s.wordUsages) {
                if (k != key) updated[k] = v
            }
            updated[key] = UserWordUsage(display, nextCount, nextSeq)
            while (updated.size > MAX_USER_WORD_USAGE) {
                val oldestKey = updated.keys.first()
                updated.remove(oldestKey)
            }
            s.copy(wordUsages = updated, usageSeq = nextSeq)
        }
    }

    /**
     * Bounded local usage preference for [word] in `0.0..0.85`, smoothly combining frequency count
     * and recency. Returns `0.0` if [word] is unseen or blocked.
     */
    fun wordUsageBoost(word: String): Double {
        val key = lookupKey(word)
        if (key.isEmpty()) return 0.0
        val s = snapshot
        if (s.blocked.containsKey(key)) return 0.0
        val usage = s.wordUsages[key] ?: return 0.0
        if (usage.count <= 0) return 0.0
        val freqPart = 0.55 * (ln(1.0 + usage.count.toDouble()) / ln(33.0)).coerceIn(0.0, 1.0)
        val age = (s.usageSeq - usage.lastUsedSeq).coerceAtLeast(0L).toDouble()
        val recencyPart = 0.30 / (1.0 + age / 24.0)
        return (freqPart + recencyPart).coerceIn(0.0, MAX_WORD_USAGE_BOOST)
    }

    /**
     * Clears locally learned history (bigrams, word usage history, and correction rejections)
     * while keeping explicit user-added personal words, shortcuts, and blocked words intact.
     */
    fun clearLearnedHistory() {
        update { s ->
            if (s.bigrams.isEmpty() && s.wordUsages.isEmpty() && s.rejections.isEmpty()) {
                s
            } else {
                s.copy(
                    rejections = emptyMap(),
                    bigrams = emptyMap(),
                    wordUsages = emptyMap(),
                    usageSeq = 0L,
                )
            }
        }
    }

    /** Removes all personal data. */
    fun clear() {
        update { Snapshot.EMPTY }
    }

    // ---------------------------------------------------------------- import / export

    /**
     * Serializes the overlay as TSV (`#` header, one record per line). Tabs, newlines and
     * backslashes inside values are escaped as `\t`, `\n` and `\\`.
     * ```
     * word      <word>      <frequency>  <localeTag>
     * shortcut  <shortcut>  <expansion>
     * blocked   <word>
     * rejection <rawTyped>  <rejected>   <count>
     * ```
     */
    fun exportToTsv(): String {
        val s = snapshot
        val sb = StringBuilder()
        sb.append(TSV_HEADER).append('\n')
        for (w in s.words.values.sortedBy { it.word }) {
            sb.append(KIND_WORD).append('\t').append(escape(w.word)).append('\t').append(w.frequency)
                .append('\t').append(escape(w.localeTag)).append('\n')
        }
        for (sc in s.shortcuts.values.sortedBy { it.shortcut }) {
            sb.append(KIND_SHORTCUT).append('\t').append(escape(sc.shortcut)).append('\t').append(escape(sc.expansion)).append('\n')
        }
        for (b in s.blocked.values.sorted()) sb.append(KIND_BLOCKED).append('\t').append(escape(b)).append('\n')
        for (r in s.rejections.values.sortedWith(compareBy({ it.rawTyped }, { it.rejectedText }))) {
            sb.append(KIND_REJECTION).append('\t').append(escape(r.rawTyped)).append('\t').append(escape(r.rejectedText))
                .append('\t').append(r.count).append('\n')
        }
        for (b in s.bigrams.values.sortedWith(compareBy({ it.previousWord }, { it.nextWord }))) {
            sb.append(KIND_BIGRAM).append('\t').append(escape(b.previousWord)).append('\t').append(escape(b.nextWord))
                .append('\t').append(b.count).append('\n')
        }
        for (u in s.wordUsages.values.sortedWith(compareBy({ it.lastUsedSeq }, { it.word }))) {
            sb.append(KIND_USAGE).append('\t').append(escape(u.word)).append('\t').append(u.count)
                .append('\t').append(u.lastUsedSeq).append('\n')
        }
        return sb.toString()
    }

    /**
     * Imports records produced by [exportToTsv]. Lines that do not start with a record kind are read
     * as a plain user word list (`word` or `word<TAB>frequency`), so any word list can be imported.
     * Unknown or malformed lines are skipped. Existing data is kept unless [replace] is `true`.
     *
     * @return the number of records imported.
     */
    fun importFromTsv(tsv: String, replace: Boolean = false): Int {
        val words = LinkedHashMap<String, PersonalWord>()
        val shortcuts = LinkedHashMap<String, Shortcut>()
        val blocked = LinkedHashMap<String, String>()
        val rejections = LinkedHashMap<String, Rejection>()
        val bigrams = LinkedHashMap<String, UserBigram>()
        val usages = LinkedHashMap<String, UserWordUsage>()
        var imported = 0
        for (rawLine in tsv.lineSequence()) {
            val line = rawLine.removePrefix("\uFEFF").trimEnd('\r')
            if (line.isBlank() || line.trimStart().startsWith("#")) continue
            val cols = line.split('\t').map { unescape(it.trim()) }
            when (cols[0]) {
                KIND_WORD -> {
                    val w = canonical(cols.getOrNull(1).orEmpty())
                    if (w.isEmpty()) continue
                    val f = cols.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 1000) ?: DEFAULT_PERSONAL_FREQUENCY
                    val tag = cols.getOrNull(3)?.takeIf { it.isNotEmpty() } ?: defaultLocaleFor(w)
                    words[lookupKey(w)] = PersonalWord(w, f, tag)
                }
                KIND_SHORTCUT -> {
                    val sc = canonical(cols.getOrNull(1).orEmpty())
                    val exp = cols.getOrNull(2).orEmpty()
                    if (sc.isEmpty() || exp.isEmpty()) continue
                    shortcuts[lookupKey(sc)] = Shortcut(sc, exp)
                }
                KIND_BLOCKED -> {
                    val b = canonical(cols.getOrNull(1).orEmpty())
                    if (b.isEmpty()) continue
                    blocked[lookupKey(b)] = b
                }
                KIND_REJECTION -> {
                    val raw = canonical(cols.getOrNull(1).orEmpty())
                    val rej = canonical(cols.getOrNull(2).orEmpty())
                    val count = cols.getOrNull(3)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    if (raw.isEmpty() || rej.isEmpty()) continue
                    rejections[rejectionKey(raw, rej)] = Rejection(raw, rej, count)
                }
                KIND_BIGRAM -> {
                    val prev = canonical(cols.getOrNull(1).orEmpty())
                    val next = canonical(cols.getOrNull(2).orEmpty())
                    val count = cols.getOrNull(3)?.toIntOrNull()?.coerceIn(1, MAX_USER_BIGRAM_COUNT) ?: 1
                    if (prev.isEmpty() || next.isEmpty()) continue
                    bigrams[bigramKey(prev, next)] = UserBigram(prev, next, count)
                }
                KIND_USAGE -> {
                    val w = canonical(cols.getOrNull(1).orEmpty())
                    val count = cols.getOrNull(2)?.toIntOrNull()?.coerceIn(1, MAX_USER_WORD_USAGE_COUNT) ?: 1
                    val seq = cols.getOrNull(3)?.toLongOrNull()?.coerceAtLeast(1L) ?: 1L
                    if (w.isEmpty()) continue
                    usages[lookupKey(w)] = UserWordUsage(w, count, seq)
                }
                else -> {
                    val row = AksharDictionaryLoader.parseTsv(line).firstOrNull() ?: continue
                    words[lookupKey(row.word)] = PersonalWord(
                        row.word,
                        if (cols.size >= 2) row.frequency.coerceIn(1, 1000) else DEFAULT_PERSONAL_FREQUENCY,
                        defaultLocaleFor(row.word),
                    )
                }
            }
            imported++
        }
        update { s ->
            val baseWords = if (replace) emptyMap() else s.words
            val baseShortcuts = if (replace) emptyMap() else s.shortcuts
            val baseBlocked = if (replace) emptyMap() else s.blocked
            val baseRejections = if (replace) emptyMap() else s.rejections
            val baseBigrams = if (replace) emptyMap() else s.bigrams
            val baseUsages = if (replace) emptyMap() else s.wordUsages
            val baseSeq = if (replace) 0L else s.usageSeq
            val mergedBlocked = baseBlocked + blocked
            val mergedWords = LinkedHashMap(baseWords + words)
            for (k in mergedBlocked.keys) mergedWords.remove(k)
            val mergedBigrams = LinkedHashMap<String, UserBigram>(baseBigrams + bigrams)
            while (mergedBigrams.size > MAX_USER_BIGRAMS) {
                val oldestKey = mergedBigrams.keys.first()
                mergedBigrams.remove(oldestKey)
            }
            val mergedUsages = LinkedHashMap<String, UserWordUsage>(baseUsages + usages)
            for (k in mergedBlocked.keys) mergedUsages.remove(k)
            while (mergedUsages.size > MAX_USER_WORD_USAGE) {
                val oldestKey = mergedUsages.keys.first()
                mergedUsages.remove(oldestKey)
            }
            var maxSeq = baseSeq
            for (u in mergedUsages.values) {
                if (u.lastUsedSeq > maxSeq) maxSeq = u.lastUsedSeq
            }
            Snapshot(
                mergedWords,
                baseShortcuts + shortcuts,
                mergedBlocked,
                baseRejections + rejections,
                mergedBigrams,
                mergedUsages,
                maxSeq,
            )
        }
        return imported
    }

    companion object {
        const val DEFAULT_PERSONAL_FREQUENCY: Int = 400

        /** Number of rejections after which an auto-correction is no longer auto-applied. */
        const val REJECTION_SUPPRESS_THRESHOLD: Int = 1

        /** Maximum number of locally learned user bigrams kept in memory (LRU eviction). */
        const val MAX_USER_BIGRAMS: Int = 512

        /** Maximum number of locally tracked committed word usages kept in memory (LRU eviction). */
        const val MAX_USER_WORD_USAGE: Int = 1024

        const val TSV_HEADER: String = "# akshar-user-lexicon v1"

        private const val MAX_USER_BIGRAM_COUNT: Int = 10_000
        private const val MAX_USER_WORD_USAGE_COUNT: Int = 100_000
        private const val MAX_WORD_USAGE_BOOST: Double = 0.85

        private const val KIND_WORD = "word"
        private const val KIND_SHORTCUT = "shortcut"
        private const val KIND_BLOCKED = "blocked"
        private const val KIND_REJECTION = "rejection"
        private const val KIND_BIGRAM = "bigram"
        private const val KIND_USAGE = "usage"

        /** Canonical display form: trimmed, Devanagari normalized. */
        internal fun canonical(word: String): String =
            DevanagariUnicodeComposer.normalizeDevanagari(word.trim())

        /** Case-insensitive lookup key. */
        internal fun lookupKey(word: String): String = canonical(word).lowercase()

        private fun rejectionKey(raw: String, rejected: String): String = lookupKey(raw) + "\u0000" + lookupKey(rejected)

        private fun bigramKey(previous: String, next: String): String = lookupKey(previous) + "\u0000" + lookupKey(next)

        private fun countToBigramWeight(count: Int): Int = when {
            count <= 0 -> 0
            count == 1 -> 30
            count == 2 -> 50
            count == 3 -> 65
            count == 4 -> 75
            else -> minOf(100, 75 + (count - 4) * 5)
        }

        private fun defaultLocaleFor(word: String): String =
            if (DevanagariUnicodeComposer.containsDevanagari(word)) "ne" else "en"

        private fun escape(value: String): String {
            if (value.none { it == '\\' || it == '\t' || it == '\n' || it == '\r' }) return value
            val sb = StringBuilder(value.length + 8)
            for (c in value) {
                when (c) {
                    '\\' -> sb.append("\\\\")
                    '\t' -> sb.append("\\t")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    else -> sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun unescape(value: String): String {
            if ('\\' !in value) return value
            val sb = StringBuilder(value.length)
            var i = 0
            while (i < value.length) {
                val c = value[i]
                if (c == '\\' && i + 1 < value.length) {
                    when (value[i + 1]) {
                        't' -> sb.append('\t')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        '\\' -> sb.append('\\')
                        else -> sb.append(c).append(value[i + 1])
                    }
                    i += 2
                } else {
                    sb.append(c)
                    i++
                }
            }
            return sb.toString()
        }
    }
}
