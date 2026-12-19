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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RealWorldLinguisticImprovementsTest {

    private val lexicon = NepaliCoreLexicon.default()
    private val transliterator = RomanizedNepaliTransliterator(lexicon)
    private val autocorrect = NepaliAutocorrectEngine(lexicon)
    private val predictor = NepaliWordPredictor(lexicon)

    @Test
    fun fineGrainedPhoneticFidelityPrefersAspirationGeminateAndGlideMatches() {
        assertTrue(NepaliPhonetics.phoneticFidelity("bujhe", "बुझे") > NepaliPhonetics.phoneticFidelity("bujhe", "भुजे"))
        assertTrue(NepaliPhonetics.phoneticFidelity("pathau", "पठाऊ") > NepaliPhonetics.phoneticFidelity("pathau", "पटाउ"))
        assertTrue(NepaliPhonetics.phoneticFidelity("baki", "बाँकी") > NepaliPhonetics.phoneticFidelity("baki", "भाकि"))
        assertTrue(NepaliPhonetics.phoneticFidelity("khatra", "खतरा") > NepaliPhonetics.phoneticFidelity("khatra", "कत्रा"))
        assertTrue(NepaliPhonetics.phoneticFidelity("vanna", "भन्न") > NepaliPhonetics.phoneticFidelity("vanna", "वन"))
        assertTrue(NepaliPhonetics.phoneticFidelity("vayena", "भएन") > NepaliPhonetics.phoneticFidelity("vayena", "भनेन"))
        assertTrue(NepaliPhonetics.phoneticFidelity("shivaratri", "शिवरात्रि") > NepaliPhonetics.phoneticFidelity("shivaratri", "शुभरात्रि"))

        // Verify end-to-end transliteration with competing binary-style entries.
        val rows = listOf(
            DictionaryRow("भुजे", 152),
            DictionaryRow("पटाउ", 152),
            DictionaryRow("भाकि", 152),
            DictionaryRow("कत्रा", 164),
            DictionaryRow("भनेन", 152),
            DictionaryRow("जडाइ", 144),
            DictionaryRow("डाना", 152),
            DictionaryRow("दान", 152),
            DictionaryRow("पट", 152),
        )
        val binary = AksharBinaryLexicon.encode(rows)
        val merged = AksharDictionaryLoader.loadNepaliBinaryLexicon(binary, base = lexicon)
        val trans = RomanizedNepaliTransliterator(merged)

        assertEquals("भन्न", trans.transliterate("vanna").first().text)
        assertEquals("भएन", trans.transliterate("vayena").first().text)
        assertEquals("खतरा", trans.transliterate("khatra").first().text)
        assertEquals("पठाऊ", trans.transliterate("pathau").first().text)
        assertEquals("बाँकी", trans.transliterate("baki").first().text)
        assertEquals("जाँदै", trans.transliterate("jaadai").first().text)
        assertEquals("शिवरात्रि", trans.transliterate("shivaratri").first().text)
        assertEquals("दान", trans.transliterate("dan").first().text)
        assertEquals("पात", trans.transliterate("pat").first().text)
        val bujheTop = trans.transliterate("bujhe").first().text
        assertTrue(bujheTop == "बुझेँ" || bujheTop == "बुझे", "bujhe -> $bujheTop")
    }

    @Test
    fun danglingBoundVerbStemsDoNotOutrankStandaloneWords() {
        val rows = listOf(
            DictionaryRow("मर्", 108),
            DictionaryRow("मार", 152),
            DictionaryRow("पर्", 108),
            DictionaryRow("पार", 152),
            DictionaryRow("जम्", 108),
            DictionaryRow("जाम", 152),
        )
        val binary = AksharBinaryLexicon.encode(rows)
        val merged = AksharDictionaryLoader.loadNepaliBinaryLexicon(binary, base = lexicon)
        val trans = RomanizedNepaliTransliterator(merged)

        assertEquals("मार", trans.transliterate("mar").first().text)
        assertEquals("पार", trans.transliterate("par").first().text)
        assertEquals("जाम", trans.transliterate("jam").first().text)

        // Legitimate Nepali virama-final closed-class words stay intact.
        assertEquals("छन्", trans.transliterate("chhan").first().text)
        assertEquals("हुन्", trans.transliterate("hun").first().text)
        assertEquals("हस्", trans.transliterate("huss").first().text)
        assertEquals("गर्नुहोस्", trans.transliterate("garnuhos").first().text)
    }

    @Test
    fun contextAwarePostpositionMaDisambiguation() {
        // Standalone and clause-introducing contexts preserve pronoun म.
        assertEquals("म", transliterator.transliterate("ma").first().text)
        assertEquals("म", transliterator.transliterate("ma", previousNepaliWord = "आज").first().text)
        assertEquals("म", transliterator.transliterate("ma", previousNepaliWord = "तर").first().text)
        assertEquals("म", transliterator.transliterate("ma", previousNepaliWord = "अनि").first().text)
        assertEquals("म", transliterator.transliterate("ma", previousNepaliWord = "सञ्चै").first().text)

        // Nominal heads (Devanagari nouns/places and Latin English nouns) favour postposition मा.
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "चितवन").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "खाजा").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "पोखरा").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "college").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "hospital").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "whatsapp").first().text)
        assertEquals("मा", transliterator.transliterate("ma", previousNepaliWord = "github").first().text)
    }

    @Test
    fun compoundAspectBenefactiveHortativeAndLoanwordMorphology() {
        val cases = listOf(
            "khairaheko" to "खाइरहेको",
            "gariraheko" to "गरिरहेको",
            "pariraheko" to "परिरहेको",
            "pathaideu" to "पठाइदेऊ",
            "garideu" to "गरिदेऊ",
            "bhetamla" to "भेटौंला",
            "garamla" to "गरौंला",
            "schoolbata" to "स्कुलबाट",
            "officema" to "अफिसमा",
            "collegeko" to "कलेजको",
        )
        for ((latin, expected) in cases) {
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${result.map { it.text }}")
            assertTrue(NepaliMorphologyEngine.isValidInflectedDevanagari(expected, lexicon), expected)
        }

        // Standalone English loanwords remain verbatim Latin (never hijacked by nominal stem map).
        for (standalone in listOf("school", "office", "college", "hospital")) {
            val res = transliterator.transliterate(standalone)
            assertEquals(standalone, res.first().text)
            assertTrue(res.first().isVerbatim)
        }
    }

    @Test
    fun expandedCodeSwitchWordsAndShortTokenEnglishEngineGuard() {
        val enEngine = EnglishWordEngine.fromTsv("dan\t500\nreschedule\t400\nscreenshot\t400\n")
        val rows = listOf(DictionaryRow("दान", 200))
        val merged = AksharDictionaryLoader.loadNepaliBinaryLexicon(AksharBinaryLexicon.encode(rows), base = lexicon)
        val trans = RomanizedNepaliTransliterator(lexicon = merged, englishEngine = enEngine)

        for (word in listOf("reschedule", "screenshot", "location", "submit", "push", "taxi", "pdf", "github")) {
            val res = trans.transliterate(word)
            assertEquals(word, res.first().text, "$word -> ${res.map { it.text }}")
            assertTrue(res.first().isVerbatim)
            assertTrue(res.none { it.isAutoCommit })
        }

        // Short 3-letter English dictionary name "dan" must not hijack valid Nepali word दान.
        val danRes = trans.transliterate("dan")
        assertEquals("दान", danRes.first().text, "dan -> ${danRes.map { it.text }}")
        assertFalse(danRes.first().isVerbatim)
    }

    @Test
    fun homorganicHalfNasalAutocorrectPreservesZeroFalseAutocorrection() {
        val extraRows = listOf(
            DictionaryRow("आन्दोलन", 450),
            DictionaryRow("सम्पर्क", 400),
            DictionaryRow("मन्दिर", 500),
            DictionaryRow("सन्देश", 400),
        )
        val merged = AksharDictionaryLoader.loadNepaliBinaryLexicon(
            AksharBinaryLexicon.encode(extraRows),
            base = lexicon,
        )
        val engine = NepaliAutocorrectEngine(merged)

        assertEquals("सम्पर्क", engine.corrections("सपर्क").first().word)
        assertEquals("आन्दोलन", engine.corrections("आदोलन").first().word)
        assertEquals("मन्दिर", engine.corrections("मदिर").first().word)
        assertEquals("सन्देश", engine.corrections("सदेश").first().word)

        // Valid inflected and compound words must remain untouched (0% FAR).
        for (valid in listOf("साथीहरूसँग", "विद्यालयमा", "गाउँबाट", "खाइरहेको", "परिरहेको", "पठाइदेऊ")) {
            assertTrue(engine.isValidWord(valid), valid)
            val suggested = engine.suggest(valid, conservativeAutocorrectOptIn = true)
            assertEquals(valid, suggested.first().text, "$valid -> ${suggested.map { it.text }}")
            assertTrue(suggested.none { it.isAutoCommit }, "$valid must never be auto-corrected")
        }
    }

    @Test
    fun participleAuxiliaryGrammaticalBackoffInWordPredictor() {
        for (participle in listOf("परिरहेको", "गरिरहेको", "खाइरहेको")) {
            val next = predictor.predictNextWords(participle, maxCandidates = 5).map { it.text }
            assertTrue(next.isNotEmpty(), "Expected auxiliary predictions after $participle")
            assertEquals("छ", next.first(), "$participle -> $next")
            assertTrue("थियो" in next, "$participle -> $next")
        }

        // Non-participle unknown words still return empty predictions.
        assertTrue(predictor.predictNextWords("अज्ञात").isEmpty())
    }
}
