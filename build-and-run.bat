@echo off
echo ========================================
echo   SHIVSHAMBHU - Build and Deploy Script
echo ========================================
echo.

echo [1/4] Cleaning project...
call gradlew clean
if %errorlevel% neq 0 (
    echo ERROR: Clean failed!
    pause
    exit /b %errorlevel%
)
echo ✓ Clean complete
echo.

echo [2/4] Building project...
call gradlew build
if %errorlevel% neq 0 (
    echo ERROR: Build failed!
    pause
    exit /b %errorlevel%
)
echo ✓ Build complete
echo.

echo [3/4] Installing on device...
call gradlew installDebug
if %errorlevel% neq 0 (
    echo ERROR: Installation failed!
    echo Make sure a device is connected or emulator is running
    pause
    exit /b %errorlevel%
)
echo ✓ Installation complete
echo.

echo [4/4] Opening logcat...
echo Watch for:
echo   - "Firebase initialized"
echo   - "FCM Token: [your-token]"
echo   - "Notification channel created"
echo.
echo Press Ctrl+C to exit logcat
echo.
adb logcat -s ShivShambhuApp:D FCMService:D

pause
