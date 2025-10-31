# Using Visibility Icons in Admin Module

This document explains how to use the Visibility and VisibilityOff icons from the Material Icons Extended library in the admin module.

## Prerequisites

The material-icons-extended dependency is already configured in the admin module. You can verify this in:
- `admin/build.gradle.kts`: Contains `implementation(libs.androidx.material.icons.extended)`
- `gradle/libs.versions.toml`: Contains the version catalog entry

## Required Imports

To use the Visibility icons in your Kotlin files, add these imports:

```kotlin
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
```

## Example Implementation

Here's a complete example of how to implement a password field with visibility toggle:

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordTextField() {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            val image = if (passwordVisible) {
                Icons.Filled.Visibility
            } else {
                Icons.Filled.VisibilityOff
            }

            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = image,
                    contentDescription = if (passwordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    }
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
```

## Key Points

1. The `passwordVisible` state controls whether the password is masked or visible
2. `VisualTransformation.None` shows the password text
3. `PasswordVisualTransformation()` masks the password text
4. The `trailingIcon` parameter adds the visibility toggle button
5. `Icons.Filled.Visibility` is the eye icon (when password is visible)
6. `Icons.Filled.VisibilityOff` is the eye with a slash icon (when password is hidden)

## Troubleshooting

If you encounter "Unresolved reference" errors:

1. Make sure you've added the required imports
2. Sync your project with Gradle files (in Android Studio: File → Sync Project with Gradle Files)
3. Clean and rebuild the project if needed

The dependency is already properly configured, so these steps should resolve any import issues.