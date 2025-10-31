package com.example.bazaaro_admin.data

import com.example.bazaaro_admin.data.model.Product
import com.example.bazaaro_admin.data.model.Rating

object SampleProductsData {
    
    fun getSampleProducts(): List<Product> {
        return listOf(
            // Polo Shirts
            Product(
                id = 1,
                title = "Abstract Teal Geometric Polo",
                description = "Modern geometric pattern polo shirt featuring abstract teal designs.",
                price = 899.0,
                category = "Polo Shirts",
                image = "https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?w=400",
                rating = Rating(rate = 4.5, count = 120)
            ),
            Product(
                id = 2,
                title = "Aqua Star Gradient Polo",
                description = "Eye-catching aqua gradient polo with star pattern design.",
                price = 949.0,
                category = "Polo Shirts",
                image = "https://images.unsplash.com/photo-1586363104862-3a5e2ab60d99?w=400",
                rating = Rating(rate = 4.6, count = 95)
            ),
            Product(
                id = 3,
                title = "Blazing Scarlet Racer Performance Polo",
                description = "High-performance racing-inspired polo in vibrant scarlet red.",
                price = 1299.0,
                category = "Polo Shirts",
                image = "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=400",
                rating = Rating(rate = 4.8, count = 156)
            ),
            Product(
                id = 4,
                title = "Bright Orange Solid Polo",
                description = "Classic solid bright orange polo shirt with timeless design.",
                price = 799.0,
                category = "Polo Shirts",
                image = "https://images.unsplash.com/photo-1607345366928-199ea26cfe3e?w=400",
                rating = Rating(rate = 4.3, count = 88)
            ),
            Product(
                id = 5,
                title = "Crimson Racer Performance Polo",
                description = "Professional-grade performance polo in striking crimson color.",
                price = 1199.0,
                category = "Polo Shirts",
                image = "https://images.unsplash.com/photo-1622445275463-afa2ab738c34?w=400",
                rating = Rating(rate = 4.7, count = 142)
            ),
            
            // Jerseys
            Product(
                id = 6,
                title = "Cyan Quilt Pattern Team Jersey",
                description = "Professional team jersey with unique cyan quilt pattern design.",
                price = 1499.0,
                category = "Jerseys",
                image = "https://images.unsplash.com/photo-1628413993904-94ecb60f1239?w=400",
                rating = Rating(rate = 4.9, count = 200)
            ),
            Product(
                id = 7,
                title = "Mint Green Chevron Athletic Jersey",
                description = "Athletic jersey featuring mint green chevron design for sports teams.",
                price = 1399.0,
                category = "Jerseys",
                image = "https://images.unsplash.com/photo-1614251055880-2c8e5b8d7b4c?w=400",
                rating = Rating(rate = 4.7, count = 175)
            ),
            Product(
                id = 8,
                title = "Neon Racer Performance Kit",
                description = "Complete performance kit with neon racing design for athletes.",
                price = 1699.0,
                category = "Jerseys",
                image = "https://images.unsplash.com/photo-1579952363873-27f3bade9f55?w=400",
                rating = Rating(rate = 4.8, count = 190)
            ),
            Product(
                id = 9,
                title = "Royal Blue Lightning Bolt Jersey",
                description = "Dynamic royal blue jersey with lightning bolt graphics.",
                price = 1599.0,
                category = "Jerseys",
                image = "https://images.unsplash.com/photo-1612036782180-6f0b6cd846fe?w=400",
                rating = Rating(rate = 4.6, count = 165)
            ),
            Product(
                id = 10,
                title = "The Solar Flare Jersey",
                description = "Vibrant solar flare design jersey for ultimate sports performance.",
                price = 1799.0,
                category = "Jerseys",
                image = "https://images.unsplash.com/photo-1614251055880-2c8e5b8d7b4c?w=400",
                rating = Rating(rate = 4.9, count = 210)
            ),
            
            // Caps
            Product(
                id = 11,
                title = "Custom Jai Bholewar Mandir Cap",
                description = "Custom designed cap with Jai Bholewar Mandir Manmad branding.",
                price = 299.0,
                category = "Caps",
                image = "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400",
                rating = Rating(rate = 4.4, count = 85)
            ),
            Product(
                id = 12,
                title = "Classic Sports Cap",
                description = "Comfortable sports cap perfect for outdoor activities.",
                price = 349.0,
                category = "Caps",
                image = "https://images.unsplash.com/photo-1575428652377-a2d80e2277fc?w=400",
                rating = Rating(rate = 4.5, count = 120)
            ),
            
            // Phone Cases
            Product(
                id = 13,
                title = "Custom Harry Crown Phone Case",
                description = "Unique phone case with custom Harry crown illustration design.",
                price = 499.0,
                category = "Phone Cases",
                image = "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=400",
                rating = Rating(rate = 4.6, count = 95)
            ),
            
            // Batches/Rosettes
            Product(
                id = 14,
                title = "Red & Yellow Award Rosette",
                description = "Double layer red and yellow award rosette for ceremonies.",
                price = 149.0,
                category = "Batches",
                image = "https://images.unsplash.com/photo-1589156229687-496a31ad1d1f?w=400",
                rating = Rating(rate = 4.3, count = 60)
            ),
            Product(
                id = 15,
                title = "Multicolor Commemorative Rosette Collection",
                description = "Beautiful collection of multicolor commemorative rosettes.",
                price = 199.0,
                category = "Batches",
                image = "https://images.unsplash.com/photo-1589156229687-496a31ad1d1f?w=400",
                rating = Rating(rate = 4.5, count = 75)
            ),
            
            // T-Shirts
            Product(
                id = 16,
                title = "Premium Cotton T-Shirt",
                description = "High-quality premium cotton t-shirt for everyday wear.",
                price = 599.0,
                category = "T-Shirts",
                image = "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400",
                rating = Rating(rate = 4.4, count = 150)
            ),
            Product(
                id = 17,
                title = "Graphic Print T-Shirt",
                description = "Trendy graphic print t-shirt with modern design.",
                price = 699.0,
                category = "T-Shirts",
                image = "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=400",
                rating = Rating(rate = 4.5, count = 180)
            ),
            Product(
                id = 18,
                title = "Sports Performance T-Shirt",
                description = "Moisture-wicking sports performance t-shirt for athletes.",
                price = 899.0,
                category = "T-Shirts",
                image = "https://images.unsplash.com/photo-1562157873-818bc0726f68?w=400",
                rating = Rating(rate = 4.7, count = 200)
            ),
            
            // Hoodies
            Product(
                id = 19,
                title = "Classic Pullover Hoodie",
                description = "Comfortable classic pullover hoodie for casual wear.",
                price = 1299.0,
                category = "Hoodies",
                image = "https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=400",
                rating = Rating(rate = 4.6, count = 145)
            ),
            Product(
                id = 20,
                title = "Zip-Up Sports Hoodie",
                description = "Athletic zip-up hoodie with modern design and comfort.",
                price = 1499.0,
                category = "Hoodies",
                image = "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=400",
                rating = Rating(rate = 4.8, count = 165)
            )
        )
    }
}
