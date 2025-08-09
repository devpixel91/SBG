package com.vik.sbg.presentation.shlokdetails

import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.usecase.*
import com.vik.sbg.util.ReadingProgressService
import com.vik.sbg.data.remote.ProfileFirebaseService
import com.vik.sbg.util.AudioManager
import com.vik.sbg.util.TTSAudioManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ShlokDetailViewModelTest {
    
    private lateinit var viewModel: ShlokDetailViewModel
    private lateinit var mockGetShlokDetailUseCase: GetShlokDetailUseCase
    private lateinit var mockAddToFavoritesUseCase: AddToFavoritesUseCase
    private lateinit var mockRemoveFromFavoritesUseCase: RemoveFromFavoritesUseCase
    private lateinit var mockIsFavoriteUseCase: IsFavoriteUseCase
    private lateinit var mockReadingProgressService: ReadingProgressService
    private lateinit var mockProfileFirebaseService: ProfileFirebaseService
    private lateinit var mockAudioManager: AudioManager
    private lateinit var mockTTSAudioManager: TTSAudioManager
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        
        mockGetShlokDetailUseCase = mockk()
        mockAddToFavoritesUseCase = mockk()
        mockRemoveFromFavoritesUseCase = mockk()
        mockIsFavoriteUseCase = mockk()
        mockReadingProgressService = mockk()
        mockProfileFirebaseService = mockk()
        mockAudioManager = mockk()
        mockTTSAudioManager = mockk()
        
        viewModel = ShlokDetailViewModel(
            mockGetShlokDetailUseCase,
            mockAddToFavoritesUseCase,
            mockRemoveFromFavoritesUseCase,
            mockIsFavoriteUseCase,
            mockReadingProgressService,
            mockProfileFirebaseService,
            mockAudioManager,
            mockTTSAudioManager
        )
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `recordShlokRead should call reading progress service and sync with Firebase`() = runTest {
        // Given
        coEvery { mockReadingProgressService.recordShlokRead() } just Runs
        coEvery { mockReadingProgressService.getCurrentStreak() } returns 5
        coEvery { mockReadingProgressService.getTotalShloksRead() } returns 25
        coEvery { mockReadingProgressService.getTotalReadingTime() } returns 120
        coEvery { mockProfileFirebaseService.updateReadingStreak(any()) } just Runs
        coEvery { mockProfileFirebaseService.updateShloksRead(any()) } just Runs
        coEvery { mockProfileFirebaseService.updateReadingTime(any()) } just Runs
        
        // When
        viewModel.recordShlokRead()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify {
            mockReadingProgressService.recordShlokRead()
            mockReadingProgressService.getCurrentStreak()
            mockReadingProgressService.getTotalShloksRead()
            mockReadingProgressService.getTotalReadingTime()
            mockProfileFirebaseService.updateReadingStreak(5)
            mockProfileFirebaseService.updateShloksRead(25)
            mockProfileFirebaseService.updateReadingTime(120)
        }
    }
    
    @Test
    fun `recordReadingTime should call reading progress service and sync with Firebase`() = runTest {
        // Given
        coEvery { mockReadingProgressService.recordReadingTime(any()) } just Runs
        coEvery { mockReadingProgressService.getCurrentStreak() } returns 3
        coEvery { mockReadingProgressService.getTotalShloksRead() } returns 15
        coEvery { mockReadingProgressService.getTotalReadingTime() } returns 90
        coEvery { mockProfileFirebaseService.updateReadingStreak(any()) } just Runs
        coEvery { mockProfileFirebaseService.updateShloksRead(any()) } just Runs
        coEvery { mockProfileFirebaseService.updateReadingTime(any()) } just Runs
        
        // When
        viewModel.recordReadingTime()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify {
            mockReadingProgressService.recordReadingTime(1)
            mockReadingProgressService.getCurrentStreak()
            mockReadingProgressService.getTotalShloksRead()
            mockReadingProgressService.getTotalReadingTime()
            mockProfileFirebaseService.updateReadingStreak(3)
            mockProfileFirebaseService.updateShloksRead(15)
            mockProfileFirebaseService.updateReadingTime(90)
        }
    }
    
    @Test
    fun `fetchShlokDetail should update shlok state`() = runTest {
        // Given
        val testShlok = Shlok(1, "Test shlok text", "Test meaning")
        coEvery { mockGetShlokDetailUseCase(1, 1) } returns testShlok
        
        // When
        viewModel.fetchShlokDetail(1, 1)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(testShlok, viewModel.shlok.value)
    }
    
    @Test
    fun `checkIfFavorite should update favorite state`() = runTest {
        // Given
        coEvery { mockIsFavoriteUseCase(1, 1) } returns true
        
        // When
        viewModel.checkIfFavorite(1, 1)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertTrue(viewModel.isFavorite.value)
    }
    
    @Test
    fun `addToFavorites should call use case and update state`() = runTest {
        // Given
        val testShlok = Shlok(1, "Test shlok text", "Test meaning")
        coEvery { mockAddToFavoritesUseCase(any()) } just Runs
        
        // When
        viewModel.addToFavorites(1, 1, testShlok)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { mockAddToFavoritesUseCase(any()) }
        assertTrue(viewModel.isFavorite.value)
    }
    
    @Test
    fun `removeFromFavorites should call use case and update state`() = runTest {
        // Given
        coEvery { mockRemoveFromFavoritesUseCase(1, 1) } just Runs
        
        // When
        viewModel.removeFromFavorites(1, 1)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { mockRemoveFromFavoritesUseCase(1, 1) }
        assertFalse(viewModel.isFavorite.value)
    }
    
    @Test
    fun `getChapterTitle should return correct title for chapter 1`() {
        // When
        val result = viewModel.getChapterTitle(1)
        
        // Then
        assertEquals("अर्जुन विषाद योग", result)
    }
    
    @Test
    fun `getChapterTitle should return correct title for chapter 2`() {
        // When
        val result = viewModel.getChapterTitle(2)
        
        // Then
        assertEquals("सांख्य योग", result)
    }
    
    @Test
    fun `getChapterTitle should return default title for unknown chapter`() {
        // When
        val result = viewModel.getChapterTitle(99)
        
        // Then
        assertEquals("अध्याय 99", result)
    }
} 