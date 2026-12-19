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

/** Verb infinitives and the most frequent inflected forms (`~` = ZWJ for eyelash-ra). */
internal object LexiconVerbs {

    const val CORE_VERBS: String = """
# गर्नु (do)
गर्नु 700 garnu
गर्न 750 garna
गर्छु 750 garchhu garchu garxu
गर्छ 750 garchha garcha garxa
गर्छन् 600 garchhan garchan
गर्छौ 450 garchhau
गर्छौं 450 garchhaun
गर्दै 500 gardai
गर्दैछ 400 gardaichha
गर्दैछु 350 gardaichhu
गर्दिनँ 400 gardina
गर्दैन 550 gardaina
गर्दैनन् 300 gardainan
गरेँ 500 garen
गर्~यो 750 garyo
गरे 600 gare
गरिन् 400 garin
गर्~यौ 350 garyau
गर्~यौं 300 garyaun
गरेको 750 gareko
गरेका 550 gareka
गरेकी 400 gareki
गरेकाले 250 garekale
गर्ने 750 garne
गर्नेछ 400 garnechha
गर्नेछु 350 garnechhu
गर्नेछौं 250 garnechhaun
गर्नुहोस् 700 garnuhos garnuhosh
गर्नुहुन्छ 450 garnuhunchha
गर्नुभयो 500 garnubhayo
गर्नुभएको 400 garnubhaeko
गरिदिनु 400 garidinu
गरिदिनुहोस् 450 garidinuhos
गरिदिनुस् 300 garidinus
गरिदियो 350 garidiyo
गरिदिन्छु 300 garidinchhu
गर्नुपर्छ 600 garnuparchha garnuparcha garnuparxa
गर्नुपर्ने 450 garnuparne
गर्नुपर्~यो 350 garnuparyo
गर्नसक्छ 300 garnasakchha
गरौं 400 garaun garau
गर 450 gara
गरेर 650 garera
गरिन्छ 500 garinchha
गरिएको 500 garieko
गरियो 400 gariyo
गर्दा 500 garda
# जानु (go)
जानु 600 janu jaanu
जान 650 jaana jana
जान्छु 750 janchhu janchu janxu jaanchhu jaanchu
जान्छ 650 janchha jancha
जान्छन् 450 janchhan
जान्छौ 350 janchhau
जान्छौं 300 janchhaun
जाँदै 400 jadai jaandai
जाँदैन 400 jadaina
जाँदिनँ 300 jadina
गएँ 500 gaen
गयो 650 gayo
गए 550 gaye gae
गइन् 350 gain
गएको 600 gaeko gayeko
गएका 400 gaeka
जाने 550 jane
जानेछु 300 janechhu
जानुहोस् 450 januhos
जानुहुन्छ 400 januhunchha januhuncha
जानुभयो 400 janubhayo
गएर 450 gaera gayera
जाऊ 300 jau
जाऊँ 350 jaun
जाऔं 300 jaaun
जानुपर्छ 400 januparchha
# आउनु (come)
आउनु 550 aaunu aunu
आउन 600 aauna auna
आउँछु 600 aauchhu aunchhu aauchu auchu aunchu
आउँछ 600 aauchha aunchha auchha aucha
आउँछन् 400 aauchhan
आउँदै 400 aaudai
आउँदैन 400 aaudaina audaina
आएँ 400 aaen
आयो 650 aayo ayo
आए 500 aaye aae
आइन् 300 aain
आएको 600 aaeko aayeko
आएका 400 aaeka
आएर 400 aaera aayera
आउने 550 aaune aune
आउनुहोस् 500 aaunuhos aunuhos
आउनुभयो 400 aaunubhayo
आउनुहुन्छ 350 aaunuhunchha
आऊ 300 aau
आइपुग्यो 300 aaipugyo
# खानु (eat)
खानु 450 khanu
खान 550
खान्छु 550 khanchhu khanchu khanxu
खान्छ 450 khanchha
खान्छन् 300 khanchhan
खाँदै 300 khadai
खाँदिनँ 250 khadina
खाएँ 400 khaen
खायो 450 khayo
खाए 350 khaye
खाएको 450 khaeko khayeko
खाएर 400 khaera khayera
खाने 500 khane
खानुहोस् 450 khanuhos
खानुहुन्छ 350 khanuhunchha khanuhuncha
खानुभयो 400 khanubhayo
खाऊ 250 khau
खाऊँ 300 khaun
# बस्नु (sit, stay)
बस्नु 350 basnu
बस्न 400 basna
बस्छु 400 baschhu baschu
बस्छ 350 baschha
बस्नुहोस् 450 basnuhos
बस्यो 300 basyo
बसेको 400 baseko
बस्ने 400 basne
# भन्नु (say)
भन्नु 350 bhannu
भन्न 400 bhanna
भन्छु 400 bhanchhu
भन्छ 500 bhanchha bhancha
भन्छन् 450 bhanchhan
भन्यो 450 bhanyo
भनेको 550 bhaneko
भन्नुभयो 450 bhannubhayo
भन्नुहोस् 400 bhannuhos
भनिन् 300 bhanin
भनिन्छ 400 bhaninchha
भन्दै 450 bhandai
भनाइ 300 bhanai
# दिनु (give)
दिनु 400 dinu
दिन्छु 400 dinchhu
दिन्छ 400 dinchha
दियो 450 diyo
दिएँ 300 dien
दिएको 450 dieko
दिने 450 dine
दिनुहोस् 500 dinuhos
दिनुभयो 350 dinubhayo
दिँदै 250 didai
दिनुस् 300 dinus
# लिनु (take)
लिनु 350 linu
लिन 400 lina
लिन्छु 350 linchhu
लिन्छ 350 linchha
लियो 400 liyo
लिएको 400 lieko
लिने 400 line
लिनुहोस् 400 linuhos
लिएर 400 liera
"""

    const val COMMON_VERBS: String = """
# हेर्नु (look)
हेर्नु 350 hernu
हेर्न 450 herna
हेर्छु 400 herchhu
हेर्छ 300 herchha
हेर्~यो 300 heryo
हेरेको 350 hereko
हेर्नुहोस् 450 hernuhos
हेर 300 hera
हेरौं 200 heraun
हेर्दै 300 herdai
# सुन्नु (listen)
सुन्नु 300 sunnu
सुन्न 350 sunna
सुन्छु 300 sunchhu
सुन्यो 300 sunyo
सुनेको 350 suneko
सुन्नुहोस् 350 sunnuhos
# बोल्नु (speak)
बोल्नु 300 bolnu
बोल्न 400 bolna
बोल्छु 350 bolchhu
बोल्छ 300 bolchha
बोल्यो 300 bolyo
बोलेको 350 boleko
बोल्नुहोस् 300 bolnuhos
बोल्दै 300 boldai
# पढ्नु (read, study)
पढ्नु 400 padhnu
पढ्न 450 padhna
पढ्छु 400 padhchhu padchu
पढ्छ 350 padhchha
पढ्यो 300 padhyo
पढेको 400 padheko
पढ्ने 400 padhne
पढ्दै 300 padhdai
पढाइ 400 padhai
पढ्नुहोस् 300 padhnuhos
# लेख्नु (write)
लेख्नु 350 lekhnu
लेख्न 400 lekhna
लेख्छु 350 lekhchhu
लेख्यो 300 lekhyo
लेखेको 400 lekheko
लेख्ने 350 lekhne
लेख 400 lekh
लेखिएको 300 lekhieko
लेख्नुहोस् 300 lekhnuhos
# सिक्नु (learn)
सिक्नु 300 siknu
सिक्न 400 sikna
सिक्छु 300 sikchhu
सिकेको 300 sikeko
सिकाइ 300 sikai
सिकाउँछु 200 sikauchhu
# बुझ्नु (understand)
बुझ्नु 300 bujhnu
बुझ्न 350 bujhna
बुझ्छु 350 bujhchhu bujhchu
बुझेँ 300 bujhen
बुझ्यो 300 bujhyo
बुझेको 350 bujheko
बुझिनँ 300 bujhina
बुझ्दिनँ 250 bujhdina
बुझाउन 250 bujhauna
# चाहनु (want), सक्नु (can), पाउनु (get)
चाहनु 350 chahanu
चाहन्छु 500 chahanchhu chahanchu
चाहन्छ 400 chahanchha
चाहनुहुन्छ 350 chahanuhunchha
चाहेको 350 chaheko
चाहियो 400 chahiyo
चाहिन्छ 700 chahinchha chahincha chahinxa
चाहिँदैन 350 chahidaina
चाहिने 350 chahine
सक्छु 450 sakchhu sakchu
सक्छ 500 sakchha sakcha
सक्छन् 350 sakchhan
सक्दिनँ 300 sakdina
सक्दैन 400 sakdaina
सक्यो 350 sakyo
सकेन 300 sakena
सकेको 350 sakeko
सकिँदैन 250 sakidaina
सक्ने 400 sakne
सकियो 300 sakiyo
सकिन्छ 500 sakinchha
हुनसक्छ 400 hunasakchha hunsakchha
पाउनु 300 paunu
पाउन 350 pauna
पाउँछु 300 pauchhu
पाउँछ 300 pauchha
पायो 400 payo
पाएँ 300 paen
पाएको 400 paeko
पाउने 350 paune
# पर्नु (have to, fall), लाग्नु (feel, seem)
पर्नु 350 parnu
पर्छ 700 parchha parcha
पर्दैन 500 pardaina
पर्~यो 500 paryo
पर्ने 450 parne
लाग्नु 350 lagnu
लाग्छ 550 lagchha lagcha
लाग्यो 500 lagyo
लागेको 400 lageko
लाग्दैन 300 lagdaina
लाग्ने 300 lagne
# राख्नु, ल्याउनु, पठाउनु
राख्नु 300 rakhnu
राख्न 350 rakhna
राख्छु 300 rakhchhu
राख्यो 300 rakhyo
राखेको 350 rakheko
राख्नुहोस् 350 rakhnuhos
राख 250 rakha
ल्याउनु 300 lyaunu
ल्याउन 300 lyauna
ल्याउँछु 250 lyauchhu
ल्यायो 300 lyayo
ल्याएको 300 lyaeko
ल्याउनुहोस् 300 lyaunuhos
पठाउनु 300 pathaunu
पठाउन 350 pathauna
पठाउँछु 300 pathauchhu
पठायो 300 pathayo
पठाएको 350 pathaeko
पठाऊ 400 pathau pathaau
पठाइदिनुहोस् 300 pathaidinuhos
पठाइदिनु 250 pathaidinu
"""

    const val MORE_VERBS: String = """
खेल्नु 250 khelnu
खेल्न 300 khelna
खेल्छु 250 khelchhu
खेलेको 250 kheleko
सुत्नु 250 sutnu
सुत्न 300 sutna
सुत्छु 250 sutchhu
सुतेको 250 suteko
उठ्नु 250 uthnu
उठ्न 250 uthna
उठ्छु 200 uthchhu
उठ्यो 250 uthyo
उठेको 200 utheko
हिँड्नु 250 hidnu
हिँड्न 300 hidna
हिँड्छु 200 hidchhu
हिँड्दै 200 hiddai
किन्नु 250 kinnu
किन्न 350 kinna
किन्छु 300 kinchhu
किन्यो 250 kinyo
किनेको 300 kineko
बेच्न 300 bechna
बेचेको 250 becheko
बनाउनु 300 banaunu
बनाउन 400 banauna
बनाउँछु 250 banauchhu
बनायो 350 banayo
बनाएको 400 banaeko
बनाउने 300 banaune
चलाउन 300 chalauna
चलाउँछु 200 chalauchhu
चलाएको 250 chalaeko
सोध्न 300 sodhna
सोध्छु 250 sodhchhu
सोध्यो 250 sodhyo
सोधेको 250 sodheko
सोध्नुहोस् 250 sodhnuhos
भेट्न 350 bhetna
भेट्छु 250 bhetchhu
भेट्यो 250 bhetyo
भेटेको 250 bheteko
भेट 400 bhet
भेटघाट 300 bhetghat
सम्झनु 250 samjhanu
सम्झन्छु 250 samjhanchhu
सम्झना 350 samjhana
बिर्सनु 200 birsanu
बिर्सेँ 250 birsen
बिर्सियो 250 birsiyo
माग्न 250 magna
माग्छु 200 magchhu
मागेको 250 mageko
पिउनु 300 piunu
पिउन 250 piuna
पिउने 450 piune
पिउनुहोस् 350 piunuhos
पिउँछु 250 piuchhu
पियो 200 piyo
पिएको 200 pieko
धुन 200 dhuna
धुन्छु 200 dhunchhu
रुन 200 runa
रोयो 200 royo
हाँस्न 200 hasna
हाँसो 300 haso
फर्कन 300 pharkana farkana
फर्केँ 250 pharken
फर्कियो 250 pharkiyo
फर्केको 250 pharkeko
पुग्न 300 pugna
पुग्छु 250 pugchhu
पुग्यो 400 pugyo
पुगेको 350 pugeko
पुगेँ 250 pugen
छोड्न 250 chhodna
छोड्यो 250 chhodyo
छोडेको 250 chhodeko
छोड 200 chhoda
खोल्न 250 kholna
खोल्यो 200 kholyo
खोलेको 200 kholeko
खोल्नुहोस् 250 kholnuhos
पर्खनुहोस् 300 parkhanuhos
पर्ख 250 parkha
सोच्न 250 sochna
सोच्छु 250 sochchhu sochchu
सोचेको 300 socheko
सोच 300 soch
मिल्नु 300 milnu
मिल्छ 350 milchha
मिलेको 300 mileko
मिलाउनु 250 milaunu
बाँच्न 200 banchna
मर्~यो 200 maryo
चिन्नु 200 chinnu
चिन्छु 250 chinchhu
चिनेको 250 chineko
जान्दछु 250 jandachhu
जान्दिनँ 250 jandina
जानेको 250 janeko
बताउनु 250 bataunu
बताउँछु 250 batauchhu
बतायो 300 batayo
बताउनुहोस् 300 bataunuhos
देखाउनु 250 dekhaunu
देखायो 250 dekhayo
देखाउनुहोस् 250 dekhaunuhos
देख्नु 350 dekhnu
देख्छु 250 dekhchhu
देख्यो 250 dekhyo
देखेको 300 dekheko
देखिन्छ 400 dekhinchha
बढ्यो 300 badhyo
बढेको 300 badheko
घट्यो 250 ghatyo
थाल्यो 250 thalyo
जित्यो 250 jityo
हार्~यो 200 haryo
कमाउन 250 kamauna
तिर्न 250 tirna
बचाउन 250 bachauna
चढ्न 200 chadhna
झर्~यो 200 jharyo
नुहाउन 200 nuhauna
लगाउन 250 lagauna
लगायो 200 lagayo
पुर्~याउन 250 puryauna
गराउन 250 garauna
घुम्न 350 ghumna
घुम्नु 250 ghumnu
कुर्नु 200 kurnu
कुर्छु 200 kurchhu
बोलाउनुहोस् 250 bolaunuhos
पकाउनु 200 pakaunu
पकाएको 200 pakaeko
प्रयास 400 prayas
कोसिस 350 kosis koshish
"""
}
