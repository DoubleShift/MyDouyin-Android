package dev.margbug.mydouyin.core

object RustCoreBridge {
    init {
        System.loadLibrary("mydouyin_rust")
    }

    external fun nativeStart(
        filesDir: String,
        cacheDir: String
    ): String

    external fun nativeStop()
}
