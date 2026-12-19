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
 * An editor-agnostic edit produced by [DevanagariUnicodeComposer.compose].
 *
 * The host input method must first delete [deleteCharsBeforeCursor] UTF-16 code units immediately
 * before the cursor and then insert [insertText] at the cursor. Applying the action to the text
 * `precedingText` therefore yields `precedingText.dropLast(deleteCharsBeforeCursor) + insertText`.
 */
data class ComposeAction(val deleteCharsBeforeCursor: Int, val insertText: String)
