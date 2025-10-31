# 🔐 Razorpay Payment Gateway Setup Guide

## 📋 Prerequisites
- Razorpay Account (Sign up at https://razorpay.com)
- Valid business details
- Bank account for settlements

---

## 🚀 Quick Setup (5 Minutes)

### Step 1: Create Razorpay Account
1. Go to https://razorpay.com
2. Click "Sign Up" (Free)
3. Enter your email and create password
4. Verify your email

### Step 2: Get API Keys
1. Login to Razorpay Dashboard: https://dashboard.razorpay.com
2. Go to **Settings** → **API Keys**
3. Click **Generate Test Key** (for development)
4. Copy both:
   - **Key ID** (starts with `rzp_test_`)
   - **Key Secret** (keep this secret!)

### Step 3: Update App Configuration
1. Open: `app/src/main/java/com/example/shivshambhu/utils/RazorpayConfig.kt`
2. Replace the placeholder keys:

```kotlin
const val TEST_KEY_ID = "rzp_test_YOUR_KEY_ID"  // Replace with your Key ID
const val TEST_KEY_SECRET = "YOUR_KEY_SECRET"    // Replace with your Key Secret
```

### Step 4: Build and Test
```bash
./gradlew :app:assembleDebug
```

---

## 🧪 Testing Payments

### Test Mode (Free - No Real Money)
- Use test keys (starts with `rzp_test_`)
- No real money is charged
- Use test card numbers

### Test Card Numbers:
| Card Number | CVV | Expiry | Result |
|------------|-----|--------|--------|
| 4111 1111 1111 1111 | Any | Future | Success |
| 5555 5555 5555 4444 | Any | Future | Success |
| 4000 0000 0000 0002 | Any | Future | Failed |

### Test UPI IDs:
- `success@razorpay` - Success
- `failure@razorpay` - Failed

---

## 💰 Going Live (Production)

### Step 1: Complete KYC
1. Go to Dashboard → **Account & Settings**
2. Upload required documents:
   - PAN Card
   - Business Proof
   - Bank Account Details
3. Wait for approval (1-2 business days)

### Step 2: Generate Live Keys
1. Go to **Settings** → **API Keys**
2. Click **Generate Live Key**
3. Copy Live Key ID and Secret

### Step 3: Update App
```kotlin
const val LIVE_KEY_ID = "rzp_live_YOUR_KEY_ID"
const val LIVE_KEY_SECRET = "YOUR_KEY_SECRET"
const val IS_TEST_MODE = false  // Switch to live mode
```

### Step 4: Deploy
- Build release APK
- Test with small real transactions
- Monitor Dashboard for payments

---

## 💳 Supported Payment Methods

### Enabled by Default:
- ✅ **UPI** - Google Pay, PhonePe, Paytm, etc.
- ✅ **Credit/Debit Cards** - Visa, Mastercard, RuPay, Amex
- ✅ **Net Banking** - All major banks
- ✅ **Wallets** - Paytm, Mobikwik, Freecharge, etc.

### Optional (Can Enable):
- 💳 **EMI** - No-cost EMI options
- 🏦 **Cardless EMI** - Bajaj Finserv, etc.
- 💵 **Pay Later** - LazyPay, Simpl, etc.

---

## 💰 Pricing

### Transaction Fees:
- **Domestic Cards**: 2% per transaction
- **UPI**: 2% per transaction
- **Net Banking**: 2% per transaction
- **Wallets**: 2% per transaction
- **International Cards**: 3% + ₹2 per transaction

### No Hidden Charges:
- ❌ Setup Fee: ₹0
- ❌ Annual Fee: ₹0
- ❌ Maintenance Fee: ₹0

### Example:
- Order Amount: ₹1000
- Razorpay Fee: ₹20 (2%)
- You Receive: ₹980

---

## 🔐 Security Features

### Built-in Security:
- ✅ PCI-DSS Level 1 Certified
- ✅ 256-bit SSL Encryption
- ✅ 3D Secure Authentication
- ✅ Fraud Detection
- ✅ Automatic Refunds
- ✅ Chargeback Protection

### Best Practices:
1. **Never** commit API keys to Git
2. **Never** share Key Secret publicly
3. **Always** verify payment signature
4. **Use** HTTPS only
5. **Enable** webhook for confirmations

---

## 📊 Dashboard Features

### Monitor Payments:
- Real-time transaction updates
- Payment success/failure rates
- Settlement reports
- Refund management
- Customer details

### Analytics:
- Revenue trends
- Payment method breakdown
- Success rate analysis
- Geographic distribution

---

## 🔔 Webhooks (Optional but Recommended)

### Setup Webhook:
1. Go to **Settings** → **Webhooks**
2. Add webhook URL: `https://your-server.com/webhook`
3. Select events:
   - `payment.authorized`
   - `payment.captured`
   - `payment.failed`
   - `refund.created`

### Benefits:
- Instant payment confirmations
- Handle payment failures
- Automatic refund notifications
- Better reliability

---

## 🆘 Troubleshooting

### Common Issues:

#### 1. "Invalid Key ID"
- **Solution**: Check if you copied the correct Key ID
- Verify it starts with `rzp_test_` (test) or `rzp_live_` (live)

#### 2. "Payment Failed"
- **Solution**: Check test card numbers
- Ensure sufficient balance (for live mode)
- Check if payment method is enabled

#### 3. "Signature Verification Failed"
- **Solution**: Check Key Secret is correct
- Ensure you're using matching test/live keys

#### 4. "Network Error"
- **Solution**: Check internet connection
- Verify Razorpay servers are up: https://status.razorpay.com

---

## 📞 Support

### Razorpay Support:
- **Email**: support@razorpay.com
- **Phone**: 1800-102-0480 (Toll-free)
- **Chat**: Available on Dashboard
- **Docs**: https://razorpay.com/docs

### Response Time:
- Critical Issues: 1-2 hours
- General Queries: 24 hours
- Available: 24/7

---

## 📚 Additional Resources

### Documentation:
- **Integration Guide**: https://razorpay.com/docs/payments/
- **Android SDK**: https://razorpay.com/docs/payment-gateway/android-integration/
- **API Reference**: https://razorpay.com/docs/api/

### Video Tutorials:
- **Getting Started**: https://www.youtube.com/razorpay
- **Android Integration**: Search "Razorpay Android Tutorial"

---

## ✅ Checklist Before Going Live

- [ ] KYC completed and approved
- [ ] Live API keys generated
- [ ] Test payments successful
- [ ] Signature verification working
- [ ] Webhook configured (optional)
- [ ] Error handling implemented
- [ ] Refund process tested
- [ ] Terms & Conditions updated
- [ ] Privacy Policy updated
- [ ] Customer support ready

---

## 🎉 You're All Set!

Your ShivShambhu app is now ready to accept payments securely through Razorpay!

**Need Help?** Contact Razorpay support or check their excellent documentation.

**Happy Selling!** 🚀
