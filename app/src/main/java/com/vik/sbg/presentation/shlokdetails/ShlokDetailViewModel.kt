package com.vik.sbg.presentation.shlokdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.usecase.GetShlokDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShlokDetailViewModel @Inject constructor(
    private val getShlokDetailUseCase: GetShlokDetailUseCase
) : ViewModel() {

    private val _shlok = MutableStateFlow<Shlok?>(null)
    val shlok: StateFlow<Shlok?> = _shlok

    fun fetchShlokDetail(chapter: Int, shlokNumber: Int) {
        viewModelScope.launch {
            _shlok.value = getShlokDetailUseCase(chapter, shlokNumber)
        }
    }
}
