# ShivShambhu Project Reorganization Script
# This script creates a clean organized folder structure

Write-Host "=== ShivShambhu Project Reorganization ===" -ForegroundColor Cyan
Write-Host ""

$sourceRoot = "c:\Users\matad\OneDrive\Documents\GitHub\ShivShambhu"
$targetRoot = "c:\Users\matad\OneDrive\Documents\GitHub\ShivShambhu_Organized"

# Create main organized folder
Write-Host "Creating organized folder structure..." -ForegroundColor Yellow
New-Item -ItemType Directory -Force -Path $targetRoot | Out-Null

# Create subfolders
$folders = @(
    "$targetRoot\ShivShambhu",
    "$targetRoot\ShivShambhu\UserApp",
    "$targetRoot\ShivShambhu\AdminApp",
    "$targetRoot\ShivShambhu\Website",
    "$targetRoot\ShivShambhu\Documentation",
    "$targetRoot\ShivShambhu\Screenshots"
)

foreach ($folder in $folders) {
    New-Item -ItemType Directory -Force -Path $folder | Out-Null
    Write-Host "Created: $folder" -ForegroundColor Green
}

Write-Host ""
Write-Host "Copying User App files..." -ForegroundColor Yellow

# Copy User App (main app folder)
$userAppItems = @(
    "app",
    "gradle",
    "build.gradle.kts",
    "settings.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    "local.properties",
    ".gitignore"
)

foreach ($item in $userAppItems) {
    $sourcePath = Join-Path $sourceRoot $item
    if (Test-Path $sourcePath) {
        $targetPath = Join-Path "$targetRoot\ShivShambhu\UserApp" $item
        Copy-Item -Path $sourcePath -Destination $targetPath -Recurse -Force
        Write-Host "  Copied: $item" -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "Copying Admin App files..." -ForegroundColor Yellow

# Copy Admin App
$adminPath = Join-Path $sourceRoot "admin"
if (Test-Path $adminPath) {
    Copy-Item -Path $adminPath -Destination "$targetRoot\ShivShambhu\AdminApp" -Recurse -Force
    Write-Host "  Copied: admin folder" -ForegroundColor Green
}

Write-Host ""
Write-Host "Copying Documentation files..." -ForegroundColor Yellow

# Copy Documentation
$docFiles = Get-ChildItem -Path $sourceRoot -Filter "*.md"
foreach ($file in $docFiles) {
    Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Documentation" -Force
    Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
}

# Copy batch files
$batchFiles = Get-ChildItem -Path $sourceRoot -Filter "*.bat"
foreach ($file in $batchFiles) {
    Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Documentation" -Force
    Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
}

# Copy PowerShell scripts
$psFiles = Get-ChildItem -Path $sourceRoot -Filter "*.ps1"
foreach ($file in $psFiles) {
    if ($file.Name -ne "reorganize-project.ps1") {
        Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Documentation" -Force
        Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
    }
}

# Copy Python scripts
$pyFiles = Get-ChildItem -Path $sourceRoot -Filter "*.py"
foreach ($file in $pyFiles) {
    Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Documentation" -Force
    Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
}

# Copy Word document
$docxFiles = Get-ChildItem -Path $sourceRoot -Filter "*.docx"
foreach ($file in $docxFiles) {
    Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Documentation" -Force
    Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
}

Write-Host ""
Write-Host "Copying Screenshots..." -ForegroundColor Yellow

# Copy Screenshots
$imageFiles = Get-ChildItem -Path $sourceRoot -Filter "*.png"
foreach ($file in $imageFiles) {
    Copy-Item -Path $file.FullName -Destination "$targetRoot\ShivShambhu\Screenshots" -Force
    Write-Host "  Copied: $($file.Name)" -ForegroundColor Green
}

Write-Host ""
Write-Host "Creating main README..." -ForegroundColor Yellow

# Create main README
$readmeContent = @"
# ShivShambhu E-Commerce Platform

A complete e-commerce solution with Android apps and website.

## 📁 Project Structure

\`\`\`
ShivShambhu/
├── UserApp/              # Android User App (Customer-facing)
│   ├── app/              # Main application code
│   ├── gradle/           # Gradle wrapper files
│   ├── build.gradle.kts  # Build configuration
│   └── ...
│
├── AdminApp/             # Android Admin App (Management)
│   ├── app/              # Admin application code
│   ├── gradle/           # Gradle wrapper files
│   └── ...
│
├── Website/              # E-Commerce Website
│   ├── index.html        # Home page
│   ├── products.html     # Products page
│   ├── cart.html         # Shopping cart
│   ├── checkout.html     # Checkout page
│   ├── css/              # Stylesheets
│   ├── js/               # JavaScript files
│   └── images/           # Product images
│
├── Documentation/        # All project documentation
│   ├── README.md         # Main documentation
│   ├── FIREBASE_SETUP.md # Firebase setup guide
│   ├── *.md              # Other guides
│   ├── *.bat             # Build scripts
│   └── *.ps1             # PowerShell scripts
│
└── Screenshots/          # App screenshots
    ├── HomeScreen.png
    ├── Cart.png
    └── ProductDetails.png
\`\`\`

## 🚀 Quick Start

### User App (Android)
1. Open \`UserApp\` folder in Android Studio
2. Sync Gradle files
3. Run on emulator or device

### Admin App (Android)
1. Open \`AdminApp\` folder in Android Studio
2. Sync Gradle files
3. Run on emulator or device

### Website
1. Navigate to \`Website\` folder
2. Open \`index.html\` in browser
3. Or use \`launch-website.bat\`

## 🔥 Firebase Configuration

Both apps and website use Firebase:
- **Project ID**: shivshambhu-52131
- **Authentication**: Email/Password
- **Firestore**: Real-time database
- **Collections**: users, orders, products

See \`Documentation/FIREBASE_SETUP.md\` for details.

## ✨ Features

### User App
- Browse products by category
- Add to cart & favorites
- Category-based discounts (Jerseys 20%, Polo Shirts 15%, Others 10%)
- Smart delivery (FREE for 2+ items)
- Multiple payment methods
- Order tracking
- Address management
- User authentication

### Admin App
- Dashboard with analytics
- Order management (update status)
- Product management (CRUD)
- User management
- Real-time synchronization

### Website
- Responsive design
- Firebase authentication
- Real-time order sync
- Shopping cart
- Checkout process
- User profile & order history

## 📱 Social Media

- **YouTube**: [@shivshambhu_creations](https://youtube.com/@shivshambhu_creations?si=RPDvsT-WCtsTbZhT)
- **Instagram**: [@shivshambhu_creations](https://www.instagram.com/shivshambhu_creations)
- **Facebook**: [ShivShambhu Creations](https://www.facebook.com/share/1As4oSbSpf/)
- **WhatsApp**: [Join Community](https://whatsapp.com/channel/0029VbBCZO72f3EMrUHKP42j)

## 📄 License

All rights reserved © ShivShambhu Creations

## 🛠️ Tech Stack

- **Android**: Kotlin, Jetpack Compose, Room, Hilt, Firebase
- **Website**: HTML5, CSS3, JavaScript, Firebase
- **Backend**: Firebase Firestore, Firebase Authentication
- **Currency**: Indian Rupees (₹)

---

**Created with ❤️ by ShivShambhu Creations**
"@

Set-Content -Path "$targetRoot\ShivShambhu\README.md" -Value $readmeContent -Encoding UTF8
Write-Host "  Created: README.md" -ForegroundColor Green

Write-Host ""
Write-Host "=== Reorganization Complete! ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "New organized structure created at:" -ForegroundColor Green
Write-Host "$targetRoot" -ForegroundColor Yellow
Write-Host ""
Write-Host "Folder Structure:" -ForegroundColor Green
Write-Host "  ShivShambhu/" -ForegroundColor White
Write-Host "    ├── UserApp/        (Android Customer App)" -ForegroundColor Cyan
Write-Host "    ├── AdminApp/       (Android Admin App)" -ForegroundColor Cyan
Write-Host "    ├── Website/        (E-Commerce Website)" -ForegroundColor Cyan
Write-Host "    ├── Documentation/  (All guides & scripts)" -ForegroundColor Cyan
Write-Host "    ├── Screenshots/    (App screenshots)" -ForegroundColor Cyan
Write-Host "    └── README.md       (Main documentation)" -ForegroundColor Cyan
Write-Host ""
Write-Host "You can now open the organized folder!" -ForegroundColor Green
