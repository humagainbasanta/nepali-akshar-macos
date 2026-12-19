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
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RomanizedNepaliTransliteratorTest {

    private val transliterator = RomanizedNepaliTransliterator()
    private val generatorOnly = RomanizedNepaliTransliterator(NepaliCoreLexicon.fromText(""))
    private val predictor = NepaliWordPredictor()

    private fun top(word: String, previous: String? = null): TransliterationCandidate =
        transliterator.transliterate(word, previous).first()

    private fun texts(candidates: List<TransliterationCandidate>): List<String> = candidates.map { it.text }

    private fun assertWellFormed(candidates: List<TransliterationCandidate>, max: Int = 5) {
        assertTrue(candidates.isNotEmpty())
        assertTrue(candidates.size <= max)
        assertTrue(candidates.count { it.isAutoCommit } <= 1)
        assertEquals(candidates.size, candidates.map { it.text }.distinct().size, "no duplicates in ${texts(candidates)}")
        for (c in candidates) assertTrue(c.confidence in 0.0..1.0)
        for (i in 1 until candidates.size) {
            if (!candidates[i].isVerbatim && !candidates[i - 1].isVerbatim) {
                assertTrue(candidates[i - 1].confidence >= candidates[i].confidence, "sorted: ${texts(candidates)}")
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Benchmarks

    @Test
    fun benchmarkTargets() {
        val expected = listOf(
            "namaste" to "नमस्ते",
            "nepal" to "नेपाल",
            "mero" to "मेरो",
            "naam" to "नाम",
            "tapai" to "तपाईं",
            "tapain" to "तपाईं",
            "sahitya" to "साहित्य",
            "shiksha" to "शिक्षा",
            "karyakram" to "कार्यक्रम",
            "swatantrata" to "स्वतन्त्रता",
            "kathmandu" to "काठमाडौं",
            "ma" to "म",
            "ghar" to "घर",
            "janchhu" to "जान्छु",
        )
        for ((latin, deva) in expected) {
            val result = transliterator.transliterate(latin)
            assertWellFormed(result)
            val first = result.first()
            assertEquals(deva, first.text, "$latin -> ${texts(result)}")
            assertTrue(first.isAutoCommit, "$latin should auto-commit")
            assertFalse(first.isVerbatim)
            assertTrue(result.any { it.isVerbatim && it.text == latin }, "verbatim offered for $latin")
            assertTrue(result.last().isVerbatim)
        }
    }

    @Test
    fun capitalisedAndChatSpellings() {
        assertEquals("नेपाल", top("Nepal").text)
        assertEquals("Nepal", transliterator.transliterate("Nepal").last().text)
        assertEquals("छ", top("xa").text)
        assertEquals("छ", top("cha").text)
        assertEquals("के", top("k").text)
        assertEquals("धन्यवाद", top("dhanyabad").text)
        assertEquals("धन्यवाद", top("dhanyawad").text)
        assertEquals("राम्रो", top("ramro").text)
        assertEquals("गर्छु", top("garchu").text)
        assertEquals("आउँछु", top("aauchu").text)
        assertEquals("हुनुहुन्छ", top("hunuhunchha").text)
        assertEquals("गर्नुहोस्", top("garnuhos").text)
        assertEquals("गर्नुपर्छ", top("garnuparchha").text)
        assertEquals("गरिदिनु", top("garidinu").text)
        assertEquals("थियो", top("thiyo").text)
        assertEquals("छन्", top("chhan").text)
    }

    // ---------------------------------------------------------------------------------------------
    // Unseen words and the phonetic lattice

    @Test
    fun placesAndCompoundWords() {
        val expected = listOf(
            "bhanjyang" to "भन्ज्याङ",
            "pokhara" to "पोखरा",
            "sagarmatha" to "सगरमाथा",
            "pustakalaya" to "पुस्तकालय",
            "karkhana" to "कारखाना",
            "pathshala" to "पाठशाला",
            "himalaya" to "हिमालय",
            "biratnagar" to "विराटनगर",
            "lumbini" to "लुम्बिनी",
            "dhankuta" to "धनकुटा",
        )
        for ((latin, deva) in expected) {
            assertEquals(deva, top(latin).text, "$latin -> ${texts(transliterator.transliterate(latin))}")
        }
    }

    @Test
    fun phoneticLatticeHandlesWordsWithoutLexicon() {
        val expectedTop = listOf(
            "kalam" to "कलम",
            "ghar" to "घर",
            "namaste" to "नमस्ते",
            "pustak" to "पुस्तक",
            "sundar" to "सुन्दर",
        )
        for ((latin, deva) in expectedTop) {
            val result = generatorOnly.transliterate(latin)
            assertWellFormed(result)
            assertEquals(deva, result.first().text, "$latin -> ${texts(result)}")
            assertTrue(result.first().isAutoCommit)
        }
        val expectedInTop4 = listOf(
            "pokhara" to "पोखरा",
            "kitab" to "किताब",
            "bhanjyang" to "भन्ज्याङ",
            "lumbini" to "लुम्बिनी",
            "shree" to "श्री",
            "gyan" to "ज्ञान",
            "ganga" to "गङ्गा",
        )
        for ((latin, deva) in expectedInTop4) {
            val result = generatorOnly.transliterate(latin)
            assertTrue(deva in texts(result).take(4), "$latin -> ${texts(result)}")
        }
        // Vocalic r after a consonant: C + "ri" may be C + ृ.
        for ((latin, prefix) in listOf("krishi" to "कृ", "drishti" to "दृ", "mrityu" to "मृ", "griha" to "गृ")) {
            val result = generatorOnly.transliterate(latin)
            assertTrue(texts(result).take(2).any { it.startsWith(prefix) }, "$latin -> ${texts(result)}")
        }
        assertEquals("कृषि", top("krishi").text)
        assertEquals("दृष्टि", top("drishti").text)
    }

    @Test
    fun generatedCandidatesAreCanonicalDevanagari() {
        for (latin in listOf("ksha", "shrestha", "chhito", "xyz", "trishuli", "angreji", "bimal")) {
            for (c in generatorOnly.transliterate(latin).filterNot { it.isVerbatim }) {
                assertTrue(c.text.all { DevanagariScript.isDevanagari(it) }, "${c.text} for $latin")
                assertEquals(c.text, DevanagariUnicodeComposer.normalizeDevanagari(c.text))
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Code-switching and bypass

    @Test
    fun englishWordsWithoutNepaliMatchStayVerbatimFirst() {
        for (word in listOf("office", "meeting", "email", "document", "website", "update", "phone", "message",
            "school", "college", "computer", "internet", "app", "link", "video", "photo", "file", "ok", "okay",
            "thanks", "sorry", "please", "hello", "hi", "bye", "yes", "no", "good", "nice", "bro", "sir", "madam",
            "check", "send", "call", "time", "date", "project", "code", "server", "online", "offline")
        ) {
            val result = transliterator.transliterate(word)
            assertWellFormed(result)
            assertEquals(word, result.first().text, "$word -> ${texts(result)}")
            assertTrue(result.first().isVerbatim)
            assertTrue(result.none { it.isAutoCommit }, "$word must not auto-commit")
        }
        assertEquals("Office", transliterator.transliterate("Office").first().text)
    }

    @Test
    fun mixedNepaliEnglishSentence() {
        val tokens = listOf("aaja", "office", "jaana", "ali", "dhila", "hunchha")
        var previous: String? = null
        val committed = tokens.map { token ->
            val result = transliterator.transliterate(token, previous)
            val choice = result.firstOrNull { it.isAutoCommit } ?: result.first()
            if (!choice.isVerbatim) previous = choice.text
            choice.text
        }
        assertEquals("आज office जान अलि ढिला हुन्छ", committed.joinToString(" "))
    }

    @Test
    fun bypassedTokensAreReturnedVerbatim() {
        val bypassed = listOf(
            "https://example.com/path?q=1", "http://akshar.org", "www.google.com", "example.com.np",
            "someone@example.com", "user.name+tag@mail.co", "@akshar_np", "@ram", "#nepal", "#NepaliKeyboard",
            "2081", "3.14", "v1.2.3", "1.0.0-beta", "10:30", "snake_case_name", "camelCase", "getText",
            "iPhone", "abc123", "नमस्ते", "hello!", "don't",
        )
        for (token in bypassed) {
            assertTrue(transliterator.isBypassedToken(token), token)
            val result = transliterator.transliterate(token)
            assertEquals(listOf(TransliterationCandidate(token, 1.0, isAutoCommit = false, isVerbatim = true)), result, token)
        }
        for (token in listOf("namaste", "Nepal", "NEPAL", "ghar", "office", "kathmandu")) {
            assertFalse(transliterator.isBypassedToken(token), token)
        }
        assertTrue(transliterator.isBypassedToken(""))
        assertTrue(transliterator.transliterate("   ").isEmpty())
    }

    @Test
    fun candidateLimitsAreRespected() {
        assertTrue(transliterator.transliterate("namaste", maxCandidates = 0).isEmpty())
        val one = transliterator.transliterate("namaste", maxCandidates = 1)
        assertEquals(listOf("नमस्ते"), texts(one))
        val two = transliterator.transliterate("namaste", maxCandidates = 2)
        assertEquals(listOf("नमस्ते", "namaste"), texts(two))
        val eight = transliterator.transliterate("ram", maxCandidates = 8)
        assertWellFormed(eight, 8)
        assertTrue(eight.last().isVerbatim)
    }

    // ---------------------------------------------------------------------------------------------
    // Context

    @Test
    fun bigramContextBoostsLikelyWords() {
        assertEquals("नाम", top("naam", "मेरो").text)
        val withContext = transliterator.transliterate("naam", "मेरो").first().confidence
        val withoutContext = transliterator.transliterate("naam").first().confidence
        assertTrue(withContext >= withoutContext)

        assertEquals("जान्छु", top("janchhu", "घर").text)
        assertTrue(top("janchhu", "घर").confidence >= top("janchhu").confidence)
        assertEquals("घर", top("ghar", "म").text)
    }

    // ---------------------------------------------------------------------------------------------
    // Devanagari prediction

    @Test
    fun devanagariPrefixCompletions() {
        val nam = predictor.predictCompletions("नम")
        assertTrue("नमस्ते" in texts(nam), texts(nam).toString())
        assertTrue("नमस्कार" in texts(nam), texts(nam).toString())
        assertTrue(nam.none { it.isAutoCommit })
        assertTrue(nam.all { it.text.startsWith("नम") })

        val ne = predictor.predictCompletions("नेपा", maxCandidates = 3)
        assertTrue(ne.size <= 3)
        assertTrue("नेपाल" in texts(ne) && "नेपाली" in texts(ne), texts(ne).toString())

        val gar = predictor.predictCompletions("गर्न")
        assertTrue(gar.isNotEmpty() && gar.all { it.text.startsWith("गर्न") && !it.isAutoCommit })

        assertTrue(predictor.predictCompletions("xyz").isEmpty())
        assertTrue(predictor.predictCompletions("नम", maxCandidates = 0).isEmpty())
    }

    @Test
    fun completionsUseContext() {
        val result = predictor.predictCompletions("न", previousNepaliWord = "मेरो")
        assertEquals("नाम", result.first().text)
        assertFalse(result.first().isAutoCommit)
        val blank = predictor.predictCompletions("", previousNepaliWord = "मेरो")
        assertEquals("नाम", blank.first().text)
        assertTrue(predictor.predictCompletions("").isEmpty())
    }

    @Test
    fun nextWordPrediction() {
        val afterMero = predictor.predictNextWords("मेरो")
        assertEquals("नाम", afterMero.first().text)
        assertTrue(listOf("नाम", "देश", "घर").all { it in texts(afterMero) }, texts(afterMero).toString())
        assertTrue(afterMero.none { it.isAutoCommit })
        assertTrue(afterMero.sumOf { it.confidence } <= 1.0 + 1e-9)

        assertTrue("जान्छु" in texts(predictor.predictNextWords("घर")))
        assertTrue("जान्छु" in texts(predictor.predictNextWords("म")))
        assertEquals("छ", predictor.predictNextWords("के").first().text)
        assertEquals(2, predictor.predictNextWords("मेरो", maxCandidates = 2).size)
        assertTrue(predictor.predictNextWords("अज्ञात").isEmpty())
        assertTrue(predictor.predictNextWords("  ").isEmpty())
    }

    // ---------------------------------------------------------------------------------------------
    // Lexicon

    @Test
    fun builtInLexiconIsSizedCanonicalAndShared() {
        val lexicon = NepaliCoreLexicon.default()
        assertSame(lexicon, NepaliCoreLexicon.default())
        assertTrue(lexicon.size in 1500..2500, "size ${lexicon.size}")
        assertTrue(lexicon.bigramCount >= 100)
        for (e in lexicon.entries) {
            assertEquals(e.word, DevanagariUnicodeComposer.normalizeDevanagari(e.word), e.word)
            assertTrue(e.word.all { DevanagariScript.isDevanagari(it) || it == DevanagariScript.ZWJ }, e.word)
            assertTrue(e.frequency in 1..1000)
            assertTrue(e.aliases.all { a -> a.all { it in 'a'..'z' } }, "${e.word} ${e.aliases}")
        }
        for (word in listOf("गर्छु", "जान्छु", "खान्छु", "आउँछु", "हुन्छ", "थियो", "छ", "छन्", "गर्नुहोस्",
            "गरिदिनु", "गर्नुपर्छ", "काठमाडौं", "पोखरा", "बागमती", "लुम्बिनी", "धनकुटा", "नमस्ते", "धन्यवाद")
        ) {
            assertTrue(word in lexicon, word)
        }
        assertTrue("गर्\u200Dयो" in lexicon)
        assertTrue(lexicon.frequencyOf("म") > lexicon.frequencyOf("बिदा"))
        assertTrue(lexicon.wordsWithPrefix("नमस").map { it.word }.contains("नमस्ते"))
        assertEquals(100, lexicon.bigramWeight("मेरो", "नाम"))
        assertEquals("namaste", lexicon.romanizationOf("नमस्ते"))
    }

    @Test
    fun lexiconTextFormat() {
        val lexicon = NepaliCoreLexicon.fromText(
            """
            # comment
            गर्~यो 700 garyo
            नमस्ते 900 namaste namastey
            नमस्ते 100 namastee
            """.trimIndent(),
            "नमस्ते हजुर 60",
        )
        assertEquals(2, lexicon.size)
        assertTrue("गर्\u200Dयो" in lexicon)
        assertEquals(900, lexicon.frequencyOf("नमस्ते"))
        assertEquals(listOf("namaste", "namastey", "namastee"), lexicon.entry("नमस्ते")?.aliases)
        assertEquals(60, lexicon.bigramWeight("नमस्ते", "हजुर"))
        val custom = RomanizedNepaliTransliterator(lexicon)
        assertEquals("गर्\u200Dयो", custom.transliterate("garyo").first().text)
    }
}
