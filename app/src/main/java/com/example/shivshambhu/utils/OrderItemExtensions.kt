package com.example.shivshambhu.utils

import com.example.shivshambhu.data.LocalProductsData
import com.example.shivshambhu.data.model.OrderItem

fun OrderItem.enrichFromCatalog(): OrderItem {
    val productById = if (productId != 0) LocalProductsData.getProductById(productId) else null
    val productByTitle = if (productById == null) {
        LocalProductsData.getAllProducts().find { it.title.equals(title, ignoreCase = true) }
    } else null
    val match = productById ?: productByTitle

    val resolvedImage = if (image.isNotEmpty()) image else (match?.image ?: "")
    val resolvedPrice = if (price > 0.0) price else (match?.price ?: 0.0)

    return if (resolvedImage != image || resolvedPrice != price) {
        copy(image = resolvedImage, price = resolvedPrice)
    } else this
}


