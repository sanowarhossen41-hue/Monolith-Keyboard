package com.monolith.keyboard.bangla.phonetic

/**
 * Exact Kotlin port of Ridmik Keyboard's official phonetic engine (`PhoneticInputMethod.swift`
 * + `phonetic.json`, GPLv3), extended with Ridmik Android mobile conveniences (Bangla digits
 * `0-9` -> `০-৯`, `.` -> `।`, `|` -> `।`, `$` -> `৳`, `^` -> `ঁ`, `:` -> `ঃ`, and backtick
 * escape) so typing matches Ridmik Keyboard on Android.
 */
object RidmikPhoneticEngine {

    private const val MAX_MAPPING_WORD_SIZE = 4

    private val VOWELS: Set<Char> = setOf('a', 'e', 'i', 'I', 'o', 'O', 'u', 'U')
    private val LOWERCASE_NORMALIZE: Set<Char> = setOf(
        'A', 'B', 'C', 'E', 'F', 'P', 'X', 'K', 'L', 'M', 'V', 'Y', 'W', 'Q',
    )

    private val DIGITS: Map<Char, Char> = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯',
    )

    private val MAPPINGS: Map<String, String> = mapOf(
        "^a" to "আ",
        "^e" to "এ",
        "^i" to "ই",
        "^I" to "ঈ",
        "^o" to "অ",
        "^OI" to "ঐ",
        "^O" to "ও",
        "^OU" to "ঔ",
        "^rri" to "ঋ",
        "^u" to "উ",
        "^U" to "ঊ",
        "^w" to "ও",
        "^wa" to "ওয়া",
        "^io" to "ও",
        "a" to "া",
        "e" to "ে",
        "i" to "ি",
        "I" to "ী",
        "o" to "",
        "OI" to "ৈ",
        "O" to "ো",
        "OU" to "ৌ",
        "u" to "ু",
        "U" to "ূ",
        "b" to "ব",
        "bh" to "ভ",
        "c" to "চ",
        "ch" to "ছ",
        "d" to "দ",
        "dh" to "ধ",
        "D" to "ড",
        "Dh" to "ঢ",
        "f" to "ফ",
        "g" to "গ",
        "gh" to "ঘ",
        "gg" to "জ্ঞ",
        "h" to "হ",
        "j" to "জ",
        "jh" to "ঝ",
        "k" to "ক",
        "kh" to "খ",
        "l" to "ল",
        "m" to "ম",
        "n" to "ন",
        "N" to "ণ",
        "ng" to "ং",
        "Ng" to "ঙ",
        "NG" to "ঞ",
        "nj" to "ঞ্জ",
        "p" to "প",
        "ph" to "ফ",
        "r" to "র",
        "R" to "ড়",
        "Rh" to "ঢ়",
        "rri" to "ৃ",
        "ry" to "র\u200d্য",
        "s" to "স",
        "sh" to "শ",
        "S" to "শ",
        "Sh" to "ষ",
        "t" to "ত",
        "th" to "থ",
        "T" to "ট",
        "Th" to "ঠ",
        "TH" to "ৎ",
        "v" to "ভ",
        "w" to "ব",
        "x" to "এক্স",
        "y" to "য়",
        "z" to "য",
        "Z" to "্য",
        "kkh" to "ক্ষ",
        "hs" to "\u09CD\u200c",
        "vv" to "ঁ",
        "vvv" to "ঃ",
        "qq" to "ঁ",
        "cb" to "ঁ",
        "q" to "ক",
    )

    private val LIGATURES: Map<String, String> = mapOf(
        "ক" to "কটতণসলবষর",
        "গ" to "গনণমলবখধর",
        "ঘ" to "গনণমলবর",
        "ঙ" to "গকমঘ",
        "চ" to "চছঞ",
        "ছ" to "বশ",
        "জ" to "জবঝঞর",
        "ঞ" to "চজঝছ",
        "ট" to "টর",
        "ড" to "ডর",
        "ঢ" to "র",
        "ণ" to "খঢঠজ",
        "ত" to "তনমবণথর",
        "থ" to "বর",
        "দ" to "বদমভধর",
        "ধ" to "বনর",
        "ন" to "নদবমতসডটধথঠচ",
        "প" to "পলটতনসর",
        "ফ" to "লর",
        "ব" to "জদবলধর",
        "ভ" to "লর",
        "ম" to "নপফবভমলযর",
        "ল" to "লবমপকটডফধ",
        "শ" to "চলবনমছর",
        "ষ" to "কটণপমফঠ",
        "স" to "কটতনপফমলবখথরয",
        "হ" to "ণনমলবর",
        "ড়" to "গ",
        "ড়" to "গ",
    )

    private fun isVowel(c: Char): Boolean = c in VOWELS
    private fun areAllVowels(s: String): Boolean = s.isNotEmpty() && s.all { isVowel(it) }

    fun convert(input: String): String {
        if (input.isEmpty()) return input

        val wordArray = input.toCharArray()
        for (idx in wordArray.indices) {
            if (wordArray[idx] in LOWERCASE_NORMALIZE) {
                wordArray[idx] = wordArray[idx].lowercaseChar()
            }
        }

        val result = StringBuilder(input.length * 2)
        val length = wordArray.size
        var i = 0
        var canPossiblyJoin = false

        while (i < length) {
            val ch = wordArray[i]

            val digit = DIGITS[ch]
            if (digit != null) {
                result.append(digit)
                canPossiblyJoin = false
                i++
                continue
            }
            when (ch) {
                '`' -> {
                    canPossiblyJoin = false
                    i++
                    continue
                }
                '|' -> {
                    result.append('।')
                    canPossiblyJoin = false
                    i++
                    continue
                }
                '.' -> {
                    val prevDigit = i > 0 && wordArray[i - 1] in '0'..'9'
                    val nextDigit = i + 1 < length && wordArray[i + 1] in '0'..'9'
                    result.append(if (prevDigit && nextDigit) '.' else '।')
                    canPossiblyJoin = false
                    i++
                    continue
                }
                '$' -> {
                    result.append('৳')
                    canPossiblyJoin = false
                    i++
                    continue
                }
                '^' -> {
                    result.append('ঁ')
                    canPossiblyJoin = false
                    i++
                    continue
                }
                ':' -> {
                    result.append('ঃ')
                    canPossiblyJoin = false
                    i++
                    continue
                }
            }

            if (ch !in 'a'..'z' && ch !in 'A'..'Z') {
                result.append(ch)
                canPossiblyJoin = false
                i++
                continue
            }

            val atWordStart = i == 0 || (wordArray[i - 1] !in 'a'..'z' && wordArray[i - 1] !in 'A'..'Z')
            val prevIsVowel = !atWordStart && isVowel(wordArray[i - 1])

            val maxJ = minOf(MAX_MAPPING_WORD_SIZE, length - i)
            var matched = false

            for (j in maxJ downTo 1) {
                var key = String(wordArray, i, j)
                if (!key.all { it in 'a'..'z' || it in 'A'..'Z' }) continue

                val allVowels = areAllVowels(key) || ((key == "w" || key == "wa") && atWordStart) || key == "rri"

                if (!atWordStart && key == "o") {
                    if (prevIsVowel) {
                        key = "^O"
                    } else {
                        i += 1
                        canPossiblyJoin = false
                        matched = true
                        break
                    }
                } else if (allVowels && (atWordStart || !canPossiblyJoin)) {
                    key = "^$key"
                } else if (
                    j == 2 &&
                    length >= i + 3 &&
                    (prevIsVowel || atWordStart) &&
                    wordArray[i] == 'r' &&
                    wordArray[i + 1] == 'r' &&
                    (wordArray[i + 2] in 'a'..'z' || wordArray[i + 2] in 'A'..'Z') &&
                    !isVowel(wordArray[i + 2])
                ) {
                    result.append("র্")
                    canPossiblyJoin = false
                    i += 2
                    matched = true
                    break
                }

                if (canPossiblyJoin && key == "y") {
                    key = "z"
                }

                val value = MAPPINGS[key]
                if (value != null) {
                    if (canPossiblyJoin && result.isNotEmpty()) {
                        val last1 = result[result.length - 1].toString()
                        val last2 = if (result.length >= 2) result.substring(result.length - 2) else null
                        val firstVal = value.firstOrNull()
                        val allowed = (last2?.let { LIGATURES[it] }) ?: LIGATURES[last1]
                        val joins = key == "z" || (firstVal != null && allowed?.contains(firstVal) == true)
                        if (joins) {
                            result.append('্')
                        }
                    }
                    val isNonJoiningSign = key in setOf("hs", "vv", "vvv", "qq", "cb", "ng", "TH")
                    canPossiblyJoin = !allVowels && !isNonJoiningSign
                    result.append(value)
                    i += j
                    matched = true
                    break
                }
            }

            if (!matched) {
                result.append(ch)
                canPossiblyJoin = false
                i++
            }
        }

        return result.toString()
    }
}
