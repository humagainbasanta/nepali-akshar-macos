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
 * A single suggestion produced by [RomanizedNepaliTransliterator] or [NepaliWordPredictor].
 *
 * @property text The text to commit if the user picks this candidate.
 * @property confidence A relative confidence in `[0.0, 1.0]`; candidates are returned best-first.
 * @property isAutoCommit `true` if the keyboard may commit this candidate automatically on space or
 *   punctuation. At most one candidate in a result list is marked as auto-commit.
 * @property isVerbatim `true` if [text] is the user's untouched Latin input (English word, URL,
 *   handle, code identifier, ...).
 */
data class TransliterationCandidate(
    val text: String,
    val confidence: Double,
    val isAutoCommit: Boolean,
    val isVerbatim: Boolean = false,
)
