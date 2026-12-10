package com.kemzy.dlsconfig

/**
 * Read-only bridge for configuration owned by this app.
 * Call read() from the app's own gameplay/configuration layer.
 * It does not attach to or modify another app.
 */
object NativeConfigReader {
    private var loaded = false

    init {
        try {
            System.loadLibrary("kemzy_config")
            loaded = true
        } catch (_: UnsatisfiedLinkError) {
            loaded = false
        }
    }

    private external fun nativeReadConfig(): IntArray

    /** Returns 18 values in this order, each in range 10..100; defaults to 50 if unavailable. */
    fun read(): IntArray {
        if (!loaded) return IntArray(18) { 50 }
        return try {
            nativeReadConfig().takeIf { it.size == 18 && it.all { v -> v in 10..100 } }
                ?: IntArray(18) { 50 }
        } catch (_: UnsatisfiedLinkError) {
            IntArray(18) { 50 }
        }
    }

    fun value(index: Int): Int = read().getOrElse(index) { 50 }
}
