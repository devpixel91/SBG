package com.vik.sbg.presentation.dailyshlok

import com.vik.sbg.data.local.DailyShlokEntity
import com.vik.sbg.domain.usecase.*
import com.vik.sbg.util.ReadingProgressService
import com.vik.sbg.data.remote.ProfileFirebaseService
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
class DailyShlokViewModelTest {
    
    private lateinit var viewModel: DailyShlokViewModel
    private lateinit var mockGetDailyShlokUseCase: GetDailyShlokUseCase
    private lateinit var mockAddToFavoritesUseCase: AddToFavoritesUseCase
    private lateinit var mockRemoveFromFavoritesUseCase: RemoveFromFavoritesUseCase
    private lateinit var mockIsFavoriteUseCase: IsFavoriteUseCase
    private lateinit var mockReadingProgressService: ReadingProgressService
    private lateinit var mockProfileFirebaseService: ProfileFirebaseService
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        
        mockGetDailyShlokUseCase = mockk()
        mockAddToFavoritesUseCase = mockk()
        mockRemoveFromFavoritesUseCase = mockk()
        mockIsFavoriteUseCase = mockk()
        mockReadingProgressService = mockk()
        mockProfileFirebaseService = mockk()
        
        viewModel = DailyShlokViewModel(
            mockGetDailyShlokUseCase,
            mockAddToFavoritesUseCase,
            mockRemoveFromFavoritesUseCase,
            mockIsFavoriteUseCase,
            mockReadingProgressService,
            mockProfileFirebaseService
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
        coEvery { mockReadingProgressService.getCurrentStreak() } returns 7
        coEvery { mockReadingProgressService.getTotalShloksRead() } returns 35
        coEvery { mockReadingProgressService.getTotalReadingTime() } returns 180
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
            mockProfileFirebaseService.updateReadingStreak(7)
            mockProfileFirebaseService.updateShloksRead(35)
            mockProfileFirebaseService.updateReadingTime(180)
        }
    }
    
    @Test
    fun `recordReadingTime should call reading progress service and sync with Firebase`() = runTest {
        // Given
        coEvery { mockReadingProgressService.recordReadingTime(any()) } just Runs
        coEvery { mockReadingProgressService.getCurrentStreak() } returns 4
        coEvery { mockReadingProgressService.getTotalShloksRead() } returns 20
        coEvery { mockReadingProgressService.getTotalReadingTime() } returns 150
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
            mockProfileFirebaseService.updateReadingStreak(4)
            mockProfileFirebaseService.updateShloksRead(20)
            mockProfileFirebaseService.updateReadingTime(150)
        }
    }
    
    @Test
    fun `loadDailyShlok should update state with daily shlok`() = runTest {
        // Given
        val dailyShlok = DailyShlokEntity(
            date = "2024-12-15",
            chapterNumber = 1,
            shlokNumber = 1,
            shlokText = "Test shlok",
            shlokMeaning = "Test meaning",
            chapterTitle = "Test Chapter"
        )
        coEvery { mockGetDailyShlokUseCase() } returns dailyShlok
        coEvery { mockIsFavoriteUseCase(1, 1) } returns false
        
        // When
        viewModel.loadDailyShlok()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(dailyShlok, viewModel.dailyShlokState.value.dailyShlok)
        assertFalse(viewModel.dailyShlokState.value.isFavorite)
        assertFalse(viewModel.dailyShlokState.value.isLoading)
        assertNull(viewModel.dailyShlokState.value.error)
    }
    
    @Test
    fun `loadDailyShlok should handle error`() = runTest {
        // Given
        coEvery { mockGetDailyShlokUseCase() } throws Exception("Test error")
        
        // When
        viewModel.loadDailyShlok()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertNull(viewModel.dailyShlokState.value.dailyShlok)
        assertFalse(viewModel.dailyShlokState.value.isFavorite)
        assertFalse(viewModel.dailyShlokState.value.isLoading)
        assertEquals("Test error", viewModel.dailyShlokState.value.error)
    }
    
    @Test
    fun `addToFavorites should call use case and update state`() = runTest {
        // Given
        val dailyShlok = DailyShlokEntity(
            date = "2024-12-15",
            chapterNumber = 1,
            shlokNumber = 1,
            shlokText = "Test shlok",
            shlokMeaning = "Test meaning",
            chapterTitle = "Test Chapter"
        )
        coEvery { mockAddToFavoritesUseCase(any()) } just Runs
        
        // When
        viewModel.addToFavorites(dailyShlok)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { mockAddToFavoritesUseCase(any()) }
        assertTrue(viewModel.dailyShlokState.value.isFavorite)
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
        assertFalse(viewModel.dailyShlokState.value.isFavorite)
    }
    
    @Test
    fun `refreshDailyShlok should reload daily shlok`() = runTest {
        // Given
        val dailyShlok = DailyShlokEntity(
            date = "2024-12-15",
            chapterNumber = 2,
            shlokNumber = 2,
            shlokText = "Refreshed shlok",
            shlokMeaning = "Refreshed meaning",
            chapterTitle = "Refreshed Chapter"
        )
        coEvery { mockGetDailyShlokUseCase() } returns dailyShlok
        coEvery { mockIsFavoriteUseCase(2, 2) } returns true
        
        // When
        viewModel.refreshDailyShlok()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(dailyShlok, viewModel.dailyShlokState.value.dailyShlok)
        assertTrue(viewModel.dailyShlokState.value.isFavorite)
        assertFalse(viewModel.dailyShlokState.value.isLoading)
        assertNull(viewModel.dailyShlokState.value.error)
    }
} 