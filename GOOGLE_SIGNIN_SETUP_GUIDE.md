# Google Sign-In Setup Guide

## 🔑 **SHA-1 Fingerprint**

### **Debug SHA-1 (for development):**
```
D0:D2:EB:43:E9:1B:2F:19:5E:8C:C9:13:DC:B8:40:BD:FE:8E:1F:C3
```

### **Release SHA-1 (for production):**
When you're ready for production, you'll need to generate the release SHA-1 from your release keystore.

## 🚀 **Step-by-Step Setup Instructions**

### **Step 1: Google Cloud Console Setup**

1. **Go to Google Cloud Console**
   - Visit: https://console.cloud.google.com/
   - Sign in with your Google account

2. **Create or Select Project**
   - Click on the project dropdown at the top
   - Click "New Project" or select existing project
   - Give it a name like "Bhagavad Gita App"

3. **Enable Google Sign-In API**
   - Go to "APIs & Services" → "Library"
   - Search for "Google Sign-In API"
   - Click on it and press "Enable"

### **Step 2: Configure OAuth Consent Screen**

1. **Go to OAuth Consent Screen**
   - Navigate to "APIs & Services" → "OAuth consent screen"
   - Select "External" user type
   - Click "Create"

2. **Fill in App Information**
   ```
   App name: Bhagavad Gita
   User support email: [your-email@gmail.com]
   Developer contact information: [your-email@gmail.com]
   ```

3. **Add Scopes**
   - Click "Add or Remove Scopes"
   - Select these scopes:
     - `.../auth/userinfo.email`
     - `.../auth/userinfo.profile`
   - Click "Update"

4. **Add Test Users (Optional)**
   - Add your email address as a test user
   - This allows you to test the app before publishing

5. **Save and Continue**
   - Click "Save and Continue" through all sections

### **Step 3: Create OAuth 2.0 Client ID**

1. **Go to Credentials**
   - Navigate to "APIs & Services" → "Credentials"
   - Click "Create Credentials" → "OAuth 2.0 Client IDs"

2. **Configure Android Client**
   - Application type: **Android**
   - Package name: `com.vik.sbg`
   - SHA-1 certificate fingerprint: `D0:D2:EB:43:E9:1B:2F:19:5E:8C:C9:13:DC:B8:40:BD:FE:8E:1F:C3`

3. **Create Client ID**
   - Click "Create"
   - Note down the generated Client ID

### **Step 4: Download google-services.json**

1. **Go to Firebase Console**
   - Visit: https://console.firebase.google.com/
   - Sign in with the same Google account

2. **Create or Select Project**
   - Click "Create a project" or select existing
   - Use the same project name as Google Cloud Console

3. **Add Android App**
   - Click the Android icon (</>) to add Android app
   - Package name: `com.vik.sbg`
   - App nickname: "Bhagavad Gita"
   - Click "Register app"

4. **Download google-services.json**
   - Click "Download google-services.json"
   - Save the file to your project's `app/` directory
   - Replace the existing file if it exists

5. **Complete Setup**
   - Click "Continue" and follow the setup steps
   - You can skip the "Add Firebase SDK" step since we're using Google Sign-In directly

### **Step 5: Update AuthManager (Optional)**

If you want to use the Firebase configuration, update the AuthManager:

```kotlin
// In AuthManager.kt, update the setupGoogleSignIn() method
private fun setupGoogleSignIn() {
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestProfile()
        .requestId()
        .requestIdToken("YOUR_WEB_CLIENT_ID") // Add this line
        .build()
    
    googleSignInClient = GoogleSignIn.getClient(context, gso)
}
```

**Note:** The `requestIdToken` is optional for basic Google Sign-In. Only add it if you need server-side verification.

## 🔧 **Alternative: Direct Google Sign-In Setup**

If you prefer not to use Firebase, you can configure Google Sign-In directly:

### **Step 1: Get Web Client ID**
1. In Google Cloud Console → Credentials
2. Create another OAuth 2.0 Client ID
3. Application type: **Web application**
4. Name: "Bhagavad Gita Web Client"
5. Authorized JavaScript origins: `https://your-domain.com` (optional)
6. Copy the Client ID

### **Step 2: Update AuthManager**
```kotlin
private fun setupGoogleSignIn() {
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestProfile()
        .requestId()
        .requestIdToken("YOUR_WEB_CLIENT_ID_HERE")
        .build()
    
    googleSignInClient = GoogleSignIn.getClient(context, gso)
}
```

## 🧪 **Testing the Setup**

### **Test Steps:**
1. **Build and install the app**
   ```bash
   ./gradlew assembleDebug
   ```

2. **Test Login Flow**
   - Open the app
   - Should show splash → login screen
   - Click "Continue with Google"
   - Should open Google Sign-In popup
   - Select your Google account
   - Should navigate to home screen

3. **Test Persistence**
   - Close the app completely
   - Reopen the app
   - Should go directly to home screen (no login required)

### **Common Issues & Solutions:**

#### **Issue: "Sign in failed: 12501"**
- **Solution**: This is normal for first-time setup. The error code 12501 means the user cancelled the sign-in.

#### **Issue: "Sign in failed: 7"**
- **Solution**: Check that your SHA-1 fingerprint is correctly added to the OAuth client.

#### **Issue: "Sign in failed: 10"**
- **Solution**: Make sure the package name matches exactly: `com.vik.sbg`

#### **Issue: "Developer Error"**
- **Solution**: 
  - Verify OAuth consent screen is configured
  - Check that Google Sign-In API is enabled
  - Ensure you're using a test user account (if in testing mode)

## 📱 **Production Considerations**

### **Release SHA-1 Generation:**
When ready for production, generate the release SHA-1:

```bash
keytool -list -v -keystore your-release-keystore.jks -alias your-release-alias
```

### **Update OAuth Client:**
1. Add the release SHA-1 to your OAuth client
2. Publish the OAuth consent screen
3. Remove test user restrictions

### **Security Best Practices:**
- ✅ Keep your keystore files secure
- ✅ Don't commit keystore files to version control
- ✅ Use different OAuth clients for debug and release
- ✅ Implement server-side verification for production apps

## 📞 **Support**

### **If you encounter issues:**
1. Check the logs in Android Studio
2. Verify all configuration steps are completed
3. Test with a different Google account
4. Check Google Cloud Console for any error messages

### **Useful Links:**
- [Google Sign-In Documentation](https://developers.google.com/identity/sign-in/android)
- [Firebase Console](https://console.firebase.google.com/)
- [Google Cloud Console](https://console.cloud.google.com/)

---

**Happy Coding! 🎉** 