@echo off
echo ========================================
echo ShivShambhu User App - Build and Run
echo ========================================
echo.

echo Step 1: Cleaning project...
call gradlew clean
if errorlevel 1 goto error

echo.
echo Step 2: Building debug APK...
call gradlew :app:assembleDebug
if errorlevel 1 goto error

echo.
echo Step 3: Installing on device...
call gradlew :app:installDebug
if errorlevel 1 goto error

echo.
echo Step 4: Launching app...
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell am start -n com.example.shivshambhu/.app.MainActivity

echo.
echo ========================================
echo SUCCESS! App is now running.
echo ========================================
pause
exit /b 0

:error
echo.
echo ========================================
echo ERROR! Build failed.
echo ========================================
pause
exit /b 1
