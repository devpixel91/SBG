package com.vik.sbg.presentation.chapterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.usecase.GetChaptersUseCase
import com.vik.sbg.domain.usecase.SearchChaptersByShlokUseCase
import com.vik.sbg.util.PaymentManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChapterListViewModel @Inject constructor(
    private val getChaptersUseCase: GetChaptersUseCase,
    private val searchChaptersByShlokUseCase: SearchChaptersByShlokUseCase,
    private val paymentManager: PaymentManager
) : ViewModel() {

    private val _chapters = MutableStateFlow<List<Chapter>>(emptyList())
    val chapters: StateFlow<List<Chapter>> = _chapters
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching
    
    private val _searchResults = MutableStateFlow<List<Chapter>>(emptyList())
    val searchResults: StateFlow<List<Chapter>> = _searchResults

    // Payment state
    val isPremiumUser: StateFlow<Boolean> = paymentManager.isPremiumUser
    val paymentStatus: StateFlow<PaymentManager.PaymentStatus> = paymentManager.paymentStatus

    init {
        checkPremiumStatus()
    }

    fun fetchChapters() {
        viewModelScope.launch {
            getChaptersUseCase().collect {
                _chapters.value = it
            }
        }
    }
    
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
        } else {
            performSearch(query)
        }
    }
    
    private fun performSearch(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                val results = searchChaptersByShlokUseCase(query)
                _searchResults.value = results
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }
    
    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _isSearching.value = false
    }
    
    fun getDisplayedChapters(): List<Chapter> {
        return if (_searchQuery.value.isEmpty()) {
            _chapters.value
        } else {
            _searchResults.value
        }
    }

    fun checkPremiumStatus() {
        paymentManager.checkPremiumStatus()
    }

    fun startSubscriptionPayment() {
        paymentManager.startSubscriptionPayment()
    }

    fun resetPaymentStatus() {
        paymentManager.resetPaymentStatus()
    }
}
