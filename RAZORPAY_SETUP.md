# Razorpay Payment Integration Setup Guide

## Overview
This guide explains how to set up Razorpay payment integration for the Bhagavad Gita app's premium subscription feature.

## Features Implemented
- ✅ Monthly subscription at ₹29/month
- ✅ Ad-free experience for premium users
- ✅ Beautiful subscription dialog
- ✅ Payment status handling
- ✅ Premium status persistence
- ✅ Automatic ad disabling for premium users

## Setup Instructions

### 1. Razorpay Account Setup

1. **Create Razorpay Account**
   - Go to [Razorpay Dashboard](https://dashboard.razorpay.com/)
   - Sign up for a new account
   - Complete KYC verification

2. **Get API Keys**
   - Navigate to Settings → API Keys
   - Copy your `Key ID` and `Key Secret`
   - Keep these secure and never commit them to version control

### 2. Update Payment Configuration

1. **Replace Test Key with Production Key**
   - Open `app/src/main/java/com/vik/sbg/util/PaymentManager.kt`
   - Find line 18: `private const val RAZORPAY_KEY_ID = "rzp_test_YOUR_KEY_HERE"`
   - Replace with your actual Razorpay Key ID:
   ```kotlin
   private const val RAZORPAY_KEY_ID = "rzp_live_YOUR_ACTUAL_KEY_ID"
   ```

2. **Update App Icon URL** (Optional)
   - Find line 35: `put("image", "https://your-app-icon-url.com/icon.png")`
   - Replace with your app's icon URL for better branding

### 3. Test the Integration

1. **Test Mode**
   - Use test cards provided by Razorpay
   - Test successful and failed payment scenarios
   - Verify premium status is saved correctly

2. **Production Mode**
   - Switch to live API keys
   - Test with real payment methods
   - Verify webhook handling (if implemented)

## Code Structure

### Key Files

1. **PaymentManager.kt**
   - Handles all payment logic
   - Manages premium status
   - Integrates with Razorpay SDK

2. **SubscriptionDialog.kt**
   - Beautiful subscription UI
   - Shows pricing and features
   - Handles payment initiation

3. **ChapterListScreen.kt**
   - Integrates payment with UI
   - Shows/hides ads based on premium status
   - Updates button appearance

4. **AdManager.kt**
   - Respects premium status
   - Disables ads for premium users
   - Maintains debug build compatibility

### Payment Flow

1. User clicks "No Ads" button
2. Subscription dialog appears
3. User clicks "Subscribe Now"
4. Razorpay payment gateway opens
5. User completes payment
6. Payment success/error handled
7. Premium status updated
8. Ads disabled for premium user

## Configuration Options

### Subscription Details
```kotlin
private const val SUBSCRIPTION_AMOUNT = 2900 // ₹29.00 in paise
private const val SUBSCRIPTION_CURRENCY = "INR"
private const val SUBSCRIPTION_NAME = "Bhagavad Gita Premium"
private const val SUBSCRIPTION_DESCRIPTION = "Ad-free experience for 1 month"
```

### Features for Premium Users
- ✅ No banner ads
- ✅ No interstitial ads
- ✅ No app open ads
- ✅ No rewarded ads
- ✅ Premium badge on button
- ✅ Enhanced user experience

## Security Considerations

1. **API Key Security**
   - Never expose API keys in client-side code
   - Use backend verification for production
   - Implement webhook verification

2. **Payment Verification**
   - Verify payments on your backend
   - Implement signature verification
   - Handle payment disputes

3. **Data Privacy**
   - Store minimal user data
   - Follow GDPR compliance
   - Secure premium status storage

## Testing

### Test Cards (Razorpay Test Mode)
- **Success**: 4111 1111 1111 1111
- **Failure**: 4000 0000 0000 0002
- **CVV**: Any 3 digits
- **Expiry**: Any future date

### Test Scenarios
1. Successful payment
2. Failed payment
3. Cancelled payment
4. Network error
5. Premium status persistence
6. Ad disabling verification

## Troubleshooting

### Common Issues

1. **Payment Not Starting**
   - Check API key configuration
   - Verify internet connectivity
   - Check Razorpay account status

2. **Premium Status Not Saving**
   - Check SharedPreferences permissions
   - Verify payment success handling
   - Check for exceptions in logs

3. **Ads Still Showing**
   - Verify premium status check
   - Check AdManager configuration
   - Restart app after payment

### Debug Logs
Enable debug logging to troubleshoot:
```kotlin
Log.d(TAG, "Payment status: $paymentStatus")
Log.d(TAG, "Premium user: $isPremiumUser")
```

## Production Checklist

- [ ] Replace test API keys with production keys
- [ ] Test with real payment methods
- [ ] Implement backend payment verification
- [ ] Set up webhook handling
- [ ] Test premium status persistence
- [ ] Verify ad disabling functionality
- [ ] Test app store compliance
- [ ] Implement refund handling
- [ ] Set up analytics tracking
- [ ] Test on multiple devices

## Support

For Razorpay-specific issues:
- [Razorpay Documentation](https://razorpay.com/docs/)
- [Razorpay Support](https://razorpay.com/support/)

For app-specific issues:
- Check the implementation in the codebase
- Review the payment flow logs
- Verify configuration settings

## License

This implementation is part of the Bhagavad Gita app and follows the same licensing terms. 