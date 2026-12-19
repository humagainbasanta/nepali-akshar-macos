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
 * Common English words used in Nepali-English code-switching. They are kept verbatim by
 * [RomanizedNepaliTransliterator]. Short words that are also frequent Romanized Nepali
 * (`ma`, `na`, `ta`, `la`, `ni`, `ho`, `ko`, `le`, `ra`, `xa`, `cha`, `ram`, `man`, `din`, `kam`,
 * `pani`, `ghar`, `bato`, `sathi`, ...) are deliberately excluded.
 */
internal object EnglishCodeSwitchWords {
    val words: Set<String> = """
        office meeting email mail gmail document documents website web update updates upgrade install
        phone mobile message messages sms school college university campus computer laptop internet wifi
        app apps link video videos photo photos file files number ok okay thanks thank thankyou sorry
        please hello hi hey bye goodbye yes no good nice bro sir madam check send call time date project
        code bug test server online offline facebook google youtube instagram tiktok twitter whatsapp
        viber messenger zoom password login logout account username profile settings setting download
        upload share post comment like likes group chat status story reel busy free cool super great
        awesome best happy sad ready done wait late fast slow news model version admin user support
        review task deadline budget invoice payment bill rent salary client order delivery market shop
        price offer sale ticket class exam result report team boss manager job work company party
        birthday weekend plan idea problem system data software hardware network database backup screen
        keyboard mouse printer charger charge battery camera selfie hotel restaurant menu coffee juice
        cake pizza burger doctor hospital bus taxi tv radio movie music song bank atm card cash dear friend
        friends welcome morning night congratulations congrats anyway actually basically seriously really
        maybe sure fine ai ui id mb gb km pm am
        reschedule schedule screenshot location submit push pull commit branch merge reset low high down
        drive folder cloud browser attachment forwarded cancelled confirmed pending approved feedback
        agenda calendar spreadsheet presentation signal adapter bluetooth hotspot router verify otp pin
        transfer wallet booking flight airport boarding luggage passport visa receipt discount refund
        warranty service shift leave holiday internship assignment syllabus lecture semester tuition
        scholarship hostel canteen pharmacy clinic ambulance prescription appointment emergency traffic
        parking petrol diesel helmet license pdf github android
    """.trimIndent().split(Regex("\\s+")).filter { it.isNotEmpty() }.toSet()
}
