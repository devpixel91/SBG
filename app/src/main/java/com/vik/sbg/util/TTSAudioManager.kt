package com.vik.sbg.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TTSAudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "TTSAudioManager"
        private const val UTTERANCE_SANSKRIT = "shlok_sanskrit"
        private const val UTTERANCE_HINDI = "shlok_hindi"
        private const val UTTERANCE_PRACTICAL = "shlok_practical"
    }
    
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false
    private var currentShlokText = ""
    private var currentHindiText = ""
    private var currentPracticalText = ""
    private var currentChapter = 0
    private var currentShlokNumber = 0
    
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()
    
    private val _currentLanguage = MutableStateFlow("sa-IN") // Sanskrit by default
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()
    
    private val _availableLanguages = MutableStateFlow<List<String>>(emptyList())
    val availableLanguages: StateFlow<List<String>> = _availableLanguages.asStateFlow()
    
    private val _currentAudioType = MutableStateFlow(AudioType.SANSKRIT)
    val currentAudioType: StateFlow<AudioType> = _currentAudioType.asStateFlow()
    
    enum class AudioType {
        SANSKRIT,   // Original Sanskrit shlok
        HINDI,      // Hindi translation
        PRACTICAL   // Practical meaning
    }
    
    init {
        initializeTTS()
    }
    
    private fun initializeTTS() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                _isReady.value = true
                setupTTS()
                Log.d(TAG, "TTS initialized successfully")
            } else {
                Log.e(TAG, "TTS initialization failed with status: $status")
                _isReady.value = false
            }
        }
    }
    
    private fun setupTTS() {
        textToSpeech?.let { tts ->
            // Try to set language to Sanskrit first
            var result = tts.setLanguage(Locale("sa", "IN"))
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Sanskrit language not available, trying Hindi")
                result = tts.setLanguage(Locale("hi", "IN"))
                
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w(TAG, "Hindi language not available, trying English")
                    tts.setLanguage(Locale.US)
                }
            }
            
            // Set speech rate (speed) - slower for Sanskrit
            tts.setSpeechRate(0.7f) // Slower for better Sanskrit pronunciation
            
            // Set pitch
            tts.setPitch(1.0f)
            
            // Set utterance progress listener
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    Log.d(TAG, "TTS started for utterance: $utteranceId")
                    _isPlaying.value = true
                }
                
                override fun onDone(utteranceId: String?) {
                    Log.d(TAG, "TTS completed for utterance: $utteranceId")
                    _isPlaying.value = false
                }
                
                override fun onError(utteranceId: String?) {
                    Log.e(TAG, "TTS error for utterance: $utteranceId")
                    _isPlaying.value = false
                }
            })
            
            // Get available languages
            updateAvailableLanguages()
        }
    }
    
    private fun updateAvailableLanguages() {
        textToSpeech?.let { tts ->
            val languages = mutableListOf<String>()
            
            // Prioritize Sanskrit and Indian languages
            val languageCodes = listOf(
                "sa-IN", // Sanskrit (India) - Primary
                "hi-IN", // Hindi (India) - Secondary
                "en-US", // English (US) - Fallback
                "en-IN", // English (India)
                "bn-IN", // Bengali (if available)
                "gu-IN", // Gujarati (if available)
                "kn-IN", // Kannada (if available)
                "ml-IN", // Malayalam (if available)
                "mr-IN", // Marathi (if available)
                "pa-IN", // Punjabi (if available)
                "ta-IN", // Tamil (if available)
                "te-IN"  // Telugu (if available)
            )
            
            for (code in languageCodes) {
                val locale = parseLocale(code)
                val result = tts.isLanguageAvailable(locale)
                if (result == TextToSpeech.LANG_AVAILABLE || 
                    result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                    result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE) {
                    languages.add(code)
                }
            }
            
            _availableLanguages.value = languages
            Log.d(TAG, "Available languages: $languages")
        }
    }
    
    private fun parseLocale(localeString: String): Locale {
        return try {
            val parts = localeString.split("-")
            if (parts.size >= 2) {
                Locale(parts[0], parts[1])
            } else {
                Locale(localeString)
            }
        } catch (e: Exception) {
            Locale.US
        }
    }
    
    // Initialize content without playing - called when component is created
    fun initializeContent(
        chapter: Int, 
        shlokNumber: Int, 
        shlokText: String,
        hindiText: String = "",
        practicalText: String = ""
    ) {
        currentChapter = chapter
        currentShlokNumber = shlokNumber
        currentShlokText = shlokText
        currentHindiText = hindiText
        currentPracticalText = practicalText
        
        Log.d(TAG, "Initialized audio content:")
        Log.d(TAG, "Sanskrit text: ${shlokText.take(50)}...")
        Log.d(TAG, "Hindi text: ${hindiText.take(50)}...")
        Log.d(TAG, "Practical text: ${practicalText.take(50)}...")
        Log.d(TAG, "Has Hindi: ${hindiText.isNotEmpty()}")
        Log.d(TAG, "Has Practical: ${practicalText.isNotEmpty()}")
    }
    
    fun playShlokAudio(chapter: Int, shlokNumber: Int, shlokText: String) {
        playAudio(chapter, shlokNumber, shlokText, "", "", AudioType.SANSKRIT)
    }
    
    fun playShlokAudioWithTranslations(
        chapter: Int, 
        shlokNumber: Int, 
        shlokText: String,
        hindiText: String = "",
        practicalText: String = ""
    ) {
        currentChapter = chapter
        currentShlokNumber = shlokNumber
        currentShlokText = shlokText
        currentHindiText = hindiText
        currentPracticalText = practicalText
        
        Log.d(TAG, "Initialized audio content:")
        Log.d(TAG, "Sanskrit text: ${shlokText.take(50)}...")
        Log.d(TAG, "Hindi text: ${hindiText.take(50)}...")
        Log.d(TAG, "Practical text: ${practicalText.take(50)}...")
        Log.d(TAG, "Has Hindi: ${hindiText.isNotEmpty()}")
        Log.d(TAG, "Has Practical: ${practicalText.isNotEmpty()}")
        
        // Don't auto-play - just initialize content
    }
    
    fun playAudioType(audioType: AudioType) {
        if (!isInitialized) {
            Log.w(TAG, "TTS not initialized yet")
            return
        }
        
        val text = when (audioType) {
            AudioType.SANSKRIT -> currentShlokText
            AudioType.HINDI -> currentHindiText
            AudioType.PRACTICAL -> currentPracticalText
        }
        
        if (text.isNotEmpty()) {
            // Update the current audio type state immediately
            _currentAudioType.value = audioType
            playAudio(currentChapter, currentShlokNumber, text, currentHindiText, currentPracticalText, audioType)
        } else {
            Log.w(TAG, "No text available for audio type: $audioType")
            // Don't update the audio type if no text is available
            // Keep the current audio type unchanged
        }
    }
    
    private fun playAudio(
        chapter: Int, 
        shlokNumber: Int, 
        text: String, 
        hindiText: String,
        practicalText: String,
        audioType: AudioType
    ) {
        if (!isInitialized) {
            Log.w(TAG, "TTS not initialized yet")
            return
        }
        
        try {
            currentChapter = chapter
            currentShlokNumber = shlokNumber
            // Don't overwrite the original Sanskrit text - keep it preserved
            // currentShlokText = text  // REMOVED THIS LINE
            currentHindiText = hindiText
            currentPracticalText = practicalText
            _currentAudioType.value = audioType
            
            // Stop any current playback
            stopAudio()
            
            // Prepare the text for TTS
            val preparedText = prepareTextForTTS(text, audioType)
            
            // Set appropriate language for the audio type
            setLanguageForAudioType(audioType)
            
            val utteranceId = when (audioType) {
                AudioType.SANSKRIT -> UTTERANCE_SANSKRIT
                AudioType.HINDI -> UTTERANCE_HINDI
                AudioType.PRACTICAL -> UTTERANCE_PRACTICAL
            }
            
            Log.d(TAG, "Playing ${audioType.name} audio: Chapter $chapter, Shlok $shlokNumber")
            Log.d(TAG, "Text: $preparedText")
            
            // Speak the text
            textToSpeech?.speak(
                preparedText,
                TextToSpeech.QUEUE_FLUSH,
                null,
                utteranceId
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Error playing audio: ${e.message}")
            _isPlaying.value = false
        }
    }
    
    private fun setLanguageForAudioType(audioType: AudioType) {
        textToSpeech?.let { tts ->
            val locale = when (audioType) {
                AudioType.SANSKRIT -> {
                    // Reset to default settings for Sanskrit
                    tts.setSpeechRate(0.7f)
                    tts.setPitch(1.0f)
                    // Try Sanskrit first, fallback to Hindi
                    var result = tts.setLanguage(Locale("sa", "IN"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(Locale("hi", "IN"))
                        "hi-IN"
                    } else {
                        "sa-IN"
                    }
                }
                AudioType.HINDI -> {
                    // Reset to default settings for Hindi
                    tts.setSpeechRate(0.7f)
                    tts.setPitch(1.0f)
                    tts.setLanguage(Locale("hi", "IN"))
                    "hi-IN"
                }
                AudioType.PRACTICAL -> {
                    // For practical meaning, use Hindi with conversational settings
                    var result = tts.setLanguage(Locale("hi", "IN"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(Locale.US)
                        "en-US"
                    } else {
                        // Set conversational speech rate and pitch for practical meaning
                        tts.setSpeechRate(0.8f) // Slightly faster for conversation
                        tts.setPitch(1.1f) // Slightly higher pitch for more engaging speech
                        "hi-IN"
                    }
                }
            }
            _currentLanguage.value = locale
        }
    }
    
    private fun prepareTextForTTS(text: String, audioType: AudioType): String {
        return when (audioType) {
            AudioType.SANSKRIT -> {
                // Clean Sanskrit text for better pronunciation and remove shlok numbers
                text.replace(Regex("[॥॥]"), "") // Remove Sanskrit punctuation
                    .replace(Regex("[।॥]"), ".") // Replace Sanskrit punctuation with periods
                    .replace(Regex("\\d+\\s*॥"), "") // Remove shlok numbers like "1 ॥", "2 ॥", etc.
                    .replace(Regex("\\d+\\s*।"), "") // Remove shlok numbers like "1 ।", "2 ।", etc.
                    .replace(Regex("\\d+$"), "") // Remove numbers at the end
                    .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
                    .trim()
            }
            AudioType.HINDI -> {
                // Clean Hindi text
                text.replace(Regex("[।॥]"), ".") // Replace Hindi punctuation
                    .replace(Regex("\\d+\\s*।"), "") // Remove numbers with punctuation
                    .replace(Regex("\\d+$"), "") // Remove numbers at the end
                    .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
                    .trim()
            }
            AudioType.PRACTICAL -> {
                // Clean practical meaning text to make it sound more natural and conversational
                text.replace(Regex("[।॥]"), ".") // Replace punctuation
                    .replace(Regex("\\d+\\s*।"), "") // Remove numbers with punctuation
                    .replace(Regex("\\d+$"), "") // Remove numbers at the end
                    .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
                    // Remove common headings and labels that make it sound robotic
                    .replace(Regex("(?i)उदाहरण\\s*:?\\s*"), "") // Remove "उदाहरण:" or "उदाहरण"
                    .replace(Regex("(?i)जीवन के सबक\\s*:?\\s*"), "") // Remove "जीवन के सबक:" or "जीवन के सबक"
                    .replace(Regex("(?i)व्यावहारिक अर्थ\\s*:?\\s*"), "") // Remove "व्यावहारिक अर्थ:" or "व्यावहारिक अर्थ"
                    .replace(Regex("(?i)प्रैक्टिकल मीनिंग\\s*:?\\s*"), "") // Remove "प्रैक्टिकल मीनिंग:" or "प्रैक्टिकल मीनिंग"
                    .replace(Regex("(?i)सीख\\s*:?\\s*"), "") // Remove "सीख:" or "सीख"
                    .replace(Regex("(?i)सबक\\s*:?\\s*"), "") // Remove "सबक:" or "सबक"
                    .replace(Regex("(?i)महत्व\\s*:?\\s*"), "") // Remove "महत्व:" or "महत्व"
                    .replace(Regex("(?i)अर्थ\\s*:?\\s*"), "") // Remove "अर्थ:" or "अर्थ"
                    // Add natural pauses and conversational flow
                    .replace(Regex("\\.\\s*"), ". ") // Ensure proper spacing after periods
                    .replace(Regex(",\\s*"), ", ") // Ensure proper spacing after commas
                    .trim()
            }
        }
    }
    
    fun pauseAudio() {
        if (isInitialized) {
            textToSpeech?.stop()
            _isPlaying.value = false
            Log.d(TAG, "TTS paused")
        }
    }
    
    fun stopAudio() {
        if (isInitialized) {
            textToSpeech?.stop()
            _isPlaying.value = false
            Log.d(TAG, "TTS stopped")
        }
    }
    
    fun setLanguage(languageCode: String) {
        if (isInitialized) {
            val locale = parseLocale(languageCode)
            val result = textToSpeech?.setLanguage(locale)
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Language $languageCode not available")
                return
            }
            
            _currentLanguage.value = languageCode
            Log.d(TAG, "Language set to: $languageCode")
        }
    }
    
    fun setSpeechRate(rate: Float) {
        if (isInitialized) {
            textToSpeech?.setSpeechRate(rate)
            Log.d(TAG, "Speech rate set to: $rate")
        }
    }
    
    fun setPitch(pitch: Float) {
        if (isInitialized) {
            textToSpeech?.setPitch(pitch)
            Log.d(TAG, "Pitch set to: $pitch")
        }
    }
    
    fun isAudioAvailable(): Boolean {
        return isInitialized && _isReady.value
    }
    
    fun getCurrentShlokInfo(): Triple<Int, Int, String> {
        return Triple(currentChapter, currentShlokNumber, currentShlokText)
    }
    
    fun hasHindiTranslation(): Boolean = currentHindiText.isNotEmpty()
    
    fun hasPracticalMeaning(): Boolean = currentPracticalText.isNotEmpty()
    
    fun release() {
        textToSpeech?.let { tts ->
            tts.stop()
            tts.shutdown()
        }
        textToSpeech = null
        isInitialized = false
        _isPlaying.value = false
        _isReady.value = false
        Log.d(TAG, "TTS released")
    }
} 