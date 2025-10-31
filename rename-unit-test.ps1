$oldPath = "app\src\test\java\com\example\bazaaro"
$newPath = "app\src\test\java\com\example\shivshambhu"

if (Test-Path $oldPath) {
    New-Item -ItemType Directory -Path $newPath -Force | Out-Null
    Copy-Item "$oldPath\*" $newPath -Recurse -Force
    Remove-Item $oldPath -Recurse -Force
    Write-Host "Unit test package renamed successfully"
}
