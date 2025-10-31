# Order History Not Working - Troubleshooting Guide

## 🔍 Possible Issues

### **Issue 1: No Orders Placed Yet**
**Symptom**: Order History shows "No Orders Yet"
**Cause**: You haven't placed any orders yet
**Solution**: 
1. Add items to cart
2. Go to checkout
3. Place an order
4. Then check Order History

---

### **Issue 2: User Not Logged In**
**Symptom**: Order History is empty even after placing orders
**Cause**: Orders are user-specific, filtered by Firebase Auth user ID
**Solution**:
1. Make sure you're logged in
2. Go to Profile → Check if you see your email
3. If not logged in → Click Login
4. Place order while logged in
5. Check Order History again

---

### **Issue 3: Firebase Connection Issue**
**Symptom**: Loading spinner shows forever
**Cause**: Firebase Firestore not connecting
**Solutions**:

**A. Check Internet Connection**
- Firebase requires internet
- Turn on WiFi/Mobile data
- Test by opening browser

**B. Check Firebase Console**
- Go to https://console.firebase.google.com/
- Select project: `shivshambhu-52131`
- Click Firestore Database
- Check if `orders` collection exists
- Check if there are any documents

**C. Check google-services.json**
```bash
# File should exist at:
app/google-services.json

# If missing, download from Firebase Console:
Project Settings → General → Download google-services.json
```

---

### **Issue 4: Orders Saved to Wrong User**
**Symptom**: Orders don't appear for current user
**Cause**: Order saved with different userId
**Solution**:
1. Check Firebase Console → Firestore → orders collection
2. Look at `userId` field in each order
3. Compare with your current user ID
4. Delete test orders and place new ones

---

### **Issue 5: Firestore Rules Blocking Read**
**Symptom**: Orders exist but don't show in app
**Cause**: Firestore security rules blocking read access
**Solution**:

Go to Firebase Console → Firestore → Rules:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /orders/{orderId} {
      // Allow users to read their own orders
      allow read: if request.auth != null 
                  && request.auth.uid == resource.data.userId;
      
      // Allow users to create their own orders
      allow create: if request.auth != null 
                    && request.auth.uid == request.resource.data.userId;
    }
  }
}
```

**OR for testing (NOT for production):**
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true; // ⚠️ TEST ONLY
    }
  }
}
```

---

## 🧪 Testing Steps

### **Test 1: Check if User is Logged In**
```kotlin
// In EnhancedOrderScreen, add this temporarily:
val userId = FirebaseAuth.getInstance().currentUser?.uid
Log.d("OrderHistory", "Current User ID: $userId")
```

**Expected**: Should show a user ID like `"abc123xyz..."`
**If null**: User not logged in → Login first

---

### **Test 2: Check if Orders are Being Saved**
1. Place an order
2. Check Logcat for:
```
OrderRepository: Saving order...
OrderRepository: Order saved successfully
```
3. Check Firebase Console → Firestore → orders
4. Should see new document with your order

---

### **Test 3: Check if Orders are Being Fetched**
```kotlin
// In OrderViewModel, add:
init {
    viewModelScope.launch {
        orders.collect { orderList ->
            Log.d("OrderHistory", "Orders fetched: ${orderList.size}")
            orderList.forEach { order ->
                Log.d("OrderHistory", "Order: ${order.orderId}")
            }
        }
    }
}
```

**Check Logcat**: Should show order count and IDs

---

## 🔧 Quick Fixes

### **Fix 1: Clear App Data**
```bash
# On device:
Settings → Apps → ShivShambhu → Storage → Clear Data

# Or via ADB:
adb shell pm clear com.example.bazaaro
```

### **Fix 2: Reinstall App**
```bash
# Uninstall
adb uninstall com.example.bazaaro

# Rebuild and install
Build → Rebuild Project
Run → Run 'app'
```

### **Fix 3: Check Firestore in Test Mode**
Firebase Console → Firestore → Rules:
```javascript
allow read, write: if true; // Test mode for 30 days
```

---

## 📊 Debug Checklist

Run through this checklist:

- [ ] ✅ User is logged in (check Profile screen)
- [ ] ✅ Internet connection is active
- [ ] ✅ Firebase project is active (check console)
- [ ] ✅ google-services.json exists in app folder
- [ ] ✅ At least one order has been placed
- [ ] ✅ Order was placed while logged in
- [ ] ✅ Firestore rules allow reading orders
- [ ] ✅ App has been rebuilt after code changes
- [ ] ✅ No errors in Logcat

---

## 🎯 Common Scenarios

### **Scenario 1: First Time User**
```
1. Install app
2. Browse products
3. Add to cart
4. Go to checkout
5. ❌ Not logged in → Redirected to login
6. Login/Sign up
7. Go back to cart
8. Checkout again
9. Place order ✅
10. Check Order History ✅
```

### **Scenario 2: Returning User**
```
1. Open app (already logged in)
2. Add to cart
3. Checkout
4. Place order ✅
5. Check Order History ✅
```

### **Scenario 3: Testing**
```
1. Login with test account
2. Place multiple test orders
3. Go to Order History
4. Should see all orders
5. Click Track on any order
6. See order status
```

---

## 🐛 Get Detailed Logs

### **Enable Debug Logging**

Add to `OrderRepository.kt`:
```kotlin
suspend fun saveOrder(order: Order): Result<Unit> {
    return try {
        val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
        
        Log.d("OrderRepository", "Saving order: ${order.orderId} for user: $userId")
        
        // Save to Firebase
        ordersCollection.document(order.orderId).set(orderData).await()
        
        Log.d("OrderRepository", "Order saved to Firebase successfully")
        
        // Save to Room
        orderDao.insertOrder(order.copy(userId = userId))
        
        Log.d("OrderRepository", "Order saved to Room successfully")
        
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e("OrderRepository", "Error saving order", e)
        Result.failure(e)
    }
}
```

Add to `OrderViewModel.kt`:
```kotlin
val orders: Flow<List<Order>> = orderRepository.getUserOrders()
    .catch { e ->
        Log.e("OrderViewModel", "Error fetching orders", e)
        emit(emptyList())
    }
    .onEach { orderList ->
        Log.d("OrderViewModel", "Orders received: ${orderList.size}")
    }
```

---

## 📱 Manual Test

### **Step-by-Step Test:**

1. **Clean Install**
   ```
   Uninstall app → Rebuild → Install fresh
   ```

2. **Sign Up New User**
   ```
   Email: test@example.com
   Password: Test123456
   ```

3. **Place Test Order**
   ```
   Add product → Cart → Checkout → Place Order
   ```

4. **Check Firebase Console**
   ```
   Firestore → orders collection
   Should see 1 document
   ```

5. **Check Order History**
   ```
   Profile → Order History
   Should see 1 order
   ```

6. **Track Order**
   ```
   Click Track button
   Should see dialog with status
   ```

---

## ✅ Expected Behavior

### **When Working Correctly:**

1. **Empty State** (No orders):
   - Shows Lottie animation
   - "No Orders Yet" message
   - "Start shopping..." subtitle

2. **With Orders**:
   - Shows loading spinner briefly
   - Lists all orders (newest first)
   - Each order shows:
     - Order ID
     - Date & time
     - Status chip (colored)
     - Total amount
     - Payment method
     - Delivery address
     - View Details button
     - Track button

3. **Track Order**:
   - Click Track → Dialog appears
   - Shows order timeline
   - Green checkmarks for completed steps
   - Close button works

---

## 🆘 Still Not Working?

### **Get Help:**

1. **Check Logcat** for errors:
   ```bash
   adb logcat | grep -i "order\|firebase\|firestore"
   ```

2. **Share these details:**
   - Are you logged in? (Yes/No)
   - Did you place an order? (Yes/No)
   - Is internet connected? (Yes/No)
   - Any errors in Logcat? (Copy error)
   - Firebase Console shows orders? (Yes/No)

3. **Take screenshots:**
   - Order History screen
   - Firebase Console (Firestore → orders)
   - Logcat errors (if any)

---

## 💡 Pro Tips

1. **Always login before placing orders**
2. **Check Firebase Console to verify orders are saved**
3. **Use test mode Firestore rules during development**
4. **Clear app data if switching between test users**
5. **Rebuild app after code changes**

---

## 🎉 Success Criteria

Order History is working when:
- ✅ Shows loading spinner initially
- ✅ Shows empty state when no orders
- ✅ Shows list of orders after placing them
- ✅ Orders are sorted by date (newest first)
- ✅ Track button opens dialog
- ✅ Orders persist after app restart
- ✅ Orders sync across devices (same user)

If all criteria are met → **Order History is working!** 🚀
