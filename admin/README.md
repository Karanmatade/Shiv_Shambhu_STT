# ShivShambhu Admin App

This is the admin application for the ShivShambhu e-commerce platform. It allows administrators to manage products, orders, users, and view analytics.

## Features

- Product Management (add, edit, delete products)
- Order Management (view and update order status)
- User Management (view user accounts)
- Analytics Dashboard (sales and user analytics)
- Admin Authentication

## Setup

1. Open the project in Android Studio
2. Build and run the admin module

## Architecture

The admin app follows the same architecture as the main app:
- Kotlin with Jetpack Compose
- MVVM architecture pattern
- Hilt for dependency injection
- Firebase for backend services
- Shared data models with the main app

## Firebase Integration

The admin app shares the same Firebase project as the main app:
- Firestore for data storage
- Firebase Authentication for admin login
- Firebase Storage for media files

## Screens

- Login Screen
- Dashboard
- Products Management
- Orders Management
- Users Management
- Analytics