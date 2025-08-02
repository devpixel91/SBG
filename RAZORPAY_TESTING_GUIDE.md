# Razorpay Testing Guide

## 🚀 Quick Setup Checklist

### ✅ Completed Steps
- [x] Razorpay account created
- [x] Test Key ID obtained
- [x] Test Key Secret obtained
- [x] PaymentManager updated with test key
- [x] App builds successfully

### 🔄 Next Steps
- [ ] Replace test key in PaymentManager.kt
- [ ] Test payment flow
- [ ] Verify premium status
- [ ] Test ad disabling

## 🧪 Testing the Payment Integration

### 1. **Test Cards (Use these for testing)**

#### ✅ **Successful Payment Cards**
```
Card Number: 4111 1111 1111 1111
CVV: Any 3 digits (e.g., 123)
Expiry: Any future date (e.g., 12/25)
Name: Any name
```

#### ❌ **Failed Payment Cards**
```
Card Number: 4000 0000 0000 0002
CVV: Any 3 digits
Expiry: Any future date
Name: Any name
```

#### 🚫 **Insufficient Funds**
```
Card Number: 4000 0000 0000 9995
CVV: Any 3 digits
Expiry: Any future date
Name: Any name
```

### 2. **Testing Scenarios**

#### **Scenario 1: Successful Payment**
1. Open the app
2. Go to Home Screen (Chapter List)
3. Click "No Ads" button
4. Click "Subscribe Now"
5. Use test card: `4111 1111 1111 1111`
6. Complete payment
7. **Expected Result**: 
   - Payment successful message
   - Button changes to "Premium" (green)
   - Ads disappear
   - Premium status persists after app restart

#### **Scenario 2: Failed Payment**
1. Follow steps 1-4 above
2. Use test card: `4000 0000 0000 0002`
3. **Expected Result**:
   - Payment failed message
   - Button remains "No Ads"
   - Ads continue to show

#### **Scenario 3: Cancelled Payment**
1. Follow steps 1-4 above
2. Cancel the payment process
3. **Expected Result**:
   - Returns to subscription dialog
   - No premium status granted

### 3. **What to Verify**

#### **After Successful Payment:**
- [ ] Button shows "Premium" with green background
- [ ] No banner ads appear
- [ ] No interstitial ads show
- [ ] No app open ads display
- [ ] Premium status persists after app restart
- [ ] Subscription dialog shows "Premium Activated!"

#### **Payment Status Messages:**
- ✅ **Success**: "Payment successful! Welcome to Premium!"
- ❌ **Error**: "Payment failed: [error message]"
- ⏳ **Loading**: Shows loading spinner during payment

## 🔍 Debugging Tips

### **Check Logs**
Look for these log tags in Android Studio:
```
PaymentManager: Payment successful: [payment_id]
PaymentManager: Payment failed: [error_message]
AdManager: Ads disabled in debug build or premium user
```

### **Common Issues & Solutions**

#### **Issue: Payment not starting**
- **Check**: Internet connectivity
- **Check**: Razorpay key is correctly set
- **Check**: App has internet permission

#### **Issue: Premium status not saving**
- **Check**: Payment success logs
- **Check**: SharedPreferences permissions
- **Check**: App restart after payment

#### **Issue: Ads still showing**
- **Check**: Premium status in logs
- **Check**: Restart app after payment
- **Check**: AdManager configuration

## 📱 Testing on Different Devices

### **Test on:**
- [ ] Physical Android device
- [ ] Android emulator
- [ ] Different screen sizes
- [ ] Different Android versions

### **Test Payment Methods:**
- [ ] Credit/Debit cards
- [ ] UPI (if available in test mode)
- [ ] Net Banking (if available in test mode)

## 🔐 Security Notes

### **For Testing:**
- ✅ Use test keys (safe to commit)
- ✅ Use test cards only
- ✅ Test in debug builds

### **For Production:**
- ❌ Never commit production keys
- ❌ Use real payment methods
- ❌ Implement server-side verification

## 📊 Monitoring

### **Check Razorpay Dashboard:**
1. Login to [Razorpay Dashboard](https://dashboard.razorpay.com/)
2. Go to **Payments** section
3. You should see test payments listed
4. Check payment status and details

### **Test Payment Details:**
- **Amount**: ₹29.00
- **Currency**: INR
- **Description**: "Ad-free experience for 1 month"
- **Merchant**: Your Razorpay account

## 🚀 Ready for Production?

### **When to Switch to Production:**
- [ ] All test scenarios pass
- [ ] UI/UX is satisfactory
- [ ] Error handling works
- [ ] Premium status persists correctly
- [ ] Ads are properly disabled

### **Production Checklist:**
- [ ] Replace test key with live key
- [ ] Test with real payment methods
- [ ] Implement webhook verification
- [ ] Set up proper error monitoring
- [ ] Test on multiple devices

## 📞 Support

### **If you encounter issues:**
1. Check the logs in Android Studio
2. Verify Razorpay dashboard for payment status
3. Test with different test cards
4. Check internet connectivity
5. Restart the app after payment

### **Razorpay Support:**
- [Razorpay Documentation](https://razorpay.com/docs/)
- [Razorpay Support](https://razorpay.com/support/)

---

**Happy Testing! 🎉** 