package com.example.shivshambhu.utils

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import kotlinx.coroutines.*

/**
 * Performance Optimizations for ShivShambhu App
 * Fixes lag and improves responsiveness
 */

// Optimized Image Loader Configuration
fun createOptimizedImageLoader(context: Context): ImageLoader {
    return ImageLoader.Builder(context)
        .memoryCache {
            MemoryCache.Builder(context)
                .maxSizePercent(0.25) // Use 25% of app memory
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve("image_cache"))
                .maxSizeBytes(50 * 1024 * 1024) // 50MB disk cache
                .build()
        }
        .respectCacheHeaders(false)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .crossfade(300) // Smooth crossfade
        .build()
}

// Stable wrapper for lists to prevent unnecessary recompositions
@Stable
data class StableList<T>(val items: List<T>) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StableList<*>) return false
        return items == other.items
    }

    override fun hashCode(): Int = items.hashCode()
}

// Extension to convert List to StableList
fun <T> List<T>.toStable() = StableList(this)

// Optimized state holder for expensive computations
@Composable
fun <T> rememberDerivedState(
    vararg keys: Any?,
    calculation: () -> T
): State<T> {
    return remember(*keys) {
        derivedStateOf(calculation)
    }
}

// Debounce function for search/filter operations
class Debouncer(private val delayMs: Long = 300L) {
    private var job: Job? = null

    fun debounce(
        scope: CoroutineScope,
        action: suspend () -> Unit
    ) {
        job?.cancel()
        job = scope.launch {
            delay(delayMs)
            action()
        }
    }
}

// Optimized Dp to Px conversion
@Composable
fun Dp.toPx(): Float {
    val density = LocalDensity.current
    return remember(this, density) {
        with(density) { this@toPx.toPx() }
    }
}

// Background thread execution helper
suspend fun <T> runOnBackground(block: suspend () -> T): T {
    return withContext(Dispatchers.Default) {
        block()
    }
}

// Lazy initialization helper
class LazyValue<T>(private val initializer: () -> T) {
    private var cached: T? = null
    
    fun get(): T {
        if (cached == null) {
            cached = initializer()
        }
        return cached!!
    }
}

// Memoization for expensive calculations
class Memoizer<K, V> {
    private val cache = mutableMapOf<K, V>()
    
    fun get(key: K, compute: (K) -> V): V {
        return cache.getOrPut(key) { compute(key) }
    }
    
    fun clear() {
        cache.clear()
    }
}

// Stable key generator for LazyColumn/Grid items
fun stableKey(vararg parts: Any?): String {
    return parts.joinToString("_") { it?.hashCode()?.toString() ?: "null" }
}

// Performance monitoring
object PerformanceMonitor {
    private val measurements = mutableMapOf<String, Long>()
    
    fun startMeasure(tag: String) {
        measurements[tag] = System.currentTimeMillis()
    }
    
    fun endMeasure(tag: String): Long {
        val start = measurements[tag] ?: return 0L
        val duration = System.currentTimeMillis() - start
        measurements.remove(tag)
        return duration
    }
}
