# PowerShell Script to Rename Package
Write-Host "Renaming package from com.example.bazaaro to com.example.shivshambhu..." -ForegroundColor Cyan

# Get all Kotlin files
$files = Get-ChildItem -Path "app\src\main\java" -Filter "*.kt" -Recurse
$updatedFiles = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -ErrorAction SilentlyContinue
    if ($content) {
        $originalContent = $content
        $content = $content -replace 'package com\.example\.bazaaro', 'package com.example.shivshambhu'
        $content = $content -replace 'import com\.example\.bazaaro', 'import com.example.shivshambhu'
        
        if ($content -ne $originalContent) {
            Set-Content -Path $file.FullName -Value $content -NoNewline
            $updatedFiles++
            Write-Host "Updated: $($file.Name)" -ForegroundColor Green
        }
    }
}

Write-Host "Files updated: $updatedFiles" -ForegroundColor Green

# Rename directory
$oldPath = "app\src\main\java\com\example\bazaaro"
$newPath = "app\src\main\java\com\example\shivshambhu"

if (Test-Path $oldPath) {
    Move-Item -Path $oldPath -Destination $newPath -Force
    Write-Host "Directory renamed!" -ForegroundColor Green
}

Write-Host "Done! Now run: gradlew clean assembleDebug" -ForegroundColor Cyan
