# Rename test package directories from bazaaro to shivshambhu

# AndroidTest directory
$androidTestOld = "app\src\androidTest\java\com\example\bazaaro"
$androidTestNew = "app\src\androidTest\java\com\example\shivshambhu"

if (Test-Path $androidTestOld) {
    Write-Host "Renaming androidTest package directory..."
    New-Item -ItemType Directory -Path $androidTestNew -Force | Out-Null
    Copy-Item "$androidTestOld\*" $androidTestNew -Recurse -Force
    Remove-Item $androidTestOld -Recurse -Force
    Write-Host "✓ androidTest package renamed"
} else {
    Write-Host "androidTest bazaaro directory not found (may already be renamed)"
}

# Unit Test directory
$unitTestOld = "app\src\test\java\com\example\bazaaro"
$unitTestNew = "app\src\test\java\com\example\shivshambhu"

if (Test-Path $unitTestOld) {
    Write-Host "Renaming unit test package directory..."
    New-Item -ItemType Directory -Path $unitTestNew -Force | Out-Null
    Copy-Item "$unitTestOld\*" $unitTestNew -Recurse -Force
    Remove-Item $unitTestOld -Recurse -Force
    Write-Host "✓ Unit test package renamed"
} else {
    Write-Host "Unit test bazaaro directory not found (may already be renamed)"
}

Write-Host "`nPackage rename complete!"
