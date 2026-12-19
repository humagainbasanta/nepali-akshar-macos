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
 * Provisional built-in everyday-English starter list (~450 words in four frequency tiers) used by
 * [EnglishWordEngine] when no external `akshar_en_v1.tsv` (SCOWL) dictionary is loaded.
 * Capitalized entries are proper nouns.
 */
internal object EnglishStarterWords {

    val TIERS: List<Pair<Int, String>> = listOf(
        950 to """
            the be to of and a in that have i it for not on with he as you do at this but his by from
            they we say her she or an will my one all would there their what so up out if about who get
            which go me when make can like time no just him know take people into year your good some
            could them see other than then now look only come its over think also back after use two how
            our work first well way even new want because any these give day most us is are was were been
            has had did does am
        """,
        700 to """
            said got made went came told asked called tried used thought very really much many more here
            where why yes ok okay hello hi hey thanks thank please sorry sure fine great nice love happy
            today tomorrow yesterday tonight morning night week weekend month home house school office
            meeting email phone call message send sent reply later soon again still already always never
            something nothing anything everything someone everyone place life friend friends family name
            water food help need feel let put keep tell ask seem leave try mean find show same each those
            should may might must right left long little old great big small next last better best every
            done going doing being having coming
        """,
        450 to """
            hope wish wait stay arrive return bring buy sell pay cost price money bank card shop market
            store car bus train plane road street travel trip hotel room door window table chair bed
            computer laptop internet website app video photo music song movie book news paper letter
            question answer problem idea plan project team boss job company business class teacher student
            exam test result party birthday holiday festival weather rain sun hot cold warm early late fast
            slow easy hard bad worse worst beautiful pretty sad angry tired busy free ready important
            possible different second third red blue green black white color number three four five six
            seven eight nine ten hundred thousand man woman child children boy girl mother father brother
            sister son daughter wife husband tea coffee milk rice bread lunch dinner breakfast eat drink
            sleep walk run read write speak talk listen learn teach study play watch open close start stop
            finish begin understand remember forget believe welcome congratulations evening afternoon
            minute hour city country world government office online offline password account update
            download upload share check order delivery support service information address number
        """,
        250 to """
            Monday Tuesday Wednesday Thursday Friday Saturday Sunday January February March April May June
            July August September October November December Nepal Kathmandu Pokhara India English Nepali
            Google Facebook YouTube WhatsApp Viber Instagram receive believe definitely separate necessary
            tomorrow's weird friendship relationship beginning library government environment schedule
            calendar appointment document documents invoice payment budget report review deadline
            available interesting experience opportunity university college hospital doctor medicine
            health exercise mountain river village temple trekking tourism culture tradition language
            keyboard mobile charger battery screen camera selfie message messages notification settings
            profile status story comment like likes follow follower followers subscribe channel
            congrats anyway actually basically seriously probably maybe exactly absolutely certainly
            completely especially finally immediately recently usually quickly
        """,
    )

    /** `previous next weight` lines. */
    const val BIGRAMS: String = """
        thank you 100
        thanks for 60
        good morning 95
        good night 85
        good luck 70
        good evening 60
        happy birthday 100
        happy new 60
        new year 70
        how are 85
        are you 90
        see you 85
        you soon 50
        i am 90
        i will 70
        i have 70
        i think 60
        of the 90
        in the 90
        on the 70
        to the 70
        at the 60
        for the 60
        let me 70
        let us 50
        talk to 60
        on my 50
        my way 50
        no problem 60
        of course 60
        take care 80
        have a 70
        a good 50
        a nice 50
        best wishes 60
        very much 70
        can you 70
        do you 70
        will be 70
        it is 70
        this is 70
        send me 60
        call me 60
        please send 50
        what is 60
        how is 50
        miss you 60
        love you 70
    """
}
