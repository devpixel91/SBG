package com.vik.sbg.presentation.profile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vik.sbg.presentation.profile.ProfileData
import com.vik.sbg.presentation.profile.ProfileScreen
import com.vik.sbg.presentation.profile.ProfileViewModel
import com.vik.sbg.util.AuthManager
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun profileScreen_shouldDisplayUserInfo_whenUserIsAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        val mockUser = mockk<com.google.android.gms.auth.api.signin.GoogleSignInAccount>()
        val mockProfileData = ProfileData(
            readingStreak = 7,
            shloksRead = 25,
            memberSince = "Jan 01, 2024",
            lastLogin = "Dec 15, 2024",
            totalReadingTime = 120,
            favoriteShloks = listOf("1:1", "2:3"),
            completedChapters = listOf(1, 2)
        )
        
        every { mockUser.displayName } returns "Test User"
        every { mockUser.email } returns "test@example.com"
        every { mockUser.photoUrl } returns null
        every { mockAuthManager.currentUser } returns MutableStateFlow(mockUser)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(mockProfileData)
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Test User").assertExists()
        composeTestRule.onNodeWithText("test@example.com").assertExists()
        composeTestRule.onNodeWithText("7").assertExists() // Reading streak
        composeTestRule.onNodeWithText("25").assertExists() // Shloks read
        composeTestRule.onNodeWithText("120").assertExists() // Reading time
    }
    
    @Test
    fun profileScreen_shouldDisplayLoginPrompt_whenUserIsNotAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        every { mockAuthManager.currentUser } returns MutableStateFlow(null)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(ProfileData())
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("प्रोफाइल देखने के लिए लॉगिन करें").assertExists()
        composeTestRule.onNodeWithText("अपनी प्रगति देखने के लिए Google खाते से लॉगिन करें").assertExists()
    }
    
    @Test
    fun profileScreen_shouldDisplayProgressBars_whenUserIsAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        val mockUser = mockk<com.google.android.gms.auth.api.signin.GoogleSignInAccount>()
        val mockProfileData = ProfileData(
            readingStreak = 5,
            shloksRead = 15,
            totalReadingTime = 90,
            completedChapters = listOf(1)
        )
        
        every { mockUser.displayName } returns "Test User"
        every { mockUser.email } returns "test@example.com"
        every { mockUser.photoUrl } returns null
        every { mockAuthManager.currentUser } returns MutableStateFlow(mockUser)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(mockProfileData)
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("दैनिक स्ट्रीक प्रगति").assertExists()
        composeTestRule.onNodeWithText("पढ़े गए श्लोक प्रगति").assertExists()
        composeTestRule.onNodeWithText("पठन समय प्रगति").assertExists()
        composeTestRule.onNodeWithText("पूर्ण अध्याय प्रगति").assertExists()
    }
    
    @Test
    fun profileScreen_shouldDisplayAccountInformation_whenUserIsAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        val mockUser = mockk<com.google.android.gms.auth.api.signin.GoogleSignInAccount>()
        val mockProfileData = ProfileData(
            memberSince = "Jan 01, 2024",
            lastLogin = "Dec 15, 2024",
            favoriteShloks = listOf("1:1", "2:3"),
            completedChapters = listOf(1, 2)
        )
        
        every { mockUser.displayName } returns "Test User"
        every { mockUser.email } returns "test@example.com"
        every { mockUser.photoUrl } returns null
        every { mockAuthManager.currentUser } returns MutableStateFlow(mockUser)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(mockProfileData)
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("खाता जानकारी").assertExists()
        composeTestRule.onNodeWithText("सदस्यता तिथि").assertExists()
        composeTestRule.onNodeWithText("अंतिम लॉगिन").assertExists()
        composeTestRule.onNodeWithText("पसंदीदा श्लोक").assertExists()
        composeTestRule.onNodeWithText("पूर्ण अध्याय").assertExists()
    }
    
    @Test
    fun profileScreen_shouldDisplaySignOutButton_whenUserIsAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        val mockUser = mockk<com.google.android.gms.auth.api.signin.GoogleSignInAccount>()
        
        every { mockUser.displayName } returns "Test User"
        every { mockUser.email } returns "test@example.com"
        every { mockUser.photoUrl } returns null
        every { mockAuthManager.currentUser } returns MutableStateFlow(mockUser)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(ProfileData())
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("साइन आउट").assertExists()
    }
    
    @Test
    fun profileScreen_shouldDisplayReadingStatistics_whenUserIsAuthenticated() {
        // Given
        val mockAuthManager = mockk<AuthManager>()
        val mockUser = mockk<com.google.android.gms.auth.api.signin.GoogleSignInAccount>()
        val mockProfileData = ProfileData(
            readingStreak = 10,
            shloksRead = 50,
            totalReadingTime = 300,
            completedChapters = listOf(1, 2, 3)
        )
        
        every { mockUser.displayName } returns "Test User"
        every { mockUser.email } returns "test@example.com"
        every { mockUser.photoUrl } returns null
        every { mockAuthManager.currentUser } returns MutableStateFlow(mockUser)
        
        // When
        composeTestRule.setContent {
            ProfileScreen(
                onSignOut = {},
                viewModel = mockk<ProfileViewModel>().apply {
                    every { profileData } returns MutableStateFlow(mockProfileData)
                }
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("पठन आंकड़े").assertExists()
        composeTestRule.onNodeWithText("10").assertExists() // Streak
        composeTestRule.onNodeWithText("50").assertExists() // Shloks read
        composeTestRule.onNodeWithText("300").assertExists() // Reading time
        composeTestRule.onNodeWithText("3").assertExists() // Completed chapters
    }
} 