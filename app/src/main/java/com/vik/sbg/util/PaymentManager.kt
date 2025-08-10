package com.vik.sbg.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "PaymentManager"
        
        // Razorpay Configuration
        private const val RAZORPAY_KEY_ID = "rzp_test_YOUR_TEST_KEY_HERE" // Replace with your actual test key
        private const val SUBSCRIPTION_AMOUNT = 2900 // ₹29.00 in paise
        private const val SUBSCRIPTION_CURRENCY = "INR"
        private const val SUBSCRIPTION_NAME = "Bhagavad Gita Premium"
        private const val SUBSCRIPTION_DESCRIPTION = "Ad-free experience for 1 month"
    }
    
    private val _isPremiumUser = MutableStateFlow(false)
    val isPremiumUser: StateFlow<Boolean> = _isPremiumUser.asStateFlow()
    
    private val _paymentStatus = MutableStateFlow<PaymentStatus>(PaymentStatus.Idle)
    val paymentStatus: StateFlow<PaymentStatus> = _paymentStatus.asStateFlow()
    
    sealed class PaymentStatus {
        object Idle : PaymentStatus()
        object Loading : PaymentStatus()
        object Success : PaymentStatus()
        data class Error(val message: String) : PaymentStatus()
    }
    
    fun startSubscriptionPayment(activity: Activity) {
        try {
            _paymentStatus.value = PaymentStatus.Loading
            
            val checkout = Checkout()
            checkout.setKeyID(RAZORPAY_KEY_ID)
            
            val options = JSONObject().apply {
                put("name", SUBSCRIPTION_NAME)
                put("description", SUBSCRIPTION_DESCRIPTION)
                put("currency", SUBSCRIPTION_CURRENCY)
                put("amount", SUBSCRIPTION_AMOUNT)
                put("prefill.email", "")
                put("prefill.contact", "")
                put("theme.color", "#FF6B35") // Primary Orange color
                put("image", "https://your-app-icon-url.com/icon.png") // Replace with your app icon URL
            }
            
            checkout.open(activity, options)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error starting payment: ${e.message}")
            _paymentStatus.value = PaymentStatus.Error("Payment initialization failed: ${e.message}")
        }
    }
    
    fun startSubscriptionPayment() {
        // For now, just set loading status - actual payment will be handled by the UI
        _paymentStatus.value = PaymentStatus.Loading
        // In a real implementation, you might want to navigate to a payment screen
        // or use a different approach that doesn't require immediate Activity context
    }
    
    fun handlePaymentSuccess(paymentId: String) {
        Log.d(TAG, "Payment successful: $paymentId")
        _paymentStatus.value = PaymentStatus.Success
        _isPremiumUser.value = true
        
        // Save premium status to SharedPreferences
        savePremiumStatus(true)
        
        // Here you would typically verify the payment with your backend
        // and update the user's subscription status
    }
    
    fun handlePaymentError(errorCode: Int, errorMessage: String) {
        Log.e(TAG, "Payment failed: Code $errorCode, Message: $errorMessage")
        _paymentStatus.value = PaymentStatus.Error("Payment failed: $errorMessage")
    }
    
    fun checkPremiumStatus() {
        val isPremium = getPremiumStatus()
        _isPremiumUser.value = isPremium
    }
    
    private fun savePremiumStatus(isPremium: Boolean) {
        val sharedPrefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("is_premium_user", isPremium).apply()
    }
    
    private fun getPremiumStatus(): Boolean {
        val sharedPrefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_premium_user", false)
    }
    
    fun resetPaymentStatus() {
        _paymentStatus.value = PaymentStatus.Idle
    }
}

// Payment Result Listener Implementation
class PaymentResultHandler(
    private val paymentManager: PaymentManager
) : PaymentResultListener {
    
    override fun onPaymentSuccess(paymentId: String?) {
        paymentId?.let {
            paymentManager.handlePaymentSuccess(it)
        }
    }
    
    override fun onPaymentError(errorCode: Int, errorMessage: String?) {
        paymentManager.handlePaymentError(errorCode, errorMessage ?: "Unknown error")
    }
} 