# 🔥 Firebase Setup for New Package Name

## Package Name Changed: `com.example.shivshambhu`

You've changed the package name from `com.example.bazaaro` to `com.example.shivshambhu`.
Now you need to register this new package in Firebase.

---

## **Step 1: Add New Android App to Firebase**

1. **Go to Firebase Console:**
   https://console.firebase.google.com/project/shivshambhu-52131

2. **Click "Add app"** or the **Android icon**

3. **Fill in the details:**
   - **Android package name:** `com.example.shivshambhu`
   - **App nickname (optional):** ShivShambhu Shopping App
   - **Debug signing certificate SHA-1 (optional):** Leave blank for now

4. **Click "Register app"**

---

## **Step 2: Download google-services.json**

1. **Download** the new `google-services.json` file

2. **Replace** the old file at:
   ```
   app/google-services.json
   ```

3. **Important:** Make sure the file contains:
   ```json
   "package_name": "com.example.shivshambhu"
   ```

---

## **Step 3: Sync and Rebuild**

1. **In Android Studio:**
   - Click **"Sync Project with Gradle Files"**
   - Wait for sync to complete

2. **Clean and Rebuild:**
   ```bash
   gradlew clean
   gradlew build
   ```

---

## **Step 4: Generate New APK**

```bash
gradlew assembleDebug
```

**New APK location:**
```
app\build\outputs\apk\debug\app-debug.apk
```

---

## **Step 5: Upload to Firebase App Distribution**

1. **Go to App Distribution:**
   https://console.firebase.google.com/project/shivshambhu-52131/appdistribution

2. **Select the NEW app** (`com.example.shivshambhu`) from dropdown

3. **Upload the new APK**

4. **Add testers and distribute!**

---

## **✅ Checklist:**

- [ ] Added new Android app in Firebase Console
- [ ] Downloaded new google-services.json
- [ ] Replaced old google-services.json file
- [ ] Synced project in Android Studio
- [ ] Cleaned and rebuilt project
- [ ] Generated new APK with new package name
- [ ] Uploaded to Firebase App Distribution
- [ ] Tested on device

---

## **🔄 What Changed:**

| Item | Old Value | New Value |
|------|-----------|-----------|
| Package Name | `com.example.bazaaro` | `com.example.shivshambhu` |
| Application ID | `com.example.bazaaro` | `com.example.shivshambhu` |
| Namespace | `com.example.bazaaro` | `com.example.shivshambhu` |

---

## **⚠️ Important Notes:**

1. **Existing users** won't be able to update the app automatically (different package name)
2. **Firebase data** from old app won't automatically transfer
3. **You'll need to migrate users** if you had existing installations
4. **Consider keeping both apps** in Firebase if you have existing users

---

## **Next Steps After Firebase Setup:**

Once you've completed the Firebase setup and downloaded the new `google-services.json`:

1. Replace the file in your project
2. Run: `gradlew clean assembleDebug`
3. Upload the new APK to Firebase App Distribution
4. Share with testers!

Good luck! 🚀
