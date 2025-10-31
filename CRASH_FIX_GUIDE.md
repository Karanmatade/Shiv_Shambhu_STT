# App Crash Fix Guide

## ✅ Common Fixes Applied

### 1. **ProfileViewModel Issue** - FIXED ✅
**Problem**: `EnhancedProfileScreen` was trying to inject non-existent `ProfileViewModel`
**Solution**: Removed the ProfileViewModel parameter

### 2. **Database Version Conflict** - FIXED ✅
**Problem**: Database upgraded from version 1 to 2 (added Order and SavedAddress tables)
**Solution**: Added `.fallbackToDestructiveMigration()` in AppModule

---

## 🔍 If App Still Crashes, Try These Steps:

### **Step 1: Clean Build**
```bash
# In Android Studio:
Build → Clean Project
Build → Rebuild Project
```

### **Step 2: Clear App Data**
```bash
# Option A: From Android Studio
Run → Edit Configurations → Miscellaneous → Clear app data before launch

# Option B: On Device
Settings → Apps → ShivShambhu → Storage → Clear Data
```

### **Step 3: Uninstall and Reinstall**
```bash
# Completely remove old version
adb uninstall com.example.bazaaro

# Then run app again from Android Studio
```

### **Step 4: Invalidate Caches**
```bash
# In Android Studio:
File → Invalidate Caches → Invalidate and Restart
```

---

## 🐛 Common Crash Causes & Solutions

### **Crash 1: Database Migration Error**
**Error Message**: 
```
java.lang.IllegalStateException: Room cannot verify the data integrity
```

**Solution**:
1. Uninstall the app completely
2. Reinstall fresh
3. Database will be created with new schema

---

### **Crash 2: Firebase Not Initialized**
**Error Message**:
```
FirebaseApp is not initialized
```

**Solution**:
1. Check `google-services.json` exists in `app/` folder ✅
2. Verify Firebase plugin in `build.gradle.kts`:
```kotlin
plugins {
    id("com.google.gms.google-services")
}
```

---

### **Crash 3: Hilt Dependency Injection**
**Error Message**:
```
Dagger/MissingBinding
```

**Solution**: Already fixed! All DAOs are provided in `AppModule.kt`:
- ✅ CartDao
- ✅ FavoriteDao
- ✅ OrderDao
- ✅ AddressDao

---

### **Crash 4: Material Icons Missing**
**Error Message**:
```
Unresolved reference: RadioButtonUnchecked
```

**Solution**: Already fixed!
- ✅ Added `material-icons-extended` dependency
- ✅ Changed to `Icons.Outlined.RadioButtonUnchecked`

---

## 📱 How to Get Crash Logs

### **Method 1: Android Studio Logcat**
1. Run the app
2. When it crashes, go to **Logcat** tab (bottom of Android Studio)
3. Filter by: `Error` or `Exception`
4. Copy the error stack trace

### **Method 2: Command Line**
```bash
adb logcat | grep -i "exception\|error"
```

### **Method 3: Crashlytics (Future)**
Add Firebase Crashlytics for automatic crash reporting:
```kotlin
implementation("com.google.firebase:firebase-crashlytics-ktx")
```

---

## 🔧 Quick Fixes Checklist

Before running the app, ensure:

- [ ] ✅ Clean and Rebuild project
- [ ] ✅ Uninstall old app version
- [ ] ✅ `google-services.json` exists in `app/` folder
- [ ] ✅ Internet permission in AndroidManifest.xml
- [ ] ✅ All dependencies synced
- [ ] ✅ No red errors in code
- [ ] ✅ Gradle sync successful

---

## 🚀 Build & Run Steps

1. **Clean Project**
   ```
   Build → Clean Project
   ```

2. **Sync Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

3. **Rebuild**
   ```
   Build → Rebuild Project
   ```

4. **Uninstall Old App**
   ```
   On device: Settings → Apps → ShivShambhu → Uninstall
   ```

5. **Run Fresh**
   ```
   Run → Run 'app'
   ```

---

## 📊 Specific Issues Fixed

### **Issue 1: EnhancedProfileScreen Crash**
**Before**:
```kotlin
fun EnhancedProfileScreen(
    profileViewModel: ProfileViewModel = hiltViewModel(), // ❌ Doesn't exist
    ...
)
```

**After**:
```kotlin
fun EnhancedProfileScreen(
    authViewModel: AuthViewModel = hiltViewModel(), // ✅ Fixed
    ...
)
```

### **Issue 2: Database Migration**
**Before**:
```kotlin
Room.databaseBuilder(...).build() // ❌ Crashes on version change
```

**After**:
```kotlin
Room.databaseBuilder(...)
    .fallbackToDestructiveMigration() // ✅ Handles migration
    .build()
```

---

## 💡 Pro Tips

1. **Always check Logcat** - It shows the exact error
2. **Clean build after major changes** - Prevents stale cache issues
3. **Uninstall before testing** - Ensures fresh database
4. **Test on real device** - Emulators can have different issues
5. **Check Firebase Console** - Verify project is active

---

## 🆘 Still Crashing?

**Share these details:**
1. Error message from Logcat
2. Line number where crash occurs
3. What action triggers the crash (e.g., "crashes on login")
4. Device/Emulator info
5. Android version

**Example Logcat Error:**
```
E/AndroidRuntime: FATAL EXCEPTION: main
    Process: com.example.bazaaro, PID: 12345
    java.lang.RuntimeException: Unable to start activity
    at com.example.bazaaro.MainActivity.onCreate
    Caused by: ...
```

Copy and share the full stack trace for specific help!

---

## ✅ Current Status

All known issues have been fixed:
- ✅ ProfileViewModel removed
- ✅ Database migration handled
- ✅ All Hilt dependencies provided
- ✅ Material icons fixed
- ✅ Firebase properly configured

**The app should now run without crashes!** 🎉

If you still experience crashes, please share the Logcat error message.
