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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NepaliMorphologyAndContextTest {

    private val lexicon = NepaliCoreLexicon.default()
    private val transliterator = RomanizedNepaliTransliterator(lexicon)
    private val generatorOnly = RomanizedNepaliTransliterator(NepaliCoreLexicon.fromText(""))
    private val predictor = NepaliWordPredictor(lexicon)
    private val autocorrect = NepaliAutocorrectEngine(lexicon)

    private fun top(
        word: String,
        previous: String? = null,
        overlay: UserLexiconOverlay? = null,
        previousPrevious: String? = null,
    ): TransliterationCandidate = transliterator.transliterate(
        romanizedWord = word,
        previousNepaliWord = previous,
        overlay = overlay,
        previousPreviousNepaliWord = previousPrevious,
    ).first()

    private fun texts(candidates: List<TransliterationCandidate>): List<String> = candidates.map { it.text }

    // ---------------------------------------------------------------------------------------------
    // 1. Nepali chat x -> छ and Sanskrit क्ष preservation

    @Test
    fun nepaliChatXFormsResolveToChha() {
        val cases = listOf(
            "xa" to "छ",
            "xaina" to "छैन",
            "hunxa" to "हुन्छ",
            "janxu" to "जान्छु",
            "garxu" to "गर्छु",
            "parxa" to "पर्छ",
            "lagxa" to "लाग्छ",
            "aauxa" to "आउँछ",
            "dinxa" to "दिन्छ",
            "milxa" to "मिल्छ",
            "bhanxu" to "भन्छु",
            "garxau" to "गर्छौ",
            "xito" to "छिटो",
            "sanxai" to "सञ्चै",
            "manxe" to "मान्छे",
            "paxi" to "पछि",
        )
        for ((latin, expected) in cases) {
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${texts(result)}")
            assertTrue(result.first().isAutoCommit, "$latin should auto-commit")
        }
    }

    @Test
    fun sanskritKshaFormsRemainPreserved() {
        val cases = listOf(
            "xetra" to "क्षेत्र",
            "xama" to "क्षमा",
            "laxmi" to "लक्ष्मी",
            "parikxa" to "परीक्षा",
            "sikxa" to "शिक्षा",
        )
        for ((latin, expected) in cases) {
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${texts(result)}")
        }
    }

    @Test
    fun commonChatVariationsResolveCleanly() {
        val cases = listOf(
            "chha" to "छ",
            "cha" to "छ",
            "xa" to "छ",
            "chhaina" to "छैन",
            "chaina" to "छैन",
            "xaina" to "छैन",
            "hunchha" to "हुन्छ",
            "huncha" to "हुन्छ",
            "hunxa" to "हुन्छ",
            "janchhu" to "जान्छु",
            "janchu" to "जान्छु",
            "janxu" to "जान्छु",
            "garchhu" to "गर्छु",
            "garchu" to "गर्छु",
            "garxu" to "गर्छु",
            "aauchha" to "आउँछ",
            "aaucha" to "आउँछ",
            "aauxa" to "आउँछ",
            "chito" to "छिटो",
            "chhito" to "छिटो",
            "xito" to "छिटो",
            "ramro" to "राम्रो",
            "raamro" to "राम्रो",
            "thikai" to "ठिकै",
            "thikhai" to "ठिकै",
            "sanchai" to "सञ्चै",
            "sanxai" to "सञ्चै",
            "kasto" to "कस्तो",
            "ksto" to "कस्तो",
            "hajur" to "हजुर",
            "hjur" to "हजुर",
            "namaste" to "नमस्ते",
            "namastey" to "नमस्ते",
            "nmste" to "नमस्ते",
            "dhanyabad" to "धन्यवाद",
            "dhanyawad" to "धन्यवाद",
            "dhanyavaad" to "धन्यवाद",
            "dhnybd" to "धन्यवाद",
            "tapai" to "तपाईं",
            "tapaai" to "तपाईं",
            "tapain" to "तपाईं",
            "huss" to "हस्",
            "hus" to "हस्",
            "gaun" to "गाउँ",
            "thaun" to "ठाउँ",
            "jaun" to "जाऊँ",
            "khaun" to "खाऊँ",
        )
        for ((latin, expected) in cases) {
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${texts(result)}")
        }
    }

    @Test
    fun latticeHandlesContextSensitiveXAndNepaliVowels() {
        assertEquals("छ", generatorOnly.transliterate("xa").first().text)
        assertEquals("छोरी", generatorOnly.transliterate("xori").first().text)
        assertEquals("छिमेकी", generatorOnly.transliterate("ximeki").first().text)
        assertTrue("छोरा" in texts(generatorOnly.transliterate("xora")).take(2))
        assertEquals("क्षेत्र", generatorOnly.transliterate("xetra").first().text)
        assertTrue("क्षमा" in texts(generatorOnly.transliterate("xama")).take(2))
        assertEquals("लक्ष्मी", generatorOnly.transliterate("laxmi").first().text)
        assertTrue("परिक्षा" in texts(generatorOnly.transliterate("parikxa")).take(2))

        assertTrue("गाउँ" in texts(generatorOnly.transliterate("gaun")).take(2))
        assertTrue("ठाउँ" in texts(generatorOnly.transliterate("thaun")).take(4))
        assertTrue("जाऊँ" in texts(generatorOnly.transliterate("jaun")).take(4))
        assertTrue("खाऊँ" in texts(generatorOnly.transliterate("khaun")).take(4))
        assertTrue("आउँछ" in texts(generatorOnly.transliterate("aauchha")).take(3))
        assertTrue("दुई" in texts(generatorOnly.transliterate("dui")).take(2))
        assertTrue("घिउ" in texts(generatorOnly.transliterate("ghiu")).take(2))
        assertTrue("गएँ" in texts(generatorOnly.transliterate("gaen")).take(2))
    }

    // ---------------------------------------------------------------------------------------------
    // 2. Nepali morphological decomposition and inflection validation

    @Test
    fun romanizedNominalAndVerbInflectionsDecomposeAccurately() {
        val cases = listOf(
            "kathmanduko" to "काठमाडौंको",
            "nepalbata" to "नेपालबाट",
            "sathiharulai" to "साथीहरूलाई",
            "pokharama" to "पोखरामा",
            "ramle" to "रामले",
            "garnuhos" to "गर्नुहोस्",
            "padhdai" to "पढ्दै",
            "khayeko" to "खाएको",
            "januhunxa" to "जानुहुन्छ",
            "khelnuhos" to "खेल्नुहोस्",
            "kheldai" to "खेल्दै",
            "khelera" to "खेलेर",
            "padhepaxi" to "पढेपछि",
            "lekhnuparxa" to "लेख्नुपर्छ",
            "pakaudai" to "पकाउँदै",
            "basxu" to "बस्छु",
        )
        for ((latin, expected) in cases) {
            val decomposed = NepaliMorphologyEngine.decomposeRomanizedInflection(latin, lexicon)
            assertTrue(decomposed.any { it.first == expected }, "$latin decomposed -> $decomposed")
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${texts(result)}")
        }
    }

    @Test
    fun devanagariInflectedWordsAreValidAndNeverFalselyAutocorrected() {
        val validInflected = listOf(
            "काठमाडौंको" to ("काठमाडौं" to "को"),
            "पोखराबाट" to ("पोखरा" to "बाट"),
            "नेपालमा" to ("नेपाल" to "मा"),
            "साथीहरूलाई" to ("साथी" to "हरूलाई"),
            "रामले" to ("राम" to "ले"),
            "खेल्नुहोस्" to ("खेल्" to "नुहोस्"),
            "पढ्दै" to ("पढ्" to "दै"),
            "खाएको" to ("खा" to "एको"),
        )
        for ((word, expectedSplit) in validInflected) {
            assertEquals(expectedSplit, NepaliMorphologyEngine.decomposeDevanagari(word, lexicon), word)
            assertTrue(NepaliMorphologyEngine.isValidInflectedDevanagari(word, lexicon), word)
            assertTrue(autocorrect.isValidWord(word), word)
            val suggested = autocorrect.suggest(word, conservativeAutocorrectOptIn = true)
            assertEquals(word, suggested.first().text, "$word -> ${texts(suggested)}")
            assertTrue(suggested.none { it.isAutoCommit }, "$word must never be auto-corrected")
        }

        // Personal proper nouns with vibhakti are also respected via overlay.
        val overlay = UserLexiconOverlay()
        overlay.addWord("सितौला")
        assertTrue(NepaliMorphologyEngine.isValidInflectedDevanagari("सितौलाको", lexicon, overlay))
        assertTrue(autocorrect.isValidWord("सितौलाको", overlay))
        assertTrue(autocorrect.suggest("सितौलाको", conservativeAutocorrectOptIn = true, overlay = overlay).none { it.isAutoCommit })

        // Misspellings are not validated as inflections.
        assertFalse(NepaliMorphologyEngine.isValidInflectedDevanagari("बिद्यार्थी", lexicon))
        assertNull(NepaliMorphologyEngine.decomposeDevanagari("बिद्यार्थी", lexicon))
        assertFalse(NepaliMorphologyEngine.isValidInflectedDevanagari("पानिमा", lexicon))
    }

    @Test
    fun verbParticiplesBeatShorterNominalPostpositionCollisions() {
        // Finite past forms like खाए, आए, गए, भए, गरे exist in the lexicon; participles ending in
        // -एको/-एका/-एकी/-एपछि/-एकाले must still decompose as verb inflections rather than
        // mis-splitting on the shorter nominal suffixes -को/-का/-की/-पछि/-ले.
        val cases = listOf(
            "खाएको" to ("खा" to "एको"),
            "खाएका" to ("खा" to "एका"),
            "खाएकी" to ("खा" to "एकी"),
            "खाएपछि" to ("खा" to "एपछि"),
            "खाएकाले" to ("खा" to "एकाले"),
            "आएको" to ("आ" to "एको"),
            "आएका" to ("आ" to "एका"),
            "गएको" to ("ग" to "एको"),
            "गएका" to ("ग" to "एका"),
            "भएको" to ("भ" to "एको"),
            "भएका" to ("भ" to "एका"),
            "भएपछि" to ("भ" to "एपछि"),
            "भएकाले" to ("भ" to "एकाले"),
            "गरेको" to ("गर्" to "एको"),
            "गरेका" to ("गर्" to "एका"),
            "गरेकी" to ("गर्" to "एकी"),
            "गरेपछि" to ("गर्" to "एपछि"),
            "गरेकाले" to ("गर्" to "एकाले"),
            "पढेको" to ("पढ्" to "एको"),
            "पढेपछि" to ("पढ्" to "एपछि"),
            // Genuine nominal postpositions (including longer postpositions and chained नै) stay intact.
            "नेपालभन्दा" to ("नेपाल" to "भन्दा"),
            "नेपालमानै" to ("नेपाल" to "मानै"),
            "पोखरामानै" to ("पोखरा" to "मानै"),
            "मान्छेको" to ("मान्छे" to "को"),
        )
        for ((word, expectedSplit) in cases) {
            assertEquals(expectedSplit, NepaliMorphologyEngine.decomposeDevanagari(word, lexicon), word)
            assertTrue(NepaliMorphologyEngine.isValidInflectedDevanagari(word, lexicon), word)
            assertTrue(autocorrect.isValidWord(word), word)
            assertTrue(
                autocorrect.suggest(word, conservativeAutocorrectOptIn = true).none { it.isAutoCommit },
                "$word must never be auto-corrected",
            )
        }
    }

    @Test
    fun autocorrectHandlesMissingViramaNasalAndVisualConjuncts() {
        assertEquals("नमस्ते", autocorrect.corrections("नमसते").first().word)
        assertEquals("काठमाडौं", autocorrect.corrections("काठमाडौ").first().word)
        assertEquals("ज्ञान", autocorrect.corrections("ग्यान").first().word)
        assertEquals("क्षेत्र", autocorrect.corrections("छेत्र").first().word)
        assertEquals("महत्त्व", autocorrect.corrections("महत्व").first().word)
        assertEquals("उद्देश्य", autocorrect.corrections("उदेश्य").first().word)
        assertEquals("द्वारा", autocorrect.corrections("दारा").first().word)
        assertEquals("विद्यार्थी", autocorrect.corrections("बिध्यार्थी").first().word)
        assertEquals("विज्ञान", autocorrect.corrections("बिग्यान").first().word)
        // Conservative gating still holds for missing anusvara.
        assertTrue(autocorrect.suggest("काठमाडौ", conservativeAutocorrectOptIn = true).none { it.isAutoCommit })
    }

    // ---------------------------------------------------------------------------------------------
    // 3. Contextual bigrams and trigrams

    @Test
    fun contextualBigramAndTrigramDisambiguation() {
        // पिउने पानी vs म पनि / तिमी पनि
        assertEquals("पानी", top("pani", previous = "पिउने").text)
        assertEquals("पनि", top("pani", previous = "म").text)
        assertEquals("पनि", top("pani", previous = "तिमी").text)

        // मेरो काम vs धेरै कम
        assertEquals("काम", top("kam", previous = "मेरो").text)
        assertEquals("कम", top("kam", previous = "धेरै").text)

        // Trigram boost: म + घर + janxu -> जान्छु
        val withTrigram = top("janxu", previous = "घर", previousPrevious = "म")
        val withBigramOnly = top("janxu", previous = "घर")
        assertEquals("जान्छु", withTrigram.text)
        assertTrue(withTrigram.confidence >= withBigramOnly.confidence)

        // Trigram-driven next-word prediction distinguishes subject agreement.
        assertTrue(lexicon.trigramCount >= 120, "trigramCount=${lexicon.trigramCount}")
        assertTrue(lexicon.trigramWeight("म", "घर", "जान्छु") > 0)
        assertEquals("जान्छु", predictor.predictNextWords("घर", previousPreviousNepaliWord = "म").first().text)
        assertEquals("जानुहुन्छ", predictor.predictNextWords("घर", previousPreviousNepaliWord = "तपाईं").first().text)
        assertEquals(
            "जानुहुन्छ",
            predictor.predictCompletions("जा", previousNepaliWord = "घर", previousPreviousNepaliWord = "तपाईं").first().text,
        )
        assertEquals("छैन", predictor.predictNextWords("थाहा", previousPreviousNepaliWord = "मलाई").first().text)

        // Custom lexicon fromText supports trigrams and merge preserves them.
        val custom = NepaliCoreLexicon.fromText(
            entriesText = "म 900 ma\nघर 900 ghar\nजान्छु 800 janchhu",
            bigramsText = "घर जान्छु 80",
            trigramsText = "म घर जान्छु 95",
        )
        assertEquals(1, custom.trigramCount)
        assertEquals(95, custom.trigramWeight("म", "घर", "जान्छु"))
        assertEquals("जान्छु", custom.nextWordsForContext("म", "घर").first().first)
        val merged = AksharDictionaryLoader.mergeIntoNepaliLexicon(custom, listOf(DictionaryRow("पोखरा", 500)))
        assertEquals(1, merged.trigramCount)
        assertEquals(95, merged.trigramWeight("म", "घर", "जान्छु"))
    }

    @Test
    fun autocorrectSuggestUsesTrigramContext() {
        val suggested = autocorrect.suggest("पानि", previousWord = "पिउने", previousPreviousWord = "म")
        assertEquals("पानी", suggested.first().text)
    }

    // ---------------------------------------------------------------------------------------------
    // 4. Local user bigram learning and private-session isolation

    @Test
    fun userBigramLearningBoostsPredictionAndRespectsPrivateSessions() {
        val overlay = UserLexiconOverlay()

        // Private session: strictly no-op.
        val beforePrivate = overlay.snapshot
        overlay.recordCommittedBigram("विशेष", "पोखरा", isPrivateSession = true)
        overlay.recordCommittedBigram("मेरो", "पोखरा", isPrivateSession = true)
        assertSame(beforePrivate, overlay.snapshot)
        assertEquals(0, overlay.userBigramWeight("विशेष", "पोखरा"))
        assertTrue(overlay.userNextWords("विशेष").isEmpty())

        // Normal session: learns locally and boosts predictor + transliterator.
        overlay.recordCommittedBigram("विशेष", "पोखरा", isPrivateSession = false)
        overlay.recordCommittedBigram("विशेष", "पोखरा", isPrivateSession = false)
        assertTrue(overlay.userBigramWeight("विशेष", "पोखरा") >= 50)
        assertEquals("पोखरा", overlay.userNextWords("विशेष").first().first)
        assertEquals("पोखरा", predictor.predictNextWords("विशेष", overlay = overlay).first().text)
        assertEquals("पोखरा", predictor.predictCompletions("पो", previousNepaliWord = "विशेष", overlay = overlay).first().text)

        // User bigram disambiguates transliteration too (e.g. रातो + pani -> पानी).
        repeat(4) { overlay.recordCommittedBigram("रातो", "पानी", isPrivateSession = false) }
        assertEquals("पानी", top("pani", previous = "रातो", overlay = overlay).text)

        // Export / import round-trip preserves learned bigrams.
        val tsv = overlay.exportToTsv()
        val restored = UserLexiconOverlay()
        assertTrue(restored.importFromTsv(tsv) >= 2)
        assertEquals(overlay.userBigramWeight("विशेष", "पोखरा"), restored.userBigramWeight("विशेष", "पोखरा"))

        // Blocking hides a word from user bigram queries.
        overlay.blockWord("पोखरा")
        assertEquals(0, overlay.userBigramWeight("विशेष", "पोखरा"))
        assertTrue(overlay.userNextWords("विशेष").none { it.first == "पोखरा" })

        // clear() wipes all learned bigrams.
        overlay.clear()
        assertTrue(overlay.snapshot.isEmpty)
        assertEquals(0, overlay.userBigramWeight("रातो", "पानी"))
    }

    @Test
    fun userBigramStoreEnforcesLruCapOf512() {
        val overlay = UserLexiconOverlay()
        for (i in 0 until 600) {
            overlay.recordCommittedBigram("शब्द$i", "उत्तर$i", isPrivateSession = false)
        }
        assertEquals(UserLexiconOverlay.MAX_USER_BIGRAMS, overlay.snapshot.userBigramList.size)
        // Oldest entries were evicted, newest retained.
        assertEquals(0, overlay.userBigramWeight("शब्द0", "उत्तर0"))
        assertTrue(overlay.userBigramWeight("शब्द599", "उत्तर599") > 0)

        // Touching the oldest remaining entry (शब्द88) refreshes it so it survives the next eviction.
        assertTrue(overlay.userBigramWeight("शब्द88", "उत्तर88") > 0)
        overlay.recordCommittedBigram("शब्द88", "उत्तर88", isPrivateSession = false)
        overlay.recordCommittedBigram("नयाँशब्द", "नयाँउत्तर", isPrivateSession = false)
        assertEquals(UserLexiconOverlay.MAX_USER_BIGRAMS, overlay.snapshot.userBigramList.size)
        assertTrue(overlay.userBigramWeight("शब्द88", "उत्तर88") > 0)
        assertEquals(0, overlay.userBigramWeight("शब्द89", "उत्तर89"))
    }

    // ---------------------------------------------------------------------------------------------
    // 5. Mixed Nepali-English code-switching and short-token guard

    @Test
    fun everydayWorkplaceTechEnglishPreservedWithoutHijackingCoreNepali() {
        val englishWords = listOf(
            "office", "meeting", "email", "message", "update", "install", "download", "server",
            "battery", "charge", "wifi", "internet", "ticket", "hotel", "bill", "rent", "salary",
            "client", "report", "doctor", "hospital", "college", "school", "bank", "bus", "photo",
            "video", "link", "number", "password", "login", "account", "project", "code", "bug",
            "test", "version", "app", "phone", "call", "time", "ok", "hi", "ai", "ui", "id", "tv",
            "mb", "gb", "km", "pm", "am",
        )
        for (w in englishWords) {
            val result = transliterator.transliterate(w)
            assertEquals(w, result.first().text, "$w -> ${texts(result)}")
            assertTrue(result.first().isVerbatim, "$w should be verbatim")
            assertTrue(result.none { it.isAutoCommit }, "$w must not auto-commit")
        }

        val coreNepali = listOf(
            "ma" to "म",
            "na" to "न",
            "ta" to "त",
            "la" to "ल",
            "ni" to "नि",
            "ho" to "हो",
            "ko" to "को",
            "le" to "ले",
            "ra" to "र",
            "xa" to "छ",
            "cha" to "छ",
            "ram" to "राम",
            "man" to "मन",
            "din" to "दिन",
            "kam" to "काम",
            "pani" to "पनि",
            "ghar" to "घर",
            "bato" to "बाटो",
            "sathi" to "साथी",
        )
        for ((latin, expected) in coreNepali) {
            val result = transliterator.transliterate(latin)
            assertEquals(expected, result.first().text, "$latin -> ${texts(result)}")
            assertFalse(result.first().isVerbatim, "$latin must not be hijacked by English")
            assertTrue(result.first().isAutoCommit, "$latin should auto-commit")
        }
    }

    @Test
    fun mixedSentenceAndBypassedTokensWorkEndToEnd() {
        val tokens = listOf("aaja", "meeting", "ra", "email", "check", "garera", "ghar", "janxu")
        var prevPrev: String? = null
        var prev: String? = null
        val committed = tokens.map { token ->
            val result = transliterator.transliterate(
                romanizedWord = token,
                previousNepaliWord = prev,
                previousPreviousNepaliWord = prevPrev,
            )
            val chosen = result.firstOrNull { it.isAutoCommit } ?: result.first()
            if (!chosen.isVerbatim) {
                prevPrev = prev
                prev = chosen.text
            }
            chosen.text
        }
        assertEquals("आज meeting र email check गरेर घर जान्छु", committed.joinToString(" "))

        for (bypassed in listOf("https://akshar.org", "user@example.com", "@akshar", "camelCase", "snake_case")) {
            val res = transliterator.transliterate(bypassed)
            assertNotNull(res.singleOrNull())
            assertEquals(bypassed, res.single().text)
            assertTrue(res.single().isVerbatim)
            assertFalse(res.single().isAutoCommit)
        }
    }
}
