# TTS Audio System Documentation

## 🎯 Overview

I've implemented a **Text-to-Speech (TTS) audio system** for your Shreemad Bhagwat Geeta app that converts Shlok text into audio in real-time. This is a much better solution than pre-recorded audio files because:

✅ **No storage space needed** - No need to store large audio files  
✅ **Real-time generation** - Works for any shlok text  
✅ **Customizable** - Can adjust speed, pitch, and voice  
✅ **Always available** - Works for all shloks automatically  
✅ **Multiple languages** - Supports Hindi, English, and other Indian languages  

## 🚀 What's New

### 1. **TTSAudioManager.kt** - Core TTS Engine
- Real-time text-to-speech conversion
- Multiple language support (Hindi, English, Sanskrit, etc.)
- Customizable speech rate and pitch
- Automatic language detection and fallback
- Comprehensive error handling and logging

### 2. **TTSAudioPlayerComponents.kt** - Enhanced UI
- Beautiful TTS audio player interface
- Language selection dropdown
- Speed and pitch controls
- Settings panel with advanced options
- Real-time status indicators

### 3. **Updated ShlokDetailScreen** - Dual Audio Support
- **Primary**: TTS Audio Player (always works)
- **Secondary**: Traditional Audio Player (for pre-recorded files)
- Clean, organized interface

## 🎵 Features

### **Real-time Text-to-Speech**
- Converts any Shlok text to audio instantly
- No need for pre-recorded audio files
- Works for all 700+ shloks automatically

### **Multi-language Support**
- **Hindi (India)** - Primary language for Sanskrit text
- **English (US/India)** - Alternative pronunciation
- **Sanskrit (if available)** - Native Sanskrit pronunciation
- **Other Indian languages** - Bengali, Gujarati, Tamil, etc.

### **Customizable Audio**
- **Speech Rate**: 0.5x to 2.0x speed
- **Pitch Control**: Adjust voice pitch
- **Language Selection**: Choose preferred language
- **Real-time Settings**: Change settings while playing

### **Smart Text Processing**
- Automatically cleans Sanskrit punctuation
- Improves pronunciation quality
- Handles special characters properly

## 🎮 How to Use

### **Basic Usage**
1. **Navigate** to any shlok detail screen
2. **Tap the play button** in the TTS Audio Player
3. **Listen** to the shlok being read aloud
4. **Use controls** to pause, stop, or adjust settings

### **Advanced Settings**
1. **Tap the settings icon** (⚙️) to open settings panel
2. **Choose language** from the dropdown
3. **Adjust speech rate** using the slider
4. **Modify pitch** for different voice characteristics
5. **Settings are saved** automatically

### **Language Selection**
- **हिंदी (भारत)** - Best for Sanskrit/Hindi text
- **English (US)** - Clear English pronunciation
- **English (India)** - Indian English accent
- **Other languages** - Based on device availability

## 🔧 Technical Implementation

### **Core Components**

#### 1. **TTSAudioManager**
```kotlin
@Singleton
class TTSAudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Real-time TTS functionality
    fun playShlokAudio(chapter: Int, shlokNumber: Int, shlokText: String)
    fun setLanguage(languageCode: String)
    fun setSpeechRate(rate: Float)
    fun setPitch(pitch: Float)
}
```

#### 2. **TTSAudioPlayerCard**
```kotlin
@Composable
fun TTSAudioPlayerCard(
    ttsAudioManager: TTSAudioManager,
    chapter: Int,
    shlokNumber: Int,
    shlokText: String
)
```

#### 3. **Language Support**
- Automatic language detection
- Fallback to English if Hindi unavailable
- Support for 12+ Indian languages
- Real-time language switching

### **State Management**
- **isPlaying**: Current playback status
- **isReady**: TTS initialization status
- **currentLanguage**: Selected language
- **availableLanguages**: Device-supported languages

## 📱 User Interface

### **Primary TTS Player**
- **Large play button** for easy access
- **Language indicator** showing current language
- **Settings gear icon** for advanced options
- **Status messages** for initialization

### **Settings Panel**
- **Language selector** with dropdown
- **Speed control** slider (0.5x - 2.0x)
- **Pitch control** slider (0.5x - 2.0x)
- **Collapsible interface** for clean design

### **Dual Audio System**
- **TTS Player** (Primary) - Always works
- **Traditional Player** (Secondary) - For pre-recorded files
- **Clear labeling** to distinguish between options

## 🌐 Language Support

### **Supported Languages**
| Language Code | Language Name | Best For |
|---------------|---------------|----------|
| `hi-IN` | हिंदी (भारत) | Sanskrit/Hindi text |
| `en-US` | English (US) | English pronunciation |
| `en-IN` | English (India) | Indian English accent |
| `sa-IN` | संस्कृत (भारत) | Native Sanskrit |
| `bn-IN` | বাংলা (ভারত) | Bengali speakers |
| `gu-IN` | ગુજરાતી (ભારત) | Gujarati speakers |
| `kn-IN` | ಕನ್ನಡ (ಭಾರತ) | Kannada speakers |
| `ml-IN` | മലയാളം (ഇന്ത്യ) | Malayalam speakers |
| `mr-IN` | मराठी (भारत) | Marathi speakers |
| `pa-IN` | ਪੰਜਾਬੀ (ਭਾਰਤ) | Punjabi speakers |
| `ta-IN` | தமிழ் (இந்தியா) | Tamil speakers |
| `te-IN` | తెలుగు (భారతదేశం) | Telugu speakers |

### **Automatic Detection**
- Scans device for available languages
- Prioritizes Hindi for Sanskrit text
- Falls back to English if Hindi unavailable
- Shows only supported languages in UI

## ⚙️ Configuration

### **Default Settings**
- **Language**: Hindi (India) - `hi-IN`
- **Speech Rate**: 0.8x (slightly slower for clarity)
- **Pitch**: 1.0x (normal pitch)
- **Auto-initialization**: Yes

### **Customization Options**
- **Language**: Change via settings panel
- **Speed**: Adjust from 0.5x to 2.0x
- **Pitch**: Modify from 0.5x to 2.0x
- **Settings Persistence**: Automatic

## 🔍 Troubleshooting

### **Common Issues**

#### 1. **TTS Not Initializing**
- **Cause**: Device doesn't support TTS
- **Solution**: Check device TTS settings
- **Fallback**: App shows initialization message

#### 2. **Language Not Available**
- **Cause**: Language not installed on device
- **Solution**: Install language pack in device settings
- **Fallback**: Automatically switches to available language

#### 3. **Poor Pronunciation**
- **Cause**: Text formatting issues
- **Solution**: Adjust speech rate or pitch
- **Improvement**: Text is automatically cleaned

#### 4. **Audio Not Playing**
- **Cause**: Device audio settings
- **Solution**: Check device volume and audio settings
- **Debug**: Check Logcat for error messages

### **Debug Information**
- **Logcat Tag**: `TTSAudioManager`
- **Error Handling**: Comprehensive error logging
- **Status Updates**: Real-time initialization status

## 🎯 Benefits Over Traditional Audio

### **Traditional Audio Files**
❌ Requires large storage space  
❌ Need to record each shlok individually  
❌ Limited to specific shloks  
❌ No customization options  
❌ Difficult to maintain and update  

### **TTS Audio System**
✅ No storage space required  
✅ Works for all shloks automatically  
✅ Real-time generation  
✅ Fully customizable  
✅ Easy to maintain and update  
✅ Multiple language support  

## 🚀 Future Enhancements

### **Planned Features**
1. **Voice Selection**: Choose different TTS voices
2. **Audio Export**: Save TTS audio as files
3. **Batch Processing**: Convert multiple shloks
4. **Offline Mode**: Download language packs
5. **Pronunciation Guide**: Visual pronunciation indicators

### **Advanced Options**
1. **Custom Pronunciation**: Override specific words
2. **Audio Effects**: Echo, reverb, etc.
3. **Background Music**: Add ambient sounds
4. **Synchronization**: Sync with text highlighting

## 📊 Performance

### **Resource Usage**
- **Memory**: Minimal (uses system TTS)
- **Storage**: None (no audio files)
- **CPU**: Low (only during playback)
- **Battery**: Minimal impact

### **Compatibility**
- **Android Version**: API 26+ (Android 8.0+)
- **TTS Engine**: Uses system TTS engine
- **Languages**: Device-dependent
- **Performance**: Optimized for smooth playback

## 🎉 Summary

The TTS audio system provides a **complete, real-time audio solution** for your Shreemad Bhagwat Geeta app:

✅ **Always Works** - No missing audio files  
✅ **Real-time** - Instant audio generation  
✅ **Customizable** - Adjust speed, pitch, language  
✅ **Multi-language** - Support for Indian languages  
✅ **No Storage** - Zero additional storage required  
✅ **Professional** - Clean, intuitive interface  

Your users can now **listen to any shlok instantly** with high-quality, customizable audio playback! 🎵📖 