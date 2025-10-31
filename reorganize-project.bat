@echo off
echo ========================================
echo ShivShambhu Project Reorganization
echo ========================================
echo.

set SOURCE=c:\Users\matad\OneDrive\Documents\GitHub\ShivShambhu
set TARGET=c:\Users\matad\OneDrive\Documents\GitHub\ShivShambhu_Organized\ShivShambhu

echo Creating folder structure...
mkdir "%TARGET%\UserApp" 2>nul
mkdir "%TARGET%\AdminApp" 2>nul
mkdir "%TARGET%\Website" 2>nul
mkdir "%TARGET%\Documentation" 2>nul
mkdir "%TARGET%\Screenshots" 2>nul

echo.
echo Copying User App files...
xcopy "%SOURCE%\app" "%TARGET%\UserApp\app\" /E /I /Y /Q
xcopy "%SOURCE%\gradle" "%TARGET%\UserApp\gradle\" /E /I /Y /Q
copy "%SOURCE%\build.gradle.kts" "%TARGET%\UserApp\" /Y >nul
copy "%SOURCE%\settings.gradle.kts" "%TARGET%\UserApp\" /Y >nul
copy "%SOURCE%\gradle.properties" "%TARGET%\UserApp\" /Y >nul
copy "%SOURCE%\gradlew" "%TARGET%\UserApp\" /Y >nul
copy "%SOURCE%\gradlew.bat" "%TARGET%\UserApp\" /Y >nul
copy "%SOURCE%\.gitignore" "%TARGET%\UserApp\" /Y >nul
if exist "%SOURCE%\local.properties" copy "%SOURCE%\local.properties" "%TARGET%\UserApp\" /Y >nul

echo Copying Admin App files...
xcopy "%SOURCE%\admin" "%TARGET%\AdminApp\" /E /I /Y /Q

echo Copying Documentation files...
copy "%SOURCE%\*.md" "%TARGET%\Documentation\" /Y >nul
copy "%SOURCE%\*.bat" "%TARGET%\Documentation\" /Y >nul
copy "%SOURCE%\*.ps1" "%TARGET%\Documentation\" /Y >nul
copy "%SOURCE%\*.py" "%TARGET%\Documentation\" /Y >nul
copy "%SOURCE%\*.docx" "%TARGET%\Documentation\" /Y >nul

echo Copying Screenshots...
copy "%SOURCE%\*.png" "%TARGET%\Screenshots\" /Y >nul

echo.
echo ========================================
echo Reorganization Complete!
echo ========================================
echo.
echo New organized structure created at:
echo %TARGET%
echo.
echo Folder Structure:
echo   ShivShambhu/
echo     - UserApp/        (Android Customer App)
echo     - AdminApp/       (Android Admin App)
echo     - Website/        (E-Commerce Website - Empty, add if exists)
echo     - Documentation/  (All guides and scripts)
echo     - Screenshots/    (App screenshots)
echo.
echo You can now open the organized folder!
echo.
pause
