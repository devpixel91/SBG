package com.vik.sbg.presentation.chapterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.usecase.GetChaptersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChapterListViewModel @Inject constructor(
    private val getChaptersUseCase: GetChaptersUseCase
) : ViewModel() {

    private val _chapters = MutableStateFlow<List<Chapter>>(emptyList())
    val chapters: StateFlow<List<Chapter>> = _chapters

    fun fetchChapters() {
        viewModelScope.launch {
            getChaptersUseCase().collect {
                _chapters.value = it
            }
        }
    }
}
