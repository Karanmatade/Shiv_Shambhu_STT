# App Icon Setup Instructions

## To Update the App Launcher Icon with ShivShambhu Logo:

### Option 1: Using Android Studio (Recommended)

1. Right-click on `res` folder in Android Studio
2. Select **New → Image Asset**
3. In the Asset Studio window:
   - Asset Type: **Image**
   - Path: Browse and select `res/drawable/shivshambhu_logo.png`
   - Name: `ic_launcher`
   - Trim: **Yes** (to remove extra padding)
   - Resize: Adjust as needed
4. Click **Next** then **Finish**

This will automatically generate all required icon sizes for different screen densities.

### Option 2: Manual Copy (Quick Fix)

Copy `shivshambhu_logo.png` to these folders (rename to `ic_launcher.png`):
- `app/src/main/res/mipmap-mdpi/ic_launcher.png` (48x48)
- `app/src/main/res/mipmap-hdpi/ic_launcher.png` (72x72)
- `app/src/main/res/mipmap-xhdpi/ic_launcher.png` (96x96)
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (144x144)
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (192x192)

### Option 3: Use Online Tool

1. Go to https://icon.kitchen/ or https://romannurik.github.io/AndroidAssetStudio/
2. Upload `shivshambhu_logo.png`
3. Download the generated icon pack
4. Replace the mipmap folders in your project

## Current Status:
✅ Product images are now loading from `drawable` folder
✅ Login/Signup screens now show ShivShambhu logo
✅ All images are properly configured

After updating the app icon, uninstall the old app and reinstall to see the new icon!
