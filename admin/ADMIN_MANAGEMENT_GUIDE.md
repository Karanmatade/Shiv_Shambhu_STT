# Admin Management Guide - ShivShambhu Admin App

## 📋 Admin Collection Structure

Your Firestore `admins` collection should have the following structure:

```
admins/
  └── {adminUID}/
      ├── uid: String (Firebase Auth UID)
      ├── email: String (Admin email)
      ├── name: String (Admin display name)
      ├── role: String ("super_admin" | "admin" | "moderator")
      ├── isActive: Boolean (true/false)
      ├── createdAt: Number (Timestamp in milliseconds)
      ├── lastLoginAt: Number (Timestamp in milliseconds)
      ├── lastLoginIP: String (Optional - IP address)
      ├── permissions: Map (Optional - Custom permissions)
      └── createdBy: String (Optional - UID of admin who created this admin)
```

## 🔐 Admin Roles

### 1. **Super Admin** (`super_admin`)
- Full access to all features
- Can add/remove other admins
- Can manage all orders, products, and users
- Can view analytics

### 2. **Admin** (`admin`)
- Can manage orders (update status)
- Can manage products (add/edit/delete)
- Can view users
- Can view analytics

### 3. **Moderator** (`moderator`)
- Can view orders
- Can update order status
- Can view products (read-only)
- Can view users (read-only)

## ➕ How to Add a New Admin

### Method 1: Using Firebase Console (Recommended)

1. **Create Firebase Auth Account:**
   - Go to: https://console.firebase.google.com/u/0/project/shivshambhu-52131/authentication/users
   - Click "Add user"
   - Enter email and password
   - Copy the UID (e.g., `vZ09C7owRWNKKhpmbjs4cborzLI3`)

2. **Create Admin Document in Firestore:**
   - Go to: https://console.firebase.google.com/u/0/project/shivshambhu-52131/firestore/databases/-default-/data/~2Fadmins
   - Click "Add document"
   - Document ID: Paste the UID from step 1
   - Add fields:

```
Field Name       | Type    | Value
-----------------|---------|---------------------------------
uid              | string  | vZ09C7owRWNKKhpmbjs4cborzLI3
email            | string  | admin@shivshambhu.com
name             | string  | Admin Name
role             | string  | admin
isActive         | boolean | true
createdAt        | number  | 1729411200000 (current timestamp)
lastLoginAt      | number  | 0
lastLoginIP      | string  | N/A
createdBy        | string  | system
```

3. **Save the document**

### Method 2: Using Firebase Console - Quick Template

Copy and paste this JSON in Firestore (replace values):

```json
{
  "uid": "PASTE_FIREBASE_AUTH_UID_HERE",
  "email": "admin@example.com",
  "name": "Admin Name",
  "role": "admin",
  "isActive": true,
  "createdAt": 1729411200000,
  "lastLoginAt": 0,
  "lastLoginIP": "N/A",
  "createdBy": "system"
}
```

## 📝 Example Admin Entries

### Super Admin Example:
```
Document ID: vZ09C7owRWNKKhpmbjs4cborzLI3

uid: "vZ09C7owRWNKKhpmbjs4cborzLI3"
email: "superadmin@shivshambhu.com"
name: "Super Admin"
role: "super_admin"
isActive: true
createdAt: 1729411200000
lastLoginAt: 1729415000000
lastLoginIP: "N/A"
createdBy: "system"
```

### Regular Admin Example:
```
Document ID: abc123xyz456def789

uid: "abc123xyz456def789"
email: "admin@shivshambhu.com"
name: "John Doe"
role: "admin"
isActive: true
createdAt: 1729411800000
lastLoginAt: 1729415600000
lastLoginIP: "N/A"
createdBy: "vZ09C7owRWNKKhpmbjs4cborzLI3"
```

### Moderator Example:
```
Document ID: xyz789abc123ghi456

uid: "xyz789abc123ghi456"
email: "moderator@shivshambhu.com"
name: "Jane Smith"
role: "moderator"
isActive: true
createdAt: 1729412400000
lastLoginAt: 1729416200000
lastLoginIP: "N/A"
createdBy: "vZ09C7owRWNKKhpmbjs4cborzLI3"
```

## 🔒 Security Features

### 1. **Admin Verification**
- Admin app checks `admins` collection on login
- If user is not in `admins` collection, login fails
- Only users with valid admin documents can access the app

### 2. **Active Status Check**
- `isActive: false` prevents login even with valid credentials
- Use this to temporarily disable admin access

### 3. **Last Login Tracking**
- `lastLoginAt` updates automatically on each login
- Track admin activity and suspicious logins

### 4. **Role-Based Access**
- Different roles have different permissions
- Implement role checks in the app for sensitive operations

## 🛡️ Firestore Security Rules

Add these rules to protect the `admins` collection:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Admins collection - Only admins can read, super_admins can write
    match /admins/{adminId} {
      allow read: if request.auth != null && 
                     exists(/databases/$(database)/documents/admins/$(request.auth.uid));
      allow write: if request.auth != null && 
                      get(/databases/$(database)/documents/admins/$(request.auth.uid)).data.role == 'super_admin';
    }
    
    // Users collection - Admins can read all
    match /users/{userId} {
      allow read: if request.auth != null && 
                     exists(/databases/$(database)/documents/admins/$(request.auth.uid));
      allow write: if false; // Admins should not modify user data
    }
    
    // Orders collection - Admins can read and update status
    match /orders/{orderId} {
      allow read: if request.auth != null && 
                     exists(/databases/$(database)/documents/admins/$(request.auth.uid));
      allow update: if request.auth != null && 
                       exists(/databases/$(database)/documents/admins/$(request.auth.uid)) &&
                       request.resource.data.diff(resource.data).affectedKeys().hasOnly(['orderStatus', 'lastUpdated']);
    }
    
    // Products collection - Admins can manage
    match /products/{productId} {
      allow read: if true; // Anyone can read products
      allow write: if request.auth != null && 
                      exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }
  }
}
```

## 🚨 Important Notes

1. **Never share admin credentials** - Each admin should have their own account
2. **Use strong passwords** - Minimum 12 characters with special characters
3. **Regularly review admin list** - Remove inactive admins
4. **Monitor last login times** - Detect suspicious activity
5. **Backup admin list** - Keep a secure record of all admin UIDs

## 📊 Current Admin

Based on your Firestore URL, you have one admin:
- **UID:** `vZ09C7owRWNKKhpmbjs4cborzLI3`
- **Collection:** `admins`
- **Document:** `vZ09C7owRWNKKhpmbjs4cborzLI3`

Make sure this document has all the required fields listed above!

## 🔄 Updating Existing Admin

To update your existing admin document:

1. Go to: https://console.firebase.google.com/u/0/project/shivshambhu-52131/firestore/databases/-default-/data/~2Fadmins~2FvZ09C7owRWNKKhpmbjs4cborzLI3
2. Click "Add field" for any missing fields
3. Ensure these fields exist:
   - `uid` (string)
   - `email` (string)
   - `name` (string)
   - `role` (string) - Set to "super_admin"
   - `isActive` (boolean) - Set to true
   - `createdAt` (number) - Current timestamp
   - `lastLoginAt` (number) - Will update on login
   - `lastLoginIP` (string) - "N/A"

## 📞 Support

If you need help adding admins or have questions, refer to this guide or check the Firebase Console documentation.

---

**Last Updated:** October 20, 2025
**Version:** 1.0
