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
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.TimeSource

class AksharBinaryLexiconAndRankingTest {

    // ---------------------------------------------------------------------------------------------
    // 1. AKD1 v1 binary encode/decode, CRC-32, header validation, empty/single/multi-block

    @Test
    fun crc32MatchesStandardIeee8023Vector() {
        val expected = 0xCBF43926L.toInt()
        assertEquals(expected, AksharBinaryLexicon.crc32("123456789".encodeToByteArray()))
    }

    @Test
    fun binaryEncodeDecodeHandlesEmptySingleAndMultiBlockRoundTrip() {
        // Empty lexicon
        val emptyBytes = AksharBinaryLexicon.encode(emptyList(), provenance = "empty-v1")
        val emptyLex = AksharBinaryLexicon.fromBytes(emptyBytes)
        assertEquals(0, emptyLex.wordCount)
        assertEquals(0, emptyLex.romanKeyCount)
        assertEquals(0, emptyLex.skeletonKeyCount)
        assertEquals(0, emptyLex.mweKeyCount)
        assertEquals(0, emptyLex.devaSkeletonKeyCount)
        assertEquals("empty-v1", emptyLex.provenance)
        assertEquals(emptyBytes.size, emptyLex.byteSize)
        assertFalse("नेपाल" in emptyLex)
        assertEquals(-1, emptyLex.wordId("नेपाल"))
        assertNull(emptyLex.entry("नेपाल"))
        assertTrue(emptyLex.wordsWithPrefix("ने").isEmpty())
        assertTrue(emptyLex.mweNextWords("नयाँ").isEmpty())
        assertFailsWith<IndexOutOfBoundsException> { emptyLex.entryAt(0) }

        // Single-word lexicon
        val singleBytes = AksharBinaryLexicon.encode(
            entries = listOf(DictionaryRow("नेपाल", 980, 0)),
            provenance = "single-v1",
        )
        val singleLex = AksharBinaryLexicon.fromBytes(singleBytes)
        assertEquals(1, singleLex.wordCount)
        assertEquals(0, singleLex.wordId("नेपाल"))
        assertEquals("नेपाल", singleLex.entryAt(0).word)
        assertEquals(980, singleLex.entry("नेपाल")?.frequency)
        assertTrue("नेपाल" in singleLex)
        assertFalse("नेपाली" in singleLex)

        // Multi-block (> 64 words -> 96 words = 6 full blocks at blockSize=16)
        val consonants = "कखगघचछजझतथदधनपफबभमयरलवशस"
        val suffixes = listOf("ल", "म", "न", "र")
        val rows = ArrayList<DictionaryRow>(96)
        var f = 100
        for (c in consonants) {
            for (s in suffixes) {
                val flags = if (f % 3 == 0) DictionaryRow.FLAG_EXTENDED_VOCABULARY else 0
                rows.add(DictionaryRow("$c$s", (f % 900) + 50, flags))
                f += 17
            }
        }
        assertEquals(96, rows.size)

        val multiBytes = AksharBinaryLexicon.encode(
            entries = rows,
            mwes = listOf("कल" to listOf("कम" to 180, "कन" to 90)),
            provenance = "akshar-ne-test-96",
        )
        val multiLex = AksharBinaryLexicon.fromBytes(multiBytes)
        assertEquals(96, multiLex.wordCount)
        assertEquals("akshar-ne-test-96", multiLex.provenance)
        assertTrue(multiLex.romanKeyCount > 0)
        assertTrue(multiLex.skeletonKeyCount > 0)
        assertTrue(multiLex.devaSkeletonKeyCount > 0)
        assertEquals(1, multiLex.mweKeyCount)

        for (r in rows) {
            assertTrue(r.word in multiLex, "Missing ${r.word}")
            val id = multiLex.wordId(r.word)
            assertTrue(id in 0 until 96, "Invalid id $id for ${r.word}")
            val eByWord = multiLex.entry(r.word)
            val eById = multiLex.entryAt(id)
            assertEquals(eByWord, eById)
            assertEquals(r.frequency, eById.frequency)
            assertEquals(r.flags, eById.flags)
        }
        assertEquals(listOf("कम" to 180, "कन" to 90), multiLex.mweNextWords("कल"))
    }

    @Test
    fun binaryDecoderRejectsCorruptCrcAndInvalidHeaders() {
        val valid = AksharBinaryLexicon.encode(
            entries = listOf(DictionaryRow("नेपाल", 950), DictionaryRow("नमस्ते", 960)),
            provenance = "crc-test",
        )
        // Flip one payload byte -> CRC-32 mismatch
        val corrupted = valid.copyOf()
        corrupted[corrupted.lastIndex] = (corrupted[corrupted.lastIndex].toInt() xor 0x01).toByte()
        assertFailsWith<IllegalArgumentException> {
            AksharBinaryLexicon.fromBytes(corrupted, verifyChecksum = true)
        }
        // Checksum skip succeeds when header/sections remain structurally intact
        assertNotNull(AksharBinaryLexicon.fromBytes(corrupted, verifyChecksum = false))

        // Invalid magic
        val badMagic = valid.copyOf()
        badMagic[0] = 'X'.code.toByte()
        assertFailsWith<IllegalArgumentException> { AksharBinaryLexicon.fromBytes(badMagic) }

        // Unsupported version
        val badVersion = valid.copyOf()
        badVersion[5] = 2
        assertFailsWith<IllegalArgumentException> { AksharBinaryLexicon.fromBytes(badVersion) }

        // Invalid blockSize = 0
        val badBlock = valid.copyOf()
        badBlock[6] = 0
        badBlock[7] = 0
        assertFailsWith<IllegalArgumentException> { AksharBinaryLexicon.fromBytes(badBlock) }

        // Truncated header
        assertFailsWith<IllegalArgumentException> { AksharBinaryLexicon.fromBytes(ByteArray(12)) }
    }

    // ---------------------------------------------------------------------------------------------
    // 2. Unicode NFC, conjuncts, ZWJ/ZWNJ, compounds, short particles

    @Test
    fun handlesUnicodeNormalizationConjunctsCompoundsAndShortParticles() {
        val words = listOf(
            DictionaryRow("क्षेत्र", 850),
            DictionaryRow("त्रिशूल", 700),
            DictionaryRow("ज्ञान", 860),
            DictionaryRow("श्रद्धा", 800),
            DictionaryRow("विद्या", 880),
            DictionaryRow("द्वारा", 890),
            DictionaryRow("गर्\u200Dयो", 870), // eyelash-ra ZWJ
            DictionaryRow("ट्\u200Cट", 300), // explicit halant ZWNJ
            DictionaryRow("इ-शासन", 600, DictionaryRow.FLAG_COMPOUND),
            DictionaryRow("म", 990),
            DictionaryRow("त", 950),
            DictionaryRow("छ", 995),
            DictionaryRow("हो", 960),
            DictionaryRow("अँ", 750),
            DictionaryRow("ॐ", 700),
            DictionaryRow("\u095C\u093E", 500), // precomposed nukta ड़ + ा -> canonically ड + ़ + ा
        )
        val akd = AksharBinaryLexicon.fromBytes(AksharBinaryLexicon.encode(words))
        for (w in listOf("क्षेत्र", "त्रिशूल", "ज्ञान", "श्रद्धा", "विद्या", "द्वारा", "गर्\u200Dयो", "ट्\u200Cट")) {
            assertTrue(w in akd, "Conjunct/joiner word missing: $w")
        }
        val compound = akd.entry("इ-शासन")
        assertNotNull(compound)
        assertTrue(compound.isCompound)
        assertFalse(compound.isExtendedVocabulary)

        for (p in listOf("म", "त", "छ", "हो", "अँ", "ॐ")) {
            assertTrue(p in akd, "Short particle/pronoun missing: $p")
        }

        // Precomposed nukta and out-of-order combining marks normalize identically on lookup.
        val canonicalNukta = DevanagariUnicodeComposer.normalizeDevanagari("\u095C\u093E")
        assertTrue(canonicalNukta in akd)
        assertTrue("\u095C\u093E" in akd)
        assertTrue("\u0921\u093E\u093C" in akd) // matra before nukta -> reorders to nukta before matra
    }

    // ---------------------------------------------------------------------------------------------
    // 3. Multi-word expressions (MWEs)

    @Test
    fun mwesSurfaceInPredictionAndContextWithoutPollutingSingleWordContains() {
        val entries = listOf(
            DictionaryRow("अँगालो", 750),
            DictionaryRow("मार्नु", 720),
            DictionaryRow("हाल्नु", 710),
            DictionaryRow("नयाँ", 900),
            DictionaryRow("वर्ष", 880),
            DictionaryRow("अँ", 760),
            DictionaryRow("त", 920),
        )
        val mwes = listOf(
            "अँगालो" to listOf("मार्नु" to 220, "हाल्नु" to 170),
            "नयाँ" to listOf("वर्ष" to 230),
            "अँ" to listOf("त" to 210),
        )
        val bytes = AksharBinaryLexicon.encode(entries, mwes = mwes)
        val lex = AksharDictionaryLoader.loadNepaliBinaryLexicon(bytes, base = NepaliCoreLexicon.default())

        // MWE phrases must NOT pollute single-word contains()
        assertFalse("अँगालो मार्नु" in lex)
        assertFalse("नयाँ वर्ष" in lex)
        assertFalse("अँ त" in lex)
        assertTrue("अँगालो" in lex)
        assertTrue("मार्नु" in lex)

        val predictor = NepaliWordPredictor(lex)
        val afterAngalo = predictor.predictNextWords("अँगालो", maxCandidates = 5).map { it.text }
        assertEquals("मार्नु", afterAngalo.first(), "afterAngalo=$afterAngalo")
        assertTrue("हाल्नु" in afterAngalo, "afterAngalo=$afterAngalo")

        val afterAn = predictor.predictNextWords("अँ", maxCandidates = 5).map { it.text }
        assertTrue("त" in afterAn, "afterAn=$afterAn")

        val compAfterAngalo = predictor.predictCompletions("मा", previousNepaliWord = "अँगालो").map { it.text }
        assertEquals("मार्नु", compAfterAngalo.first(), "compAfterAngalo=$compAfterAngalo")

        val tr = RomanizedNepaliTransliterator(lex)
        val withMwe = tr.transliterate("barsa", previousNepaliWord = "नयाँ").first()
        assertEquals("वर्ष", withMwe.text)
    }

    // ---------------------------------------------------------------------------------------------
    // 4. Tiered ranking: core conversational words vs extended literary/Sanskrit vocabulary

    @Test
    fun tieredRankingKeepsConversationalCoreAboveExtendedWhileRecognizingLiteraryWords() {
        val ext = DictionaryRow.FLAG_EXTENDED_VOCABULARY
        val rows = listOf(
            // Core conversational words
            DictionaryRow("नेपाल", 920, 0),
            DictionaryRow("राम्रो", 910, 0),
            DictionaryRow("काम", 900, 0),
            DictionaryRow("पानी", 890, 0),
            // Extended words with deliberately high raw frequencies sharing the same prefixes
            DictionaryRow("नेपालीकरण", 999, ext),
            DictionaryRow("राम्ररीकरण", 999, ext),
            DictionaryRow("कामधेनु", 999, ext),
            DictionaryRow("पानीघट्ट", 999, ext),
            // Valid uncommon / literary / Sanskrit Nepali words
            DictionaryRow("किंकर्तव्यविमूढ", 200, ext),
            DictionaryRow("अन्तःकरण", 250, ext),
            DictionaryRow("तथाकथित", 300, ext),
        )
        val lex = AksharDictionaryLoader.loadNepaliBinaryLexicon(
            AksharBinaryLexicon.encode(rows),
            base = NepaliCoreLexicon.default(),
        )

        // Common conversational words ALWAYS rank above FLAG_EXTENDED_VOCABULARY entries on prefix lookup
        val nepalMatches = lex.wordsWithPrefix("नेपा", limit = 10)
        assertTrue(
            nepalMatches.indexOfFirst { it.word == "नेपाल" } < nepalMatches.indexOfFirst { it.word == "नेपालीकरण" },
            "nepalMatches=${nepalMatches.map { it.word }}",
        )
        val kamMatches = lex.wordsWithPrefix("काम", limit = 10)
        assertTrue(
            kamMatches.indexOfFirst { it.word == "काम" } < kamMatches.indexOfFirst { it.word == "कामधेनु" },
            "kamMatches=${kamMatches.map { it.word }}",
        )
        val paniMatches = lex.wordsWithPrefix("पानी", limit = 10)
        assertTrue(
            paniMatches.indexOfFirst { it.word == "पानी" } < paniMatches.indexOfFirst { it.word == "पानीघट्ट" },
            "paniMatches=${paniMatches.map { it.word }}",
        )

        // Predictor completions also keep core words above extended vocabulary
        val predictor = NepaliWordPredictor(lex)
        val predKam = predictor.predictCompletions("का", maxCandidates = 5).map { it.text }
        assertTrue("काम" in predKam, "predKam=$predKam")
        assertFalse(predKam.first() == "कामधेनु", "Extended word must not outrank core on broad prefix: $predKam")

        // Specific prefix surfaces extended literary words cleanly
        assertTrue(lex.wordsWithPrefix("किंकर्तव्य", limit = 5).any { it.word == "किंकर्तव्यविमूढ" })
        assertTrue(lex.wordsWithPrefix("अन्तःक", limit = 5).any { it.word == "अन्तःकरण" })

        // Valid uncommon/literary/Sanskrit words are recognized and NEVER falsely autocorrected
        val ac = NepaliAutocorrectEngine(lex)
        for (literary in listOf("किंकर्तव्यविमूढ", "अन्तःकरण", "तथाकथित")) {
            assertTrue(literary in lex, "$literary should be in lexicon")
            assertTrue(ac.isValidWord(literary), "$literary must be valid")
            val suggested = ac.suggest(literary, conservativeAutocorrectOptIn = true)
            assertEquals(literary, suggested.first().text, "$literary -> ${suggested.map { it.text }}")
            assertTrue(suggested.none { it.isAutoCommit }, "$literary must never be auto-corrected")
        }
    }

    // ---------------------------------------------------------------------------------------------
    // 5. Romanized transliteration with binary validation, ambiguity, typo recovery, and OOV names

    @Test
    fun romanizedBinaryValidationTypoRecoveryAndOovFallback() {
        val ext = DictionaryRow.FLAG_EXTENDED_VOCABULARY
        val binaryRows = listOf(
            DictionaryRow("अन्तःकरण", 250, ext),
            DictionaryRow("तथाकथित", 300, ext),
            DictionaryRow("विवेकशील", 500, 0),
            DictionaryRow("अक्षराङ्कन", 200, ext),
        )
        val lex = AksharDictionaryLoader.loadNepaliBinaryLexicon(
            AksharBinaryLexicon.encode(binaryRows),
            base = NepaliCoreLexicon.default(),
        )
        val tr = RomanizedNepaliTransliterator(lex)

        // Binary dictionary validation lifts real literary/extended words over unnatural lattice forms
        assertEquals("तथाकथित", tr.transliterate("tathakathit").first().text)
        assertEquals("अन्तःकरण", tr.transliterate("antahkaran").first().text)

        // Ambiguous conversational words stay accurate with context
        assertEquals("पानी", tr.transliterate("pani", previousNepaliWord = "पिउने").first().text)
        assertEquals("पनि", tr.transliterate("pani", previousNepaliWord = "म").first().text)
        assertEquals("काम", tr.transliterate("kam", previousNepaliWord = "मेरो").first().text)
        assertEquals("कम", tr.transliterate("kam", previousNepaliWord = "धेरै").first().text)
        assertEquals("हुन्छ", tr.transliterate("hunchha").first().text)
        assertEquals("हुन्छ", tr.transliterate("hunxa").first().text)

        // Romanized typo recovery: transposition & missing vowel / extra char
        assertEquals("नमस्ते", tr.transliterate("namaset").first().text)
        assertEquals("काठमाडौं", tr.transliterate("kathamndu").first().text)
        assertEquals("धन्यवाद", tr.transliterate("dhanybad").first().text)

        // Open-vocabulary / OOV proper nouns and regional names still transliterate cleanly
        for (oov in listOf("Bibekshil", "Solukhumbu", "Gorkhaland")) {
            val cands = tr.transliterate(oov, maxCandidates = 5)
            assertTrue(cands.isNotEmpty(), "No candidates for $oov")
            assertTrue(
                DevanagariUnicodeComposer.containsDevanagari(cands.first().text),
                "$oov top candidate should be Devanagari: ${cands.map { it.text }}",
            )
            assertTrue(cands.any { it.isVerbatim && it.text == oov }, "Verbatim missing for $oov")
        }
        val soluTexts = tr.transliterate("Solukhumbu", maxCandidates = 5).map { it.text }
        assertTrue(soluTexts.any { it.startsWith("सोलु") }, "Solukhumbu -> $soluTexts")
    }

    // ---------------------------------------------------------------------------------------------
    // 6. Autocorrection: vowel signs, sibilants/nasals/conjuncts, binary skeleton lookup

    @Test
    fun autocorrectHandlesVowelSignsAndBinarySkeletonCandidates() {
        val ext = DictionaryRow.FLAG_EXTENDED_VOCABULARY
        val binaryRows = listOf(
            DictionaryRow("अन्तःकरण", 400, ext),
            DictionaryRow("प्रशासनिक", 650, 0),
            DictionaryRow("विश्वविद्यालय", 780, 0),
            DictionaryRow("तथाकथित", 350, ext),
            DictionaryRow("बैठक", 750, 0),
            DictionaryRow("मौसम", 750, 0),
            DictionaryRow("काठमाडौं", 950, 0),
        )
        val lex = AksharDictionaryLoader.loadNepaliBinaryLexicon(
            AksharBinaryLexicon.encode(binaryRows),
            base = NepaliCoreLexicon.default(),
        )
        val ac = NepaliAutocorrectEngine(lex)

        // New vowel-sign confusion pairs: े<->ै and ो<->ौ
        val eCost = NepaliAutocorrectEngine.PHONETIC_CONFUSION_COST
        assertTrue(NepaliAutocorrectEngine.isPhoneticConfusion('\u0947', '\u0948'))
        assertTrue(NepaliAutocorrectEngine.isPhoneticConfusion('\u094B', '\u094C'))
        assertEquals(eCost, ac.editCost("बेठक", "बैठक"))
        assertEquals(eCost, ac.editCost("मोसम", "मौसम"))
        assertEquals(eCost, ac.editCost("पानि", "पानी"))
        assertEquals(eCost, ac.editCost("दुध", "दूध"))

        assertEquals("बैठक", ac.corrections("बेठक").first().word)
        assertEquals("मौसम", ac.corrections("मोसम").first().word)

        // Binary-only words recovered in O(1) via Devanagari skeleton index
        assertEquals("प्रशासनिक", ac.corrections("प्रसासनिक").first().word)
        assertEquals("अन्तःकरण", ac.corrections("अन्तकरण").first().word)

        // Devanagari skeleton rule parity check (काठमान्डु -> कथमनद, 1-char deletion -> कथमद -> काठमाडौं)
        assertEquals("कथमनद", AksharBinaryLexicon.devanagariSkeleton("काठमान्डु"))
        assertEquals("कथमद", AksharBinaryLexicon.devanagariSkeleton("काठमाडौं"))
        assertTrue(lex.devaSkeletonCandidates("काठमान्डु").any { it.word == "काठमाडौं" })
        assertEquals("काठमाडौं", ac.corrections("काठमान्डौं").first().word)
    }

    // ---------------------------------------------------------------------------------------------
    // 7. Privacy-gated UserLexiconOverlay usage history & clearLearnedHistory

    @Test
    fun overlayUsageHistoryBoostsRespectsPrivateSessionAndClearsCleanly() {
        val overlay = UserLexiconOverlay()
        overlay.addWord("अक्षरा", frequency = 500)
        overlay.addShortcut("नम", "नमस्ते, आरामै हुनुहुन्छ?")
        overlay.blockWord("निषेधित")

        // Private session: strictly a no-op (snapshot reference unchanged)
        val snapBeforePrivate = overlay.snapshot
        overlay.recordCommittedWord("पानी", isPrivateSession = true)
        overlay.recordCommittedBigram("मेरो", "पानी", isPrivateSession = true)
        assertFalse(overlay.recordRejection("पानि", "पानी", isPrivateSession = true))
        assertSame(snapBeforePrivate, overlay.snapshot)
        assertEquals(0.0, overlay.wordUsageBoost("पानी"))

        // Blocked word: never recorded, boost always 0.0
        overlay.recordCommittedWord("निषेधित", isPrivateSession = false)
        assertEquals(0.0, overlay.wordUsageBoost("निषेधित"))

        // Normal session: count + recency smoothly bounded within 0.0..0.85
        overlay.recordCommittedWord("पहिलो", isPrivateSession = false)
        val boostOne = overlay.wordUsageBoost("पहिलो")
        assertTrue(boostOne in 0.01..0.85, "boostOne=$boostOne")

        repeat(6) { overlay.recordCommittedWord("धेरैपटक", isPrivateSession = false) }
        val boostMany = overlay.wordUsageBoost("धेरैपटक")
        assertTrue(boostMany > boostOne && boostMany <= 0.85, "boostMany=$boostMany, boostOne=$boostOne")

        // Recency: committing word B after word A gives B higher boost at equal count = 1
        overlay.recordCommittedWord("पुरानोशब्द", isPrivateSession = false)
        repeat(30) { overlay.recordCommittedWord("बीचको$it", isPrivateSession = false) }
        overlay.recordCommittedWord("नयाँशब्द", isPrivateSession = false)
        assertTrue(overlay.wordUsageBoost("नयाँशब्द") > overlay.wordUsageBoost("पुरानोशब्द"))

        // Usage history influences predictor completions and transliterator ranking
        val predLex = NepaliCoreLexicon.fromText("कमल 500 kamal\nकमला 500 kamala\n")
        val predictor = NepaliWordPredictor(predLex)
        val tr = RomanizedNepaliTransliterator(predLex)
        repeat(5) { overlay.recordCommittedWord("कमला", isPrivateSession = false) }
        assertEquals("कमला", predictor.predictCompletions("कम", overlay = overlay).first().text)
        assertEquals("कमला", tr.transliterate("kamala", overlay = overlay).first().text)

        // TSV export/import round-trip preserves usage history and stays backward-compatible
        overlay.recordCommittedBigram("मेरो", "कमला", isPrivateSession = false)
        overlay.recordRejection("पानि", "पानी", isPrivateSession = false)
        val exported = overlay.exportToTsv()
        val restored = UserLexiconOverlay()
        assertTrue(restored.importFromTsv(exported) >= 6)
        assertEquals(overlay.wordUsageBoost("कमला"), restored.wordUsageBoost("कमला"), 1e-9)

        // clearLearnedHistory wipes learned bigrams, word usages, and rejections while keeping explicit user data
        overlay.clearLearnedHistory()
        assertEquals(0.0, overlay.wordUsageBoost("कमला"))
        assertEquals(0, overlay.userBigramWeight("मेरो", "कमला"))
        assertEquals(0, overlay.rejectionCount("पानि", "पानी"))
        assertTrue(overlay.snapshot.userWordUsageList.isEmpty())
        assertTrue(overlay.snapshot.userBigramList.isEmpty())
        assertTrue(overlay.snapshot.rejectionList.isEmpty())
        assertTrue(overlay.isPersonalWord("अक्षरा"))
        assertEquals("नमस्ते, आरामै हुनुहुन्छ?", overlay.expansionFor("नम"))
        assertTrue(overlay.isBlocked("निषेधित"))
    }

    @Test
    fun overlayUsageStoreEnforcesLruCapOf1024() {
        val overlay = UserLexiconOverlay()
        for (i in 0 until 1100) {
            overlay.recordCommittedWord("प्रयोग$i", isPrivateSession = false)
        }
        assertEquals(UserLexiconOverlay.MAX_USER_WORD_USAGE, overlay.snapshot.userWordUsageList.size)
        assertEquals(0.0, overlay.wordUsageBoost("प्रयोग0"))
        assertTrue(overlay.wordUsageBoost("प्रयोग1099") > 0.0)
    }

    // ---------------------------------------------------------------------------------------------
    // 8. Rapid-typing stress & latency sanity test

    @Test
    fun rapidTypingStressCompletesWithinBudgetWithoutCrashes() {
        val consonants = "कखगघचछजझटठडढणतथदधनपफबभमयरलवशषसह"
        val matras = listOf("", "ा", "ि", "ी", "ु", "ू", "े", "ो")
        val rows = ArrayList<DictionaryRow>(2048)
        var n = 0
        outer@ for (a in consonants) {
            for (m in matras) {
                for (b in "कनमलसरतप") {
                    val flags = if (n % 2 == 0) DictionaryRow.FLAG_EXTENDED_VOCABULARY else 0
                    rows.add(DictionaryRow("$a$m$b", 100 + (n % 700), flags))
                    n++
                    if (rows.size >= 2048) break@outer
                }
            }
        }
        val akdBytes = AksharBinaryLexicon.encode(
            entries = rows,
            mwes = listOf("नयाँ" to listOf("वर्ष" to 220)),
            provenance = "stress-2048",
        )
        val lex = AksharDictionaryLoader.loadNepaliBinaryLexicon(akdBytes, base = NepaliCoreLexicon.default())
        val tr = RomanizedNepaliTransliterator(lex)
        val predictor = NepaliWordPredictor(lex)
        val ac = NepaliAutocorrectEngine(lex)

        val prefixes = listOf("क", "का", "नम", "नेपा", "गर्", "वि", "स", "प", "म", "रा")
        val romanInputs = listOf("namaste", "kathmandu", "nepal", "hunchha", "hunxa", "pani", "ramro", "namaset", "dhanybad", "Solukhumbu")
        val devaInputs = listOf("नमसते", "बिद्यार्थी", "पानि", "बेठक", "शहर")

        val mark = TimeSource.Monotonic.markNow()
        var totalHits = 0
        for (i in 0 until 1000) {
            when (i % 4) {
                0 -> if (rows[i % rows.size].word in lex) totalHits++
                1 -> totalHits += lex.wordsWithPrefix(prefixes[i % prefixes.size], 8).size
                2 -> totalHits += tr.transliterate(romanInputs[i % romanInputs.size], maxCandidates = 5).size
                else -> {
                    totalHits += predictor.predictCompletions(prefixes[i % prefixes.size], maxCandidates = 5).size
                    totalHits += ac.suggest(devaInputs[i % devaInputs.size], maxCandidates = 5).size
                }
            }
        }
        val elapsedMs = mark.elapsedNow().inWholeMilliseconds
        assertTrue(totalHits > 0)
        assertTrue(elapsedMs < 10_000L, "1000 rapid-typing operations took ${elapsedMs}ms")
    }
}
