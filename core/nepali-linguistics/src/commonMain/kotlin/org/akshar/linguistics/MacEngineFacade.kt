package org.akshar.linguistics

/** Narrow Swift-facing API. Never stores typed text or learns from it. */
class MacEngineFacade {
    private val engine = RomanizedNepaliTransliterator()

    fun candidates(romanizedWord: String, previousNepaliWord: String?, limit: Int): List<String> =
        engine.transliterate(
            romanizedWord = romanizedWord,
            previousNepaliWord = previousNepaliWord,
            maxCandidates = limit.coerceIn(1, 10),
        ).map { it.text }

    fun best(romanizedWord: String, previousNepaliWord: String?): String =
        candidates(romanizedWord, previousNepaliWord, 5).firstOrNull() ?: romanizedWord

    fun shouldBypass(romanizedWord: String): Boolean = engine.isBypassedToken(romanizedWord)
}
