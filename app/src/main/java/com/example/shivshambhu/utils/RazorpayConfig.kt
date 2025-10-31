package com.example.shivshambhu.utils

object RazorpayConfig {
    
    // TODO: Replace with your actual Razorpay keys
    // Get keys from: https://dashboard.razorpay.com/app/keys
    
    // Test Mode Keys (for development)
    const val TEST_KEY_ID = "rzp_test_YOUR_KEY_ID"
    const val TEST_KEY_SECRET = "YOUR_KEY_SECRET"
    
    // Live Mode Keys (for production)
    const val LIVE_KEY_ID = "rzp_live_YOUR_KEY_ID"
    const val LIVE_KEY_SECRET = "YOUR_KEY_SECRET"
    
    // Use test mode by default
    const val IS_TEST_MODE = true
    
    val KEY_ID: String
        get() = if (IS_TEST_MODE) TEST_KEY_ID else LIVE_KEY_ID
    
    val KEY_SECRET: String
        get() = if (IS_TEST_MODE) TEST_KEY_SECRET else LIVE_KEY_SECRET
    
    // Company details
    const val COMPANY_NAME = "ShivShambhu"
    const val COMPANY_LOGO = "https://your-logo-url.com/logo.png" // Optional
    const val THEME_COLOR = "#DB3022"
    
    // Currency
    const val CURRENCY = "INR"
    
    // Payment methods to enable
    val PAYMENT_METHODS = mapOf(
        "card" to true,
        "netbanking" to true,
        "wallet" to true,
        "upi" to true,
        "emi" to false
    )
}
