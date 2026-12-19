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

class PreetiUnicodeConverterTest {

    private fun p2u(s: String) = PreetiUnicodeConverter.preetiToUnicode(s)
    private fun u2p(s: String) = PreetiUnicodeConverter.unicodeToPreeti(s)

    @Test
    fun basicWords() {
        assertEquals("नेपाल", p2u("g]kfn"))
        assertEquals("नमस्ते", p2u("gd:t]")) // ':' = स् half form
        assertEquals("काठमाडौं", p2u("sf7df8f}+")) // digit keys type letters, f} = ौ, + = ं
        assertEquals("भारत", p2u("ef/t"))
        assertEquals("अधिकार", p2u("clwsf/"))
        assertEquals("हुनुहुन्छ", p2u("x'g'x'G5"))
        assertEquals("राम्रो", p2u("/fd|f]"))
        assertEquals("प्रदेश", p2u("k|b]z"))
    }

    @Test
    fun preBaseIkarIsReorderedAfterTheCluster() {
        assertEquals("किन", p2u("lsg"))
        assertEquals("विद्यार्थी", p2u("ljBfyL{"))
        assertEquals("प्रिय", p2u("lk|o")) // ि moves after the whole प्र cluster
        assertEquals("शिक्षा", p2u("lzIff"))
        assertEquals("क्रिकेट", p2u("lqms]6"))
    }

    @Test
    fun rephIsMovedBeforeTheCluster() {
        assertEquals("कार्यक्रम", p2u("sfo{qmd"))
        assertEquals("कार्यक्रम", p2u("sfo{s|d"))
        assertEquals("धर्म", p2u("wd{"))
        assertEquals("कीर्ति", p2u("sLlt{"))
        assertEquals("ईश्वर", p2u("O{Zj/"))
    }

    @Test
    fun hookHalfFormsAndConjuncts() {
        assertEquals("फूल", p2u("km\"n"))
        assertEquals("झोला", p2u("emf]nf"))
        assertEquals("ऊँ", p2u("pmF"))
        assertEquals("कक्षा", p2u("sIff")) // I = क्ष् + f
        assertEquals("ज्ञान", p2u("1fg"))
        assertEquals("उद्धार", p2u("p4f/"))
        assertEquals("सम्झना", p2u(";Demgf"))
        assertEquals("श्री", p2u(">L"))
        assertEquals("त्त", p2u("Q"))
        assertEquals("कण्ठ", p2u("s07"))
        assertEquals("छन्", p2u("5G"))
        assertEquals("क्", p2u("S"))
        assertEquals("म्", p2u("D"))
        assertEquals("थ्", p2u("Y"))
    }

    @Test
    fun independentVowels() {
        assertEquals("अ", p2u("c"))
        assertEquals("आ", p2u("cf"))
        assertEquals("ओ", p2u("cf]"))
        assertEquals("औ", p2u("cf}"))
        assertEquals("इ", p2u("O"))
        assertEquals("ई", p2u("O{"))
        assertEquals("ए", p2u("P"))
        assertEquals("ऐ", p2u("P]"))
        assertEquals("उ", p2u("p"))
        assertEquals("ऊ", p2u("pm"))
        assertEquals("आमा", p2u("cfdf"))
        assertEquals("औषधि", p2u("cf}iflw"))
    }

    @Test
    fun numeralsPunctuationAndSentences() {
        assertEquals("२०८३", p2u("@)*#"))
        assertEquals("।", p2u("."))
        assertEquals("॥", p2u(".."))
        assertEquals("काठमाडौं महानगरपालिका ।", p2u("sf7df8f}+ dxfgu/kflnsf ."))
        assertEquals("मेरो नाम राम हो।", p2u("d]/f] gfd /fd xf]."))
    }

    @Test
    fun unicodeTextIsLeftUntouched() {
        assertEquals("नेपाल", p2u("नेपाल"))
        assertEquals("", p2u(""))
    }

    @Test
    fun unicodeToPreetiCanonicalEncoding() {
        assertEquals("g]kfn", u2p("नेपाल"))
        assertEquals("gd:t]", u2p("नमस्ते"))
        assertEquals("sf7df8f}+", u2p("काठमाडौं"))
        assertEquals("ljBfyL{", u2p("विद्यार्थी"))
        assertEquals("sfo{qmd", u2p("कार्यक्रम"))
        assertEquals("k|b]z", u2p("प्रदेश"))
        assertEquals("@)*#.", u2p("२०८३।"))
    }

    @Test
    fun roundTripSanity() {
        val words = listOf(
            "नेपाल", "नमस्ते", "काठमाडौं", "विद्यार्थी", "कार्यक्रम", "आमा", "औषधि", "ईश्वर", "ऊँ", "प्रदेश",
            "शिक्षा", "कीर्ति", "श्री", "फूल", "झोला", "क्रिकेट", "गङ्गा", "द्वारा", "स्वास्थ्य", "छन्", "हुँदैन",
            "राष्ट्रिय", "रुपैयाँ", "कण्ठ", "धर्म", "पर्यटन", "अर्थ", "सम्झना", "ज्ञान", "उद्धार", "ओखर", "ऐना",
            "इनार", "एकता", "कृषि", "क्षमा", "त्रिभुवन", "श्रीमान्", "सम्पर्क", "बुद्ध", "विद्यालय", "महानगरपालिका",
        )
        for (w in words) assertEquals(w, p2u(u2p(w)), "round trip of $w via ${u2p(w)}")
        val sentence = "नेपाल सुन्दर देश हो। हामी नेपाली हौं॥"
        assertEquals(sentence, p2u(u2p(sentence)))
    }

    @Test
    fun preetiConversionIsIndependentOfBakamanTyping() {
        // The same ASCII keys mean different things in Preeti and in Unicode Bakaman typing.
        assertEquals("ठ", p2u("7"))
        assertEquals("\u096D", BakamanKeyMapper.typeSequence("7")) // ७
        assertEquals("प्", p2u("K"))
        assertEquals("फ", BakamanKeyMapper.typeSequence("K"))
    }
}
