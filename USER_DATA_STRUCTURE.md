# User Data Structure - ShivShambhu App

## 📋 Firestore `users` Collection Structure

Your existing user document at:
`https://console.firebase.google.com/u/0/project/shivshambhu-52131/firestore/databases/-default-/data/~2Fusers~2FArO148sGseVt8EYhkobBk54n1JI3`

Should have the following complete structure:

```
users/
  └── {userUID}/
      ├── userId: String (Firebase Auth UID)
      ├── email: String (User's email address)
      ├── name: String (User's display name)
      ├── phoneNumber: String (User's phone number - optional)
      ├── photoUrl: String (User's profile photo URL - optional)
      ├── isEmailVerified: Boolean (Email verification status)
      ├── accountStatus: String ("active" | "suspended" | "deleted")
      ├── userType: String ("customer" | "premium" | "vip")
      ├── totalOrders: Number (Total number of orders placed)
      ├── totalSpent: Number (Total amount spent)
      ├── createdAt: Number (Account creation timestamp)
      ├── lastLoginAt: Number (Last login timestamp)
      └── lastUpdatedAt: Number (Last update timestamp)
```

## 📝 Complete Field Descriptions

### Core Identity Fields

#### 1. **userId** (String)
- **Value:** Firebase Authentication UID
- **Example:** `"ArO148sGseVt8EYhkobBk54n1JI3"`
- **Purpose:** Unique identifier for the user
- **Required:** Yes
- **Auto-filled:** Yes (from Firebase Auth)

#### 2. **email** (String)
- **Value:** User's email address
- **Example:** `"user@example.com"`
- **Purpose:** Login credential and communication
- **Required:** Yes
- **Auto-filled:** Yes (from Firebase Auth)

#### 3. **name** (String)
- **Value:** User's full name or display name
- **Example:** `"John Doe"`
- **Purpose:** Display in UI and orders
- **Required:** Yes
- **Auto-filled:** Yes (from signup form)

### Optional Profile Fields

#### 4. **phoneNumber** (String)
- **Value:** User's phone number with country code
- **Example:** `"+919876543210"` or `""` (empty if not provided)
- **Purpose:** Contact and order delivery
- **Required:** No
- **Auto-filled:** Yes (if provided in Firebase Auth)

#### 5. **photoUrl** (String)
- **Value:** URL to user's profile photo
- **Example:** `"https://example.com/photo.jpg"` or `""` (empty if not set)
- **Purpose:** Display user avatar
- **Required:** No
- **Auto-filled:** Yes (if set in Firebase Auth)

### Account Status Fields

#### 6. **isEmailVerified** (Boolean)
- **Value:** Email verification status
- **Example:** `true` or `false`
- **Purpose:** Security and trust indicator
- **Required:** Yes
- **Auto-filled:** Yes (from Firebase Auth)

#### 7. **accountStatus** (String)
- **Value:** Current account status
- **Options:**
  - `"active"` - Normal, active account
  - `"suspended"` - Temporarily suspended
  - `"deleted"` - Marked for deletion
- **Default:** `"active"`
- **Purpose:** Account management and moderation
- **Required:** Yes
- **Auto-filled:** Yes (defaults to "active")

#### 8. **userType** (String)
- **Value:** User tier or type
- **Options:**
  - `"customer"` - Regular customer
  - `"premium"` - Premium member
  - `"vip"` - VIP member
- **Default:** `"customer"`
- **Purpose:** Loyalty programs and special features
- **Required:** Yes
- **Auto-filled:** Yes (defaults to "customer")

### Analytics Fields

#### 9. **totalOrders** (Number)
- **Value:** Total number of orders placed
- **Example:** `0`, `5`, `25`
- **Default:** `0`
- **Purpose:** User analytics and loyalty tracking
- **Required:** Yes
- **Auto-filled:** Yes (starts at 0, increments with orders)
- **Updated:** Automatically when order is placed

#### 10. **totalSpent** (Number)
- **Value:** Total amount spent in rupees
- **Example:** `0.0`, `1500.50`, `25000.00`
- **Default:** `0.0`
- **Purpose:** User analytics and VIP tier calculation
- **Required:** Yes
- **Auto-filled:** Yes (starts at 0.0, adds with orders)
- **Updated:** Automatically when order is placed

### Timestamp Fields

#### 11. **createdAt** (Number)
- **Value:** Unix timestamp in milliseconds
- **Example:** `1729411200000` (Oct 20, 2025, 1:00 PM)
- **Purpose:** Account age tracking
- **Required:** Yes
- **Auto-filled:** Yes (set on account creation)
- **Never changes**

#### 12. **lastLoginAt** (Number)
- **Value:** Unix timestamp in milliseconds
- **Example:** `1729415000000` (Oct 20, 2025, 2:00 PM)
- **Purpose:** Activity tracking
- **Required:** Yes
- **Auto-filled:** Yes (updates on every login)
- **Updated:** Every login

#### 13. **lastUpdatedAt** (Number)
- **Value:** Unix timestamp in milliseconds
- **Example:** `1729415600000` (Oct 20, 2025, 2:10 PM)
- **Purpose:** Track when user data was last modified
- **Required:** Yes
- **Auto-filled:** Yes (updates on any change)
- **Updated:** On any profile update or login

## 📊 Complete Example Document

### Your Current User (ArO148sGseVt8EYhkobBk54n1JI3)

```json
{
  "userId": "ArO148sGseVt8EYhkobBk54n1JI3",
  "email": "user@example.com",
  "name": "John Doe",
  "phoneNumber": "+919876543210",
  "photoUrl": "",
  "isEmailVerified": true,
  "accountStatus": "active",
  "userType": "customer",
  "totalOrders": 0,
  "totalSpent": 0.0,
  "createdAt": 1729411200000,
  "lastLoginAt": 1729415000000,
  "lastUpdatedAt": 1729415000000
}
```

### Example: New User (Just Signed Up)

```json
{
  "userId": "xyz789abc123def456",
  "email": "newuser@example.com",
  "name": "Jane Smith",
  "phoneNumber": "",
  "photoUrl": "",
  "isEmailVerified": false,
  "accountStatus": "active",
  "userType": "customer",
  "totalOrders": 0,
  "totalSpent": 0.0,
  "createdAt": 1729411800000,
  "lastLoginAt": 1729411800000,
  "lastUpdatedAt": 1729411800000
}
```

### Example: Active Customer (Has Orders)

```json
{
  "userId": "abc123xyz789ghi456",
  "email": "activeuser@example.com",
  "name": "Mike Johnson",
  "phoneNumber": "+919123456789",
  "photoUrl": "https://example.com/photos/mike.jpg",
  "isEmailVerified": true,
  "accountStatus": "active",
  "userType": "premium",
  "totalOrders": 15,
  "totalSpent": 25000.50,
  "createdAt": 1729000000000,
  "lastLoginAt": 1729415000000,
  "lastUpdatedAt": 1729415000000
}
```

## 🔄 How Fields Are Updated

### On Sign Up:
```
All fields are created with initial values
- totalOrders: 0
- totalSpent: 0.0
- accountStatus: "active"
- userType: "customer"
- createdAt, lastLoginAt, lastUpdatedAt: Current timestamp
```

### On Login:
```
Only these fields update:
- lastLoginAt: Current timestamp
- lastUpdatedAt: Current timestamp
```

### On Order Placement:
```
These fields increment:
- totalOrders: +1
- totalSpent: +order amount
- lastUpdatedAt: Current timestamp
```

### On Profile Update:
```
Modified fields update + lastUpdatedAt
```

## 🎯 How to Update Your Existing User Document

Go to your user document:
`https://console.firebase.google.com/u/0/project/shivshambhu-52131/firestore/databases/-default-/data/~2Fusers~2FArO148sGseVt8EYhkobBk54n1JI3`

Add these fields if missing:

| Field Name | Type | Value to Add |
|------------|------|--------------|
| phoneNumber | string | "" or "+919876543210" |
| photoUrl | string | "" |
| isEmailVerified | boolean | true |
| accountStatus | string | "active" |
| userType | string | "customer" |
| totalOrders | number | 0 |
| totalSpent | number | 0.0 |
| lastUpdatedAt | number | 1729411200000 |

## 📱 How Admin App Displays This

The admin app's User Management screen will show:

```
Name: John Doe
Email: user@example.com
Phone: +919876543210
Status: Active
Type: Customer
Orders: 0
Spent: ₹0.00
Registered: Oct 20, 2025, 1:00 PM
Last Login: Oct 20, 2025, 2:00 PM
```

## 🔄 Automatic Updates

### When User Logs In:
- ✅ If document doesn't exist → Creates with all fields
- ✅ If document exists → Updates lastLoginAt and lastUpdatedAt

### When User Places Order:
- ✅ totalOrders increments by 1
- ✅ totalSpent increases by order amount
- ✅ lastUpdatedAt updates

### When User Updates Profile:
- ✅ Changed fields update
- ✅ lastUpdatedAt updates

## 🎯 Next Steps

1. **Update your existing user document** with all fields listed above
2. **Login to the user app** - The code will auto-fill missing fields
3. **Check admin app** - User will appear with complete information
4. **All future users** will automatically have complete data

---

**Last Updated:** October 20, 2025
**Version:** 1.0
