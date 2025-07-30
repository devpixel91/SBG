package com.vik.sbg.presentation.shloklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.domain.usecase.GetShloksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShlokListViewModel @Inject constructor(
    private val getShloksUseCase: GetShloksUseCase
) : ViewModel() {

    private val _shloks = MutableStateFlow<List<Shlok>>(emptyList())
    val shloks: StateFlow<List<Shlok>> = _shloks

    fun fetchShloks(chapter: Int) {
        viewModelScope.launch {
            getShloksUseCase(chapter).collect {
                _shloks.value = it
            }
        }
    }
}
