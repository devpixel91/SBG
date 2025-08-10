package com.vik.sbg.presentation.shloklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.usecase.GetShloksUseCase
import com.vik.sbg.domain.usecase.SearchShloksInChapterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShlokListViewModel @Inject constructor(
    private val getShloksUseCase: GetShloksUseCase,
    private val searchShloksInChapterUseCase: SearchShloksInChapterUseCase
) : ViewModel() {

    private val _shloks = MutableStateFlow<List<Shlok>>(emptyList())
    val shloks: StateFlow<List<Shlok>> = _shloks
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching
    
    private val _searchResults = MutableStateFlow<List<Shlok>>(emptyList())
    val searchResults: StateFlow<List<Shlok>> = _searchResults
    
    private var currentChapter: Int = 0

    fun fetchShloks(chapter: Int) {
        currentChapter = chapter
        viewModelScope.launch {
            getShloksUseCase(chapter).collect {
                _shloks.value = it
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
                val results = searchShloksInChapterUseCase(currentChapter, query)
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
    
    fun getDisplayedShloks(): List<Shlok> {
        return if (_searchQuery.value.isEmpty()) {
            _shloks.value
        } else {
            _searchResults.value
        }
    }
}
