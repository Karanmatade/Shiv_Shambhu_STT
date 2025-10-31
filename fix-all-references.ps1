# Fix all remaining com.example.bazaaro references
Write-Host "Fixing all remaining package references..." -ForegroundColor Cyan

$files = Get-ChildItem -Path "app\src" -Filter "*.kt" -Recurse

$totalFixed = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -ErrorAction SilentlyContinue
    if ($content) {
        $originalContent = $content
        
        # Replace ALL occurrences of the old package name
        $content = $content -replace 'com\.example\.bazaaro', 'com.example.shivshambhu'
        
        if ($content -ne $originalContent) {
            Set-Content -Path $file.FullName -Value $content -NoNewline
            $totalFixed++
            Write-Host "Fixed: $($file.FullName)" -ForegroundColor Green
        }
    }
}

Write-Host "Total files fixed: $totalFixed" -ForegroundColor Green
Write-Host "Done!" -ForegroundColor Cyan
