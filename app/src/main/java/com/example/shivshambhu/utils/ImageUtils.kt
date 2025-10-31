package com.example.shivshambhu.utils

import android.content.Context
import androidx.annotation.DrawableRes
import com.example.shivshambhu.R

object ImageUtils {
    /**
     * Get drawable resource ID from image name
     * Returns the resource ID or a default placeholder if not found
     */
    @DrawableRes
    fun getDrawableResourceId(context: Context, imageName: String): Int {
        val resourceName = imageName.substringBeforeLast(".")
        val resourceId = context.resources.getIdentifier(
            resourceName,
            "drawable",
            context.packageName
        )
        // Return the resource ID if found, otherwise return a default
        return if (resourceId != 0) resourceId else R.drawable.poster
    }
}
