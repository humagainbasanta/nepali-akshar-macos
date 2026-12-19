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
 * Ready-made Nepali text snippets for a snippet/clipboard panel: greetings, honorifics, formal
 * letter-writing and administrative phrases, and punctuation/symbol shortcuts. Shared by Android
 * and iOS. Each snippet has a Romanized [Snippet.hint] so it can also be found by Latin search.
 */
object NepaliSnippets {

    enum class Category { GREETINGS, HONORIFICS, FORMAL_LETTER, ADMINISTRATIVE, PUNCTUATION }

    data class Snippet(val text: String, val hint: String, val category: Category)

    private fun s(category: Category, vararg pairs: Pair<String, String>): List<Snippet> =
        pairs.map { (text, hint) -> Snippet(text, hint, category) }

    val all: List<Snippet> = s(
        Category.GREETINGS,
        "नमस्ते" to "namaste",
        "नमस्कार" to "namaskar",
        "शुभ प्रभात" to "shubha prabhat good morning",
        "शुभ रात्री" to "shubha ratri good night",
        "शुभ दिन" to "shubha din good day",
        "आरामै हुनुहुन्छ?" to "aaramai hunuhunchha how are you",
        "सन्चै हुनुहुन्छ?" to "sanchai hunuhunchha how are you",
        "धन्यवाद" to "dhanyabad thank you",
        "धेरै धेरै धन्यवाद" to "dherai dherai dhanyabad thanks a lot",
        "माफ गर्नुहोस्" to "maaf garnuhos sorry",
        "फेरि भेटौँला" to "pheri bhetaunla see you",
        "जन्मदिनको हार्दिक शुभकामना" to "janmadinko hardik shubhakamana happy birthday",
        "नयाँ वर्षको शुभकामना" to "naya barsha ko shubhakamana happy new year",
        "विजया दशमीको हार्दिक शुभकामना" to "bijaya dashami dashain shubhakamana",
        "शुभ दीपावली" to "shubha deepawali tihar",
        "बधाई छ!" to "badhai chha congratulations",
    ) + s(
        Category.HONORIFICS,
        "श्रीमान्" to "shriman",
        "श्रीमती" to "shrimati",
        "सुश्री" to "sushri",
        "आदरणीय" to "adaraniya respected",
        "श्रद्धेय" to "shraddheya",
        "माननीय" to "manniya honourable",
        "डा." to "dr doctor",
        "प्रा." to "pra professor",
        "ज्यू" to "jyu",
        "हजुर" to "hajur",
        "दाइ" to "dai",
        "दिदी" to "didi",
        "बहिनी" to "bahini",
        "भाइ" to "bhai",
    ) + s(
        Category.FORMAL_LETTER,
        "श्रीमान् प्रमुख ज्यू," to "shriman pramukh jyu",
        "विषय:" to "bishaya subject",
        "मिति:" to "miti date",
        "महोदय," to "mahodaya sir",
        "उपर्युक्त सम्बन्धमा" to "uparyukta sambandhama",
        "उपर्युक्त विषयमा" to "uparyukta bishayama",
        "सविनय निवेदन छ कि" to "sabinaya nibedan chha ki",
        "निवेदक" to "nibedak applicant",
        "भवदीय" to "bhavadiya yours sincerely",
        "आवश्यक कार्यका लागि अनुरोध गर्दछु।" to "awashyak karyaka lagi anurodh",
        "यसैसाथ संलग्न गरी पठाएको छु।" to "yasaisath sanlagna",
        "बोधार्थ:" to "bodhartha cc",
        "संलग्न कागजात:" to "sanlagna kagajat attachments",
        "दस्तखत:" to "dastakhat signature",
    ) + s(
        Category.ADMINISTRATIVE,
        "नेपाल सरकार" to "nepal sarkar government",
        "गाउँपालिका" to "gaupalika",
        "नगरपालिका" to "nagarpalika",
        "वडा कार्यालय" to "wada karyalaya ward office",
        "जिल्ला प्रशासन कार्यालय" to "jilla prashasan karyalaya",
        "नागरिकता प्रमाणपत्र" to "nagarikta pramanpatra citizenship",
        "राष्ट्रिय परिचयपत्र" to "rastriya parichayapatra national id",
        "स्थायी ठेगाना" to "sthayi thegana permanent address",
        "अस्थायी ठेगाना" to "asthayi thegana temporary address",
        "सम्पर्क नम्बर" to "samparka number contact",
        "स्थायी लेखा नम्बर (प्यान)" to "pan number",
        "चलानी नं." to "chalani number",
        "पत्र संख्या" to "patra sankhya",
        "प्रमाणित गरिन्छ।" to "pramanit garincha certified",
    ) + s(
        Category.PUNCTUATION,
        "।" to "danda purnabiram full stop",
        "॥" to "double danda",
        "ॐ" to "om",
        "₨" to "rupee sign",
        "रु." to "rupees ru",
        "ऽ" to "avagraha",
        "श्री" to "shree",
        "–" to "dash",
        "“ ”" to "quotes",
    )

    fun byCategory(category: Category): List<Snippet> = all.filter { it.category == category }

    /**
     * Snippets whose text or Romanized hint contains [query] (case-insensitive); a blank query
     * returns everything.
     */
    fun search(query: String): List<Snippet> {
        val q = query.trim()
        if (q.isEmpty()) return all
        val nq = DevanagariUnicodeComposer.normalizeDevanagari(q).lowercase()
        return all.filter {
            DevanagariUnicodeComposer.normalizeDevanagari(it.text).lowercase().contains(nq) || it.hint.lowercase().contains(nq)
        }
    }
}
