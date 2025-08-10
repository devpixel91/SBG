package com.vik.sbg.util

import android.util.Log

/**
 * Utility class for transliterating Hinglish (English characters) to Hindi
 * This allows users to type in English and search in Hindi content
 */
object HinglishTransliterator {
    
    private const val TAG = "HinglishTransliterator"
    
    // Enhanced mapping of English characters to Hindi characters
    private val englishToHindiMap = mapOf(
        // Vowels
        "a" to "अ", "aa" to "आ", "A" to "आ", "i" to "इ", "ii" to "ई", "I" to "ई",
        "u" to "उ", "uu" to "ऊ", "U" to "ऊ", "e" to "ए", "ai" to "ऐ", "o" to "ओ", "au" to "औ",
        
        // Consonants
        "k" to "क", "kh" to "ख", "g" to "ग", "gh" to "घ", "ng" to "ङ",
        "ch" to "च", "chh" to "छ", "j" to "ज", "jh" to "झ", "ny" to "ञ",
        "t" to "त", "th" to "थ", "d" to "द", "dh" to "ध", "n" to "न",
        "p" to "प", "ph" to "फ", "b" to "ब", "bh" to "भ", "m" to "म",
        "y" to "य", "r" to "र", "l" to "ल", "v" to "व", "w" to "व",
        "sh" to "श", "s" to "स", "h" to "ह", "ksh" to "क्ष", "tr" to "त्र", "gy" to "ज्ञ",
        
        // Special characters
        "r" to "र", "l" to "ल", "v" to "व", "w" to "व",
        
        // Numbers
        "0" to "०", "1" to "१", "2" to "२", "3" to "३", "4" to "४",
        "5" to "५", "6" to "६", "7" to "७", "8" to "८", "9" to "९"
    )
    
    // Special combinations that need to be handled first (longer combinations first)
    private val specialCombinations = listOf(
        "ksh", "chh", "th", "dh", "ph", "bh", "gh", "kh", "ng", "ny", "tr", "gy",
        "aa", "ii", "uu", "ai", "au"
    )
    
    // Common search terms mapping for better search results
    private val commonSearchTerms = mapOf(
        "karmanye" to "कर्मण्येव",
        "karmanye wadhi" to "कर्मण्येवाधिकारस्ते",
        "karmanye wadhi kar" to "कर्मण्येवाधिकारस्ते",
        "dharm" to "धर्म",
        "dharma" to "धर्म",
        "yog" to "योग",
        "yoga" to "योग",
        "bhagwat" to "भगवत",
        "bhagwat geeta" to "भगवत गीता",
        "geeta" to "गीता",
        "krishna" to "कृष्ण",
        "arjun" to "अर्जुन",
        "arjuna" to "अर्जुन",
        "dhrutarashtra" to "धृतराष्ट्र",
        "dhrutarashtra uwach" to "धृतराष्ट्र उवाच",
        "dharmakshetre" to "धर्मक्षेत्रे",
        "kurukshetre" to "कुरुक्षेत्रे",
        "mam" to "माम्",
        "mam partha" to "माम् पार्थ",
        "partha" to "पार्थ",
        "sanjay" to "सञ्जय",
        "sanjay uwach" to "सञ्जय उवाच",
        "raj" to "राज",
        "raja" to "राजा",
        "dhruv" to "ध्रुव",
        "dhruva" to "ध्रुव",
        "nishchay" to "निश्चय",
        "nishchaya" to "निश्चय",
        "karm" to "कर्म",
        "karma" to "कर्म",
        "gyan" to "ज्ञान",
        "gyana" to "ज्ञान",
        "bhakti" to "भक्ति",
        "moksh" to "मोक्ष",
        "moksha" to "मोक्ष",
        "mukti" to "मुक्ति",
        "atma" to "आत्मा",
        "atman" to "आत्मन्",
        "paramatma" to "परमात्मा",
        "ishwar" to "ईश्वर",
        "ishwara" to "ईश्वर",
        "brahm" to "ब्रह्म",
        "brahma" to "ब्रह्म",
        "vishnu" to "विष्णु",
        "shiv" to "शिव",
        "shiva" to "शिव",
        "devi" to "देवी",
        "deva" to "देव",
        "rishi" to "ऋषि",
        "muni" to "मुनि",
        "sadhu" to "साधु",
        "sant" to "संत",
        "guru" to "गुरु",
        "shishya" to "शिष्य",
        "vidya" to "विद्या",
        "avidya" to "अविद्या",
        "maya" to "माया",
        "prakriti" to "प्रकृति",
        // Famous verses
        "yada yada hi dharmasya" to "यदा यदा हि धर्मस्य",
        "yada yada dharmasya" to "यदा यदा धर्मस्य",
        "yada yada hi" to "यदा यदा हि",
        "dharmasya glanir" to "धर्मस्य ग्लानिर्",
        "dharmasya glanir bhavati" to "धर्मस्य ग्लानिर्भवति",
        "abhyutthanam adharmasya" to "अभ्युत्थानमधर्मस्य",
        "tada atmanam srijamyaham" to "तदात्मानं सृजाम्यहम्",
        // Additional variations
        "yada yada" to "यदा यदा",
        "dharmasya" to "धर्मस्य",
        "glanir bhavati" to "ग्लानिर्भवति",
        "abhyutthanam" to "अभ्युत्थानम्",
        "adharmasya" to "अधर्मस्य",
        "tada atmanam" to "तदात्मानं",
        "srijamyaham" to "सृजाम्यहम्"
    )
    
    /**
     * Transliterates Hinglish text to Hindi
     * @param hinglishText The text in English characters
     * @return The transliterated Hindi text
     */
    fun transliterate(hinglishText: String): String {
        if (hinglishText.isEmpty()) return hinglishText
        
        var result = hinglishText.lowercase().trim()
        
        // First check for common search terms
        for ((hinglish, hindi) in commonSearchTerms) {
            if (result.contains(hinglish)) {
                result = result.replace(hinglish, hindi)
            }
        }
        
        var i = 0
        while (i < result.length) {
            var found = false
            
            // Check for special combinations first
            for (combination in specialCombinations) {
                if (i + combination.length <= result.length && 
                    result.substring(i, i + combination.length) == combination) {
                    val hindiChar = englishToHindiMap[combination]
                    if (hindiChar != null) {
                        result = result.substring(0, i) + hindiChar + result.substring(i + combination.length)
                        i += hindiChar.length
                        found = true
                        break
                    }
                }
            }
            
            // If no special combination found, check for single characters
            if (!found && i < result.length) {
                val char = result[i]
                val hindiChar = englishToHindiMap[char.toString()]
                if (hindiChar != null) {
                    result = result.substring(0, i) + hindiChar + result.substring(i + 1)
                    i += hindiChar.length
                } else {
                    i++
                }
            }
        }
        
        Log.d(TAG, "Transliterated: '$hinglishText' -> '$result'")
        return result
    }
    
    /**
     * Checks if the given text contains Hinglish characters (English letters)
     * @param text The text to check
     * @return true if the text contains English characters, false otherwise
     */
    fun containsHinglish(text: String): Boolean {
        return text.any { it.isLetter() && it.code < 128 }
    }
    
    /**
     * Creates search queries for both original text and transliterated text
     * @param query The search query
     * @return List of search queries (original + transliterated if applicable)
     */
    fun createSearchQueries(query: String): List<String> {
        val queries = mutableListOf(query)
        
        // Check common search terms first
        val lowerQuery = query.lowercase()
        for ((hinglish, hindi) in commonSearchTerms) {
            if (lowerQuery.contains(hinglish.lowercase())) {
                queries.add(hindi)
                queries.add(hinglish)
            }
        }
        
        // If query contains Hinglish, add transliterated version
        if (containsHinglish(query)) {
            val transliterated = transliterate(query)
            if (transliterated != query) {
                queries.add(transliterated)
            }
        }
        
        // If query is in Hindi, add Hinglish version for reverse search
        if (!containsHinglish(query) && query.isNotEmpty()) {
            val hinglishVersion = createHinglishVersion(query)
            if (hinglishVersion != query) {
                queries.add(hinglishVersion)
            }
        }
        
        // Add common variations
        if (lowerQuery.contains("karmanye") || lowerQuery.contains("कर्मण्येव")) {
            queries.add("कर्मण्येवाधिकारस्ते")
            queries.add("karmanye wadhi kar")
        }
        
        if (lowerQuery.contains("dharm") || lowerQuery.contains("धर्म")) {
            queries.add("धर्मक्षेत्रे")
            queries.add("dharmakshetre")
        }
        
        return queries.distinct()
    }
    
    /**
     * Creates a simplified Hinglish version of Hindi text
     * This is a basic implementation and can be enhanced
     */
    private fun createHinglishVersion(hindiText: String): String {
        var result = hindiText
        
        // Basic reverse mappings for common characters
        val reverseMap = mapOf(
            "अ" to "a", "आ" to "aa", "इ" to "i", "ई" to "ii", "उ" to "u", "ऊ" to "uu",
            "ए" to "e", "ऐ" to "ai", "ओ" to "o", "औ" to "au",
            "क" to "k", "ख" to "kh", "ग" to "g", "घ" to "gh", "ङ" to "ng",
            "च" to "ch", "छ" to "chh", "ज" to "j", "झ" to "jh", "ञ" to "ny",
            "त" to "t", "थ" to "th", "द" to "d", "ध" to "dh", "न" to "n",
            "प" to "p", "फ" to "ph", "ब" to "b", "भ" to "bh", "म" to "m",
            "य" to "y", "र" to "r", "ल" to "l", "व" to "v", "श" to "sh",
            "स" to "s", "ह" to "h", "क्ष" to "ksh", "त्र" to "tr", "ज्ञ" to "gy"
        )
        
        for ((hindi, english) in reverseMap) {
            result = result.replace(hindi, english)
        }
        
        return result
    }
}
