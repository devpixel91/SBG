# Audio Files Directory

This directory should contain audio files for the Shreemad Bhagwat Geeta shloks.

## File Naming Convention
Audio files should be named using the following format:
- `chapter{chapter_number}_shlok{shlok_number}.mp3`

Examples:
- `chapter1_shlok1.mp3` - Chapter 1, Shlok 1
- `chapter2_shlok47.mp3` - Chapter 2, Shlok 47
- `chapter18_shlok78.mp3` - Chapter 18, Shlok 78

## Audio File Requirements
- Format: MP3 (recommended) or other formats supported by ExoPlayer
- Quality: Good quality audio (128kbps or higher recommended)
- Language: Sanskrit pronunciation of the shloks
- Duration: Should match the length of the shlok text

## How to Add Audio Files
1. Place your audio files in this directory
2. Follow the naming convention above
3. Update the AudioManager.isAudioAvailable() method to return true for shloks that have audio files
4. Test the audio playback in the app

## Current Status
Currently, no audio files are available. The app will show "Coming Soon" message for all shloks.

## Future Implementation
When audio files are added:
1. Update the getAudioUrl() method in AudioManager to use local asset paths
2. Update the isAudioAvailable() method to check for actual file existence
3. Test audio playback functionality 