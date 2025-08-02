package com.vik.sbg.presentation.chapterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.usecase.GetChaptersUseCase
import com.vik.sbg.util.PaymentManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChapterListViewModel @Inject constructor(
    private val getChaptersUseCase: GetChaptersUseCase,
    private val paymentManager: PaymentManager
) : ViewModel() {

    private val _chapters = MutableStateFlow<List<Chapter>>(emptyList())
    val chapters: StateFlow<List<Chapter>> = _chapters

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

    fun checkPremiumStatus() {
        paymentManager.checkPremiumStatus()
    }

    fun startSubscriptionPayment(activity: android.app.Activity) {
        paymentManager.startSubscriptionPayment(activity)
    }

    fun resetPaymentStatus() {
        paymentManager.resetPaymentStatus()
    }
}
