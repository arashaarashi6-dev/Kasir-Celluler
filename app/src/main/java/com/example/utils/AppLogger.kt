package com.example.utils

import android.util.Log

/**
 * Structured Logging & Performance Monitoring Utility for Kasir Celluler.
 * Provides unified logging with tag categorization, execution time measurement,
 * and error tracking across Database DAOs, ViewModels, and Network Sync.
 */
object AppLogger {
    const val DEFAULT_TAG = "KasirCelluler"

    enum class Category(val prefix: String) {
        DATABASE("[DB_QUERY]"),
        POS("[POS_FLOW]"),
        NETWORK("[CLOUD_SYNC]"),
        SECURITY("[AUDIT_SEC]"),
        PERFORMANCE("[PERF_METRIC]"),
        GENERAL("[SYSTEM]")
    }

    fun d(message: String, category: Category = Category.GENERAL, tag: String = DEFAULT_TAG) {
        Log.d(tag, "${category.prefix} $message")
    }

    fun i(message: String, category: Category = Category.GENERAL, tag: String = DEFAULT_TAG) {
        Log.i(tag, "${category.prefix} $message")
    }

    fun w(message: String, throwable: Throwable? = null, category: Category = Category.GENERAL, tag: String = DEFAULT_TAG) {
        if (throwable != null) {
            Log.w(tag, "${category.prefix} $message", throwable)
        } else {
            Log.w(tag, "${category.prefix} $message")
        }
    }

    fun e(message: String, throwable: Throwable? = null, category: Category = Category.GENERAL, tag: String = DEFAULT_TAG) {
        if (throwable != null) {
            Log.e(tag, "${category.prefix} $message", throwable)
        } else {
            Log.e(tag, "${category.prefix} $message")
        }
    }

    /**
     * Measures the execution time of a block and logs performance metrics.
     */
    inline fun <T> measureAndLog(
        operationName: String,
        category: Category = Category.PERFORMANCE,
        tag: String = DEFAULT_TAG,
        block: () -> T
    ): T {
        val startTime = System.currentTimeMillis()
        return try {
            val result = block()
            val duration = System.currentTimeMillis() - startTime
            d("Operation '$operationName' completed in ${duration}ms", category, tag)
            result
        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime
            e("Operation '$operationName' failed after ${duration}ms: ${e.message}", e, category, tag)
            throw e
        }
    }
}
