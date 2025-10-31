package com.example.shivshambhu.data

import com.example.shivshambhu.R
import com.example.shivshambhu.data.model.Product
import com.example.shivshambhu.data.model.Rating

object LocalProductsData {
    
    // Map of image file names to drawable resource IDs
    private val imageResourceMap = mapOf(
        "abstract_teal_geometric_polo.jpg" to R.drawable.abstract_teal_geometric_polo,
        "aqua_star_gradient_polo.jpg" to R.drawable.aqua_star_gradient_polo,
        "blazing_scarlet_racer_performance_polo_mockup.jpg" to R.drawable.blazing_scarlet_racer_performance_polo_mockup,
        "bright_orange_solid_polo_layflat_shirt.jpg" to R.drawable.bright_orange_solid_polo_layflat_shirt,
        "crimson_racer_performance_polo.jpg" to R.drawable.crimson_racer_performance_polo,
        "cyan_chevron_performance_polo.jpg" to R.drawable.cyan_chevron_performance_polo,
        "cyan_geometric_diamond_polo.jpg" to R.drawable.cyan_geometric_diamond_polo,
        "electric_aqua_gradient_polo.jpg" to R.drawable.electric_aqua_gradient_polo,
        "folded_peach_v_placket_polo_shirt.jpg" to R.drawable.folded_peach_v_placket_polo_shirt,
        "forest_green_velocity_performance_polo.jpg" to R.drawable.forest_green_velocity_performance_polo,
        "golden_yellow_uniform_polo_with_black_stripes_shirt.jpg" to R.drawable.golden_yellow_uniform_polo_with_black_stripes_shirt,
        "heather_blue_melange_performance_polo_shirt.jpg" to R.drawable.heather_blue_melange_performance_polo_shirt,
        "hot_pink_heather_performance_polo_shirt.jpg" to R.drawable.hot_pink_heather_performance_polo_shirt,
        "light_coral_solid_color_polo_shirt_layflat_shirt.jpg" to R.drawable.light_coral_solid_color_polo_shirt_layflat_shirt,
        "magenta_chevron_performance_polo.jpg" to R.drawable.magenta_chevron_performance_polo,
        "maroon_pique_polo_retail_fold_shirt.jpg" to R.drawable.maroon_pique_polo_retail_fold_shirt,
        "pink_retro_geometric_diamond_polo.jpg" to R.drawable.pink_retro_geometric_diamond_polo,
        "retail_display_polo_shirt_stack_shirt.jpg" to R.drawable.retail_display_polo_shirt_stack_shirt,
        "stripe_panel_retro_polo.jpg" to R.drawable.stripe_panel_retro_polo,
        "teal_mandarin_collar_athletic_polo_shirt_shirt.jpg" to R.drawable.teal_mandarin_collar_athletic_polo_shirt_shirt,
        "the_blaze_performance_polo.jpg" to R.drawable.the_blaze_performance_polo,
        "yellow_and_blue_abstract_stripe_polo.jpg" to R.drawable.yellow_and_blue_abstract_stripe_polo,
        // Jerseys
        "cyan_quilt_pattern_team_jersey_mockup.jpg" to R.drawable.cyan_quilt_pattern_team_jersey_mockup,
        "mint_green_chevron_athletic_jersey.jpg" to R.drawable.mint_green_chevron_athletic_jersey,
        "neon_racer_performance_kit.jpg" to R.drawable.neon_racer_performance_kit,
        "royal_blue_lightning_bolt_jersey.jpg" to R.drawable.royal_blue_lightning_bolt_jersey,
        "sublimation_polo_jersey_mockup.jpg" to R.drawable.sublimation_polo_jersey_mockup,
        "the_solar_flare_jersey.jpg" to R.drawable.the_solar_flare_jersey,
        "the_sunset_burst_jersey.jpg" to R.drawable.the_sunset_burst_jersey,
        // Caps
        "custom_jai_bholewar_mandir_manmad_caps.jpg" to R.drawable.custom_jai_bholewar_mandir_manmad_caps,
        // Phone Cases
        "custom_harry_crown_illustration_phone_case.jpg" to R.drawable.custom_harry_crown_illustration_phone_case,
        // Batches
        "double_layer_red_and_yellow_award_rosette_batches.jpg" to R.drawable.double_layer_red_and_yellow_award_rosette_batches,
        "multicolor_commemorative_rosette_collection_batches.jpg" to R.drawable.multicolor_commemorative_rosette_collection_batches,
        "ribbon_rosettes_with_devanagari_inscriptions_batches.jpg" to R.drawable.ribbon_rosettes_with_devanagari_inscriptions_batches,
        "single_blue_award_rosette_blank_batches.jpg" to R.drawable.single_blue_award_rosette_blank_batches,
        // Other products
        "p38.jpg" to R.drawable.p38,
        "p39.jpg" to R.drawable.p39,
        "p40.jpg" to R.drawable.p40,
        "p41.jpg" to R.drawable.p41,
        "p42.jpg" to R.drawable.p42,
        "p43.jpg" to R.drawable.p43,
        "p44.jpg" to R.drawable.p44,
        "p45.jpg" to R.drawable.p45,
        "p46.jpg" to R.drawable.p46,
        "p47.jpg" to R.drawable.p47,
        "p48.jpg" to R.drawable.p48,
        "p49.jpg" to R.drawable.p49,
        "p50.jpg" to R.drawable.p50,
        "p51.jpg" to R.drawable.p51,
        "p52.jpg" to R.drawable.p52,
        "p53.jpg" to R.drawable.p53,
        "p54.jpg" to R.drawable.p54,
        "p55.jpg" to R.drawable.p55,
        "p56.jpg" to R.drawable.p56,
        "p57.jpg" to R.drawable.p57,
        "poster.jpg" to R.drawable.poster
    )
    
    // Helper function to get the correct drawable resource name for product images
    // Coil will automatically resolve drawable resource names
    private fun getImagePath(fileName: String): String {
        // Remove the .jpg extension to get the resource name
        return fileName.substringBeforeLast(".")
    }
    
    fun getAllProducts(): List<Product> {
        return listOf(
            // Polo Shirts
            Product(
                id = 1,
                title = "Abstract Teal Geometric Polo",
                description = "Modern geometric pattern polo shirt featuring abstract teal designs. Made from premium breathable fabric with moisture-wicking technology. Perfect for casual outings and sports activities. Features a classic collar and comfortable fit.",
                price = 899.0,
                category = "Polo Shirts",
                image = getImagePath("abstract_teal_geometric_polo.jpg"),
                rating = Rating(rate = 4.5, count = 120)
            ),
            Product(
                id = 2,
                title = "Aqua Star Gradient Polo",
                description = "Eye-catching aqua gradient polo with star pattern design. Crafted from high-quality cotton blend for ultimate comfort. Features UV protection and quick-dry technology. Ideal for outdoor activities and casual wear.",
                price = 949.0,
                category = "Polo Shirts",
                image = "aqua_star_gradient_polo.jpg",
                rating = Rating(rate = 4.6, count = 95)
            ),
            Product(
                id = 3,
                title = "Blazing Scarlet Racer Performance Polo",
                description = "High-performance racing-inspired polo in vibrant scarlet red. Engineered with advanced moisture management and anti-odor technology. Lightweight and breathable fabric perfect for athletic activities. Features ergonomic design for maximum mobility.",
                price = 1299.0,
                category = "Polo Shirts",
                image = "blazing_scarlet_racer_performance_polo_mockup.jpg",
                rating = Rating(rate = 4.8, count = 156)
            ),
            Product(
                id = 4,
                title = "Bright Orange Solid Polo",
                description = "Classic solid bright orange polo shirt with timeless design. Made from premium pique cotton for durability and comfort. Features reinforced collar and button placket. Perfect for both casual and semi-formal occasions.",
                price = 799.0,
                category = "Polo Shirts",
                image = "bright_orange_solid_polo_layflat_shirt.jpg",
                rating = Rating(rate = 4.3, count = 88)
            ),
            Product(
                id = 5,
                title = "Crimson Racer Performance Polo",
                description = "Professional-grade performance polo in striking crimson color. Features advanced fabric technology with four-way stretch and moisture-wicking properties. Designed for athletes and active individuals. Includes anti-bacterial treatment.",
                price = 1199.0,
                category = "Polo Shirts",
                image = "crimson_racer_performance_polo.jpg",
                rating = Rating(rate = 4.7, count = 142)
            ),
            Product(
                id = 6,
                title = "Cyan Chevron Performance Polo",
                description = "Dynamic cyan polo featuring bold chevron patterns. Engineered for peak performance with breathable mesh panels. Quick-dry technology and UPF 50+ sun protection. Ideal for golf, tennis, and outdoor sports.",
                price = 1099.0,
                category = "Polo Shirts",
                image = "cyan_chevron_performance_polo.jpg",
                rating = Rating(rate = 4.5, count = 110)
            ),
            Product(
                id = 7,
                title = "Cyan Geometric Diamond Polo",
                description = "Sophisticated cyan polo with geometric diamond pattern. Premium cotton-polyester blend for comfort and durability. Features moisture-wicking and wrinkle-resistant properties. Perfect for business casual and leisure wear.",
                price = 999.0,
                category = "Polo Shirts",
                image = "cyan_geometric_diamond_polo.jpg",
                rating = Rating(rate = 4.4, count = 98)
            ),
            Product(
                id = 8,
                title = "Electric Aqua Gradient Polo",
                description = "Stunning electric aqua gradient polo with modern aesthetic. Made from high-performance fabric with excellent breathability. Features fade-resistant colors and anti-pilling finish. Great for sports and casual occasions.",
                price = 1049.0,
                category = "Polo Shirts",
                image = "electric_aqua_gradient_polo.jpg",
                rating = Rating(rate = 4.6, count = 125)
            ),
            Product(
                id = 9,
                title = "Folded Peach V-Placket Polo",
                description = "Elegant peach-colored polo with stylish V-placket design. Soft and comfortable fabric with excellent drape. Features reinforced seams and durable construction. Perfect for everyday wear and casual events.",
                price = 849.0,
                category = "Polo Shirts",
                image = "folded_peach_v_placket_polo_shirt.jpg",
                rating = Rating(rate = 4.2, count = 76)
            ),
            Product(
                id = 10,
                title = "Forest Green Velocity Performance Polo",
                description = "Premium forest green performance polo designed for speed and comfort. Advanced fabric technology with compression zones. Moisture-wicking and quick-dry properties. Ideal for running, cycling, and high-intensity activities.",
                price = 1249.0,
                category = "Polo Shirts",
                image = "forest_green_velocity_performance_polo.jpg",
                rating = Rating(rate = 4.7, count = 138)
            ),
            Product(
                id = 11,
                title = "Golden Yellow Uniform Polo with Black Stripes",
                description = "Professional uniform polo in golden yellow with contrasting black stripes. Durable fabric suitable for team wear and corporate uniforms. Features color-fast dyes and reinforced stitching. Easy care and maintenance.",
                price = 899.0,
                category = "Polo Shirts",
                image = "golden_yellow_uniform_polo_with_black_stripes_shirt.jpg",
                rating = Rating(rate = 4.4, count = 102)
            ),
            Product(
                id = 12,
                title = "Heather Blue Melange Performance Polo",
                description = "Stylish heather blue melange polo with performance features. Soft-touch fabric with excellent moisture management. Features anti-odor technology and UV protection. Perfect for active lifestyle and casual wear.",
                price = 1099.0,
                category = "Polo Shirts",
                image = "heather_blue_melange_performance_polo_shirt.jpg",
                rating = Rating(rate = 4.5, count = 115)
            ),
            Product(
                id = 13,
                title = "Hot Pink Heather Performance Polo",
                description = "Vibrant hot pink heather polo with athletic performance features. Lightweight and breathable fabric with four-way stretch. Moisture-wicking and quick-dry technology. Great for fitness and outdoor activities.",
                price = 1149.0,
                category = "Polo Shirts",
                image = "hot_pink_heather_performance_polo_shirt.jpg",
                rating = Rating(rate = 4.6, count = 128)
            ),
            Product(
                id = 14,
                title = "Light Coral Solid Color Polo",
                description = "Elegant light coral polo shirt with classic solid color design. Premium pique cotton for comfort and breathability. Features traditional collar and button placket. Versatile for casual and semi-formal occasions.",
                price = 799.0,
                category = "Polo Shirts",
                image = "light_coral_solid_color_polo_shirt_layflat_shirt.jpg",
                rating = Rating(rate = 4.3, count = 85)
            ),
            Product(
                id = 15,
                title = "Magenta Chevron Performance Polo",
                description = "Bold magenta polo with dynamic chevron design. High-performance fabric with moisture-wicking and anti-bacterial properties. Features ergonomic fit and stretch panels. Ideal for sports and active lifestyle.",
                price = 1099.0,
                category = "Polo Shirts",
                image = "magenta_chevron_performance_polo.jpg",
                rating = Rating(rate = 4.5, count = 118)
            ),
            Product(
                id = 16,
                title = "Maroon Pique Polo Retail Fold",
                description = "Classic maroon pique polo with traditional retail fold presentation. Premium quality cotton with excellent durability. Features reinforced collar and quality stitching. Perfect for everyday wear and casual occasions.",
                price = 849.0,
                category = "Polo Shirts",
                image = "maroon_pique_polo_retail_fold_shirt.jpg",
                rating = Rating(rate = 4.4, count = 92)
            ),
            Product(
                id = 17,
                title = "Pink Retro Geometric Diamond Polo",
                description = "Retro-inspired pink polo with geometric diamond pattern. Unique design combining vintage and modern aesthetics. Made from comfortable cotton blend. Features fade-resistant colors and quality construction.",
                price = 999.0,
                category = "Polo Shirts",
                image = "pink_retro_geometric_diamond_polo.jpg",
                rating = Rating(rate = 4.5, count = 105)
            ),
            Product(
                id = 18,
                title = "Retail Display Polo Shirt Stack",
                description = "Premium quality polo shirt available in multiple colors. Perfect for retail and bulk orders. Made from durable cotton-polyester blend. Features classic design and comfortable fit. Ideal for corporate wear and uniforms.",
                price = 749.0,
                category = "Polo Shirts",
                image = "retail_display_polo_shirt_stack_shirt.jpg",
                rating = Rating(rate = 4.2, count = 156)
            ),
            Product(
                id = 19,
                title = "Stripe Panel Retro Polo",
                description = "Vintage-inspired polo with distinctive stripe panel design. Classic retro styling with modern comfort. Made from quality cotton blend with excellent breathability. Perfect for casual wear and retro-themed events.",
                price = 949.0,
                category = "Polo Shirts",
                image = "stripe_panel_retro_polo.jpg",
                rating = Rating(rate = 4.4, count = 88)
            ),
            Product(
                id = 20,
                title = "Sublimation Polo Jersey",
                description = "Custom sublimation polo jersey with vibrant all-over print. Advanced sublimation printing for long-lasting colors. Lightweight and breathable performance fabric. Ideal for team sports and custom designs.",
                price = 1299.0,
                category = "Polo Shirts",
                image = "sublimation_polo_jersey_mockup.jpg",
                rating = Rating(rate = 4.7, count = 134)
            ),
            Product(
                id = 21,
                title = "Teal Mandarin Collar Athletic Polo",
                description = "Modern teal polo with stylish mandarin collar design. Athletic fit with performance features. Moisture-wicking and anti-odor technology. Perfect for contemporary casual wear and sports activities.",
                price = 1049.0,
                category = "Polo Shirts",
                image = "teal_mandarin_collar_athletic_polo_shirt_shirt.jpg",
                rating = Rating(rate = 4.5, count = 112)
            ),
            Product(
                id = 22,
                title = "Yellow and Blue Abstract Stripe Polo",
                description = "Eye-catching polo with abstract yellow and blue stripe pattern. Unique design for fashion-forward individuals. Made from comfortable cotton blend. Features quality construction and vibrant colors.",
                price = 999.0,
                category = "Polo Shirts",
                image = "yellow_and_blue_abstract_stripe_polo.jpg",
                rating = Rating(rate = 4.4, count = 96)
            ),
            
            // Performance Jerseys
            Product(
                id = 23,
                title = "Cyan Quilt Pattern Team Jersey",
                description = "Professional team jersey with distinctive cyan quilt pattern. Engineered for peak athletic performance. Features moisture-wicking technology and breathable mesh panels. Perfect for team sports and competitions.",
                price = 1399.0,
                category = "Jerseys",
                image = "cyan_quilt_pattern_team_jersey_mockup.jpg",
                rating = Rating(rate = 4.8, count = 145)
            ),
            Product(
                id = 24,
                title = "Mint Green Chevron Athletic Jersey",
                description = "Fresh mint green jersey with bold chevron design. Lightweight performance fabric with excellent breathability. Features quick-dry technology and anti-bacterial treatment. Ideal for running, cycling, and team sports.",
                price = 1299.0,
                category = "Jerseys",
                image = "mint_green_chevron_athletic_jersey.jpg",
                rating = Rating(rate = 4.6, count = 122)
            ),
            Product(
                id = 25,
                title = "Neon Racer Performance Kit",
                description = "Complete neon racing performance kit with jersey and accessories. High-visibility design for safety and style. Advanced fabric technology with compression zones. Perfect for cycling, running, and racing events.",
                price = 2499.0,
                category = "Jerseys",
                image = "neon_racer_performance_kit.jpg",
                rating = Rating(rate = 4.9, count = 178)
            ),
            Product(
                id = 26,
                title = "Royal Blue Lightning Bolt Jersey",
                description = "Dynamic royal blue jersey featuring lightning bolt graphics. Professional-grade athletic wear with performance features. Moisture-wicking and quick-dry technology. Ideal for team sports and athletic competitions.",
                price = 1349.0,
                category = "Jerseys",
                image = "royal_blue_lightning_bolt_jersey.jpg",
                rating = Rating(rate = 4.7, count = 136)
            ),
            Product(
                id = 27,
                title = "The Blaze Performance Polo",
                description = "High-performance athletic polo named 'The Blaze' for its fiery design. Advanced fabric technology with four-way stretch. Features moisture management and UV protection. Perfect for golf, tennis, and outdoor sports.",
                price = 1449.0,
                category = "Jerseys",
                image = "the_blaze_performance_polo.jpg",
                rating = Rating(rate = 4.8, count = 152)
            ),
            Product(
                id = 28,
                title = "The Solar Flare Jersey",
                description = "Spectacular 'Solar Flare' jersey with vibrant gradient design. Premium athletic fabric with compression technology. Features moisture-wicking and anti-odor properties. Ideal for high-intensity sports and training.",
                price = 1549.0,
                category = "Jerseys",
                image = "the_solar_flare_jersey.jpg",
                rating = Rating(rate = 4.9, count = 165)
            ),
            Product(
                id = 29,
                title = "The Sunset Burst Jersey",
                description = "Stunning 'Sunset Burst' jersey with gradient sunset colors. Professional athletic wear with performance features. Lightweight and breathable with excellent moisture management. Perfect for running, cycling, and team sports.",
                price = 1499.0,
                category = "Jerseys",
                image = "the_sunset_burst_jersey.jpg",
                rating = Rating(rate = 4.8, count = 148)
            ),
            
            // Caps and Accessories
            Product(
                id = 30,
                title = "Custom Jai Bholewar Mandir Manmad Caps",
                description = "Custom embroidered caps featuring Jai Bholewar Mandir Manmad design. High-quality cotton twill with adjustable strap. Perfect for religious events and pilgrimage. Durable construction with fade-resistant embroidery.",
                price = 399.0,
                category = "Caps",
                image = "custom_jai_bholewar_mandir_manmad_caps.jpg",
                rating = Rating(rate = 4.5, count = 89)
            ),
            
            // Phone Cases
            Product(
                id = 31,
                title = "Custom Harry Crown Illustration Phone Case",
                description = "Unique phone case featuring custom Harry Crown illustration. Premium quality protective case with vibrant print. Durable material with shock absorption. Compatible with multiple phone models. Perfect for personalized style.",
                price = 499.0,
                category = "Phone Cases",
                image = "custom_harry_crown_illustration_phone_case.jpg",
                rating = Rating(rate = 4.6, count = 112)
            ),
            
            // Award Rosettes and Batches
            Product(
                id = 32,
                title = "Double Layer Red and Yellow Award Rosette",
                description = "Premium double-layer award rosette in red and yellow. High-quality satin ribbon with pleated design. Perfect for competitions, ceremonies, and award events. Includes pin backing for easy attachment.",
                price = 149.0,
                category = "Batches",
                image = "double_layer_red_and_yellow_award_rosette_batches.jpg",
                rating = Rating(rate = 4.7, count = 95)
            ),
            Product(
                id = 33,
                title = "Multicolor Commemorative Rosette Collection",
                description = "Beautiful collection of multicolor commemorative rosettes. Premium quality with intricate pleating and design. Suitable for various events and ceremonies. Durable construction with vibrant colors.",
                price = 599.0,
                category = "Batches",
                image = "multicolor_commemorative_rosette_collection_batches.jpg",
                rating = Rating(rate = 4.8, count = 108)
            ),
            Product(
                id = 34,
                title = "Ribbon Rosettes with Devanagari Inscriptions",
                description = "Traditional ribbon rosettes featuring Devanagari script inscriptions. Perfect for cultural events and Indian ceremonies. High-quality satin ribbon with custom text. Available for various occasions and celebrations.",
                price = 249.0,
                category = "Batches",
                image = "ribbon_rosettes_with_devanagari_inscriptions_batches.jpg",
                rating = Rating(rate = 4.6, count = 87)
            ),
            Product(
                id = 35,
                title = "Single Blue Award Rosette Blank",
                description = "Classic single-layer blue award rosette with blank center. Premium quality satin ribbon with pleated design. Customizable center for adding text or logos. Perfect for awards, competitions, and recognition events.",
                price = 99.0,
                category = "Batches",
                image = "single_blue_award_rosette_blank_batches.jpg",
                rating = Rating(rate = 4.4, count = 76)
            ),
            
            // Additional Premium Products
            Product(
                id = 36,
                title = "Premium Performance Polo P38",
                description = "High-end performance polo with advanced fabric technology. Features moisture-wicking, anti-odor, and UV protection. Ergonomic design for maximum comfort and mobility. Perfect for sports and active lifestyle.",
                price = 1199.0,
                category = "Polo Shirts",
                image = "p38.jpg",
                rating = Rating(rate = 4.7, count = 124)
            ),
            Product(
                id = 37,
                title = "Elite Athletic Jersey P39",
                description = "Elite-level athletic jersey with professional-grade features. Lightweight breathable fabric with compression zones. Advanced moisture management system. Ideal for competitive sports and training.",
                price = 1399.0,
                category = "Jerseys",
                image = "p39.jpg",
                rating = Rating(rate = 4.8, count = 142)
            ),
            Product(
                id = 38,
                title = "Sport Performance Shirt P40",
                description = "Versatile sport performance shirt suitable for multiple activities. Quick-dry fabric with excellent breathability. Features anti-bacterial treatment and odor control. Perfect for gym, running, and outdoor sports.",
                price = 999.0,
                category = "Polo Shirts",
                image = "p40.jpg",
                rating = Rating(rate = 4.5, count = 98)
            ),
            Product(
                id = 39,
                title = "Professional Team Jersey P41",
                description = "Professional-grade team jersey with custom design options. Durable fabric with color-fast dyes. Features reinforced stitching and quality construction. Ideal for team sports and corporate events.",
                price = 1299.0,
                category = "Jerseys",
                image = "p41.jpg",
                rating = Rating(rate = 4.6, count = 115)
            ),
            Product(
                id = 40,
                title = "Classic Polo Shirt P42",
                description = "Timeless classic polo shirt with traditional design. Premium cotton pique fabric for comfort. Features reinforced collar and quality buttons. Versatile for casual and business casual wear.",
                price = 849.0,
                category = "Polo Shirts",
                image = "p42.jpg",
                rating = Rating(rate = 4.4, count = 102)
            ),
            Product(
                id = 41,
                title = "Athletic Performance Top P43",
                description = "High-performance athletic top with modern design. Lightweight fabric with four-way stretch. Features moisture-wicking and quick-dry technology. Perfect for training and competitions.",
                price = 1149.0,
                category = "Jerseys",
                image = "p43.jpg",
                rating = Rating(rate = 4.7, count = 128)
            ),
            Product(
                id = 42,
                title = "Premium Casual Polo P44",
                description = "Premium casual polo with sophisticated styling. Soft-touch fabric with excellent drape. Features modern fit and quality construction. Ideal for casual outings and social events.",
                price = 949.0,
                category = "Polo Shirts",
                image = "p44.jpg",
                rating = Rating(rate = 4.5, count = 94)
            ),
            Product(
                id = 43,
                title = "Sport Team Jersey P45",
                description = "Dynamic sport team jersey with bold design. Breathable performance fabric with moisture management. Features ergonomic fit and stretch panels. Perfect for team sports and athletic activities.",
                price = 1249.0,
                category = "Jerseys",
                image = "p45.jpg",
                rating = Rating(rate = 4.6, count = 118)
            ),
            Product(
                id = 44,
                title = "Custom Design Poster",
                description = "High-quality custom design poster for promotional and decorative purposes. Vibrant colors with professional printing. Durable material suitable for indoor and outdoor display. Perfect for events and marketing.",
                price = 299.0,
                category = "Accessories",
                image = "poster.jpg",
                rating = Rating(rate = 4.3, count = 67)
            ),
            Product(
                id = 45,
                title = "Active Performance Shirt P47",
                description = "Active performance shirt designed for intense workouts. Advanced fabric technology with compression support. Features moisture-wicking and anti-odor properties. Ideal for fitness and training.",
                price = 1099.0,
                category = "Jerseys",
                image = "p47.jpg",
                rating = Rating(rate = 4.7, count = 132)
            ),
            Product(
                id = 46,
                title = "Casual Comfort Polo P48",
                description = "Comfortable casual polo for everyday wear. Soft cotton blend with relaxed fit. Features classic collar and button placket. Perfect for weekend outings and casual occasions.",
                price = 799.0,
                category = "Polo Shirts",
                image = "p48.jpg",
                rating = Rating(rate = 4.4, count = 88)
            ),
            Product(
                id = 47,
                title = "Performance Athletic Top P49",
                description = "High-performance athletic top with technical features. Lightweight breathable fabric with mesh ventilation. Features quick-dry and moisture-wicking technology. Perfect for running and cardio workouts.",
                price = 1049.0,
                category = "Jerseys",
                image = "p49.jpg",
                rating = Rating(rate = 4.6, count = 106)
            ),
            Product(
                id = 48,
                title = "Premium Sport Jersey P50",
                description = "Premium sport jersey with professional features. Durable fabric with excellent color retention. Features reinforced seams and quality stitching. Ideal for competitive sports and team wear.",
                price = 1349.0,
                category = "Jerseys",
                image = "p50.jpg",
                rating = Rating(rate = 4.8, count = 145)
            ),
            Product(
                id = 49,
                title = "Classic Style Polo P51",
                description = "Classic style polo with timeless appeal. Premium quality fabric with comfortable fit. Features traditional design and quality construction. Versatile for various occasions.",
                price = 849.0,
                category = "Polo Shirts",
                image = "p51.jpg",
                rating = Rating(rate = 4.4, count = 92)
            ),
            Product(
                id = 50,
                title = "Athletic Performance Jersey P52",
                description = "Athletic performance jersey with advanced features. Breathable fabric with moisture management system. Features ergonomic design and stretch technology. Perfect for sports and training.",
                price = 1199.0,
                category = "Jerseys",
                image = "p52.jpg",
                rating = Rating(rate = 4.7, count = 126)
            ),
            Product(
                id = 51,
                title = "Modern Polo Design P53",
                description = "Modern polo with contemporary design elements. High-quality fabric with excellent durability. Features stylish details and comfortable fit. Ideal for fashion-conscious individuals.",
                price = 999.0,
                category = "Polo Shirts",
                image = "p53.jpg",
                rating = Rating(rate = 4.5, count = 104)
            ),
            Product(
                id = 52,
                title = "Sport Performance Top P54",
                description = "Sport performance top engineered for athletes. Lightweight fabric with compression zones. Features moisture-wicking and anti-bacterial treatment. Perfect for high-intensity workouts.",
                price = 1149.0,
                category = "Jerseys",
                image = "p54.jpg",
                rating = Rating(rate = 4.6, count = 118)
            ),
            Product(
                id = 53,
                title = "Premium Casual Shirt P55",
                description = "Premium casual shirt with refined styling. Soft-touch fabric with excellent comfort. Features quality construction and modern fit. Perfect for casual and smart-casual occasions.",
                price = 899.0,
                category = "Polo Shirts",
                image = "p55.jpg",
                rating = Rating(rate = 4.4, count = 96)
            ),
            Product(
                id = 54,
                title = "Team Athletic Jersey P56",
                description = "Team athletic jersey designed for group sports. Durable fabric with color-fast properties. Features breathable mesh panels and moisture-wicking. Ideal for team sports and competitions.",
                price = 1299.0,
                category = "Jerseys",
                image = "p56.jpg",
                rating = Rating(rate = 4.7, count = 134)
            ),
            Product(
                id = 55,
                title = "Folded Peach Polo Display P57",
                description = "Elegant peach polo in retail display presentation. Premium quality fabric with excellent drape. Features classic design and comfortable fit. Perfect for retail and bulk orders.",
                price = 849.0,
                category = "Polo Shirts",
                image = "p57.jpg",
                rating = Rating(rate = 4.3, count = 82)
            )
        )
    }
    
    fun getProductById(id: Int): Product? {
        return getAllProducts().find { it.id == id }
    }
    
    fun getProductsByCategory(category: String): List<Product> {
        return getAllProducts().filter { it.category.equals(category, ignoreCase = true) }
    }
    
    fun getAllCategories(): List<String> {
        return getAllProducts().map { it.category }.distinct().sorted()
    }
}
