# Using Material Icons Extended in Admin Module

This document explains how to use the Material Icons Extended library in the admin module, including the Visibility and VisibilityOff icons.

## Prerequisites

The material-icons-extended dependency has already been added to the admin module's build.gradle.kts file:

```kotlin
implementation(libs.androidx.material.icons.extended)
```

This is using the version catalog entry defined in `gradle/libs.versions.toml`.

## How to Use Visibility Icons

To use the Visibility and VisibilityOff icons in your Compose components, add these imports to your Kotlin file:

```kotlin
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
```

## Example Usage

Here's a simple example of how to use these icons in a password field:

```kotlin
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
        }
    )
}
```

## After Making Changes

After adding these imports to your files, make sure to sync your project with Gradle files to ensure the dependencies are properly resolved.