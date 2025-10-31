@echo off
echo ========================================
echo   ShivShambhu App - APK Builder
echo ========================================
echo.

echo [1/3] Cleaning previous builds...
call gradlew clean

echo.
echo [2/3] Building Debug APK...
call gradlew assembleDebug

echo.
echo [3/3] Build Complete!
echo.
echo ========================================
echo   APK Location:
echo   app\build\outputs\apk\debug\app-debug.apk
echo ========================================
echo.
echo Next Steps:
echo 1. Go to Firebase Console: https://console.firebase.google.com/project/shivshambhu-52131/appdistribution
echo 2. Click "Get Started" or "Distribute"
echo 3. Upload the APK file
echo 4. Add tester emails
echo 5. Click "Distribute"
echo.
echo Press any key to open APK folder...
pause > nul
explorer app\build\outputs\apk\debug
