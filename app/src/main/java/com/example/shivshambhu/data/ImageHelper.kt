package com.example.shivshambhu.data

import android.content.Context

object ImageHelper {
    /**
     * Gets the resource identifier for a product image from the raw folder
     * @param imageName The name of the image file (e.g., "abstract_teal_geometric_polo.jpg")
     * @return The resource ID, or 0 if not found
     */
    fun getProductImageResource(context: Context, imageName: String): Int {
        // Remove the file extension
        val resourceName = imageName.substringBeforeLast(".")
        return context.resources.getIdentifier(
            resourceName,
            "raw",
            context.packageName
        )
    }
    
    /**
     * Gets the URI string for loading product images with Coil
     * Images should be in the raw folder
     */
    fun getProductImageUri(imageName: String): String {
        // Remove the file extension for resource lookup
        val resourceName = imageName.substringBeforeLast(".")
        return "android.resource://com.example.shivshambhu/raw/$resourceName"
    }
}
